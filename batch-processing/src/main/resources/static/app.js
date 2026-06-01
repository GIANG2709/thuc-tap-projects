const keyInput = document.querySelector("#fileKey");
const runButton = document.querySelector("#runBatch");
const useExcelButton = document.querySelector("#useExcel");
const refreshButton = document.querySelector("#refreshData");
const exportButton = document.querySelector("#exportCsv");
const recordsBody = document.querySelector("#recordsBody");
const sourceLabel = document.querySelector("#sourceLabel");
const totalRows = document.querySelector("#totalRows");
const validRows = document.querySelector("#validRows");
const invalidRows = document.querySelector("#invalidRows");
const jobStatus = document.querySelector("#jobStatus");

function currentKey() {
    return keyInput.value.trim() || "classpath:sample/students.csv";
}

function parseValues(record) {
    try {
        return JSON.parse(record.originalValues || "{}");
    } catch {
        return {};
    }
}

function renderRecords(records) {
    if (!records.length) {
        recordsBody.innerHTML = '<tr><td colspan="6" class="empty">No processed records yet</td></tr>';
        return;
    }

    recordsBody.innerHTML = records.map((record) => {
        const values = parseValues(record);
        const status = record.status || "UNKNOWN";
        const statusClass = status === "VALID" ? "valid" : "invalid";

        return `
            <tr>
                <td>${record.rowNumber ?? ""}</td>
                <td>${values.studentId ?? ""} ${values.name ? "- " + values.name : ""}</td>
                <td>${values.email ?? ""}</td>
                <td>${values.score ?? ""}</td>
                <td><span class="badge ${statusClass}">${status}</span></td>
                <td>${record.errorMessage ?? ""}</td>
            </tr>
        `;
    }).join("");
}

async function refreshDashboard() {
    const key = currentKey();
    sourceLabel.textContent = key;

    const [statsResponse, recordsResponse] = await Promise.all([
        fetch(`/api/batch/statistics?key=${encodeURIComponent(key)}`),
        fetch(`/api/batch/processed-records?key=${encodeURIComponent(key)}`)
    ]);

    const stats = await statsResponse.json();
    const records = await recordsResponse.json();

    totalRows.textContent = stats.totalRows ?? 0;
    validRows.textContent = stats.validRows ?? 0;
    invalidRows.textContent = stats.invalidRows ?? 0;
    renderRecords(records);
}

async function runBatch() {
    runButton.disabled = true;
    runButton.textContent = "Running";
    jobStatus.textContent = "Running";

    try {
        const response = await fetch(`/api/batch/import-s3-file?key=${encodeURIComponent(currentKey())}`, {
            method: "POST"
        });

        if (!response.ok) {
            throw new Error(`Batch failed with HTTP ${response.status}`);
        }

        const result = await response.json();
        jobStatus.textContent = result.status || "Completed";
        await refreshDashboard();
    } catch (error) {
        jobStatus.textContent = "Failed";
        alert(error.message);
    } finally {
        runButton.disabled = false;
        runButton.textContent = "Run Batch";
    }
}

function useExcelDemo() {
    keyInput.value = "sample:students.xlsx";
    jobStatus.textContent = "Ready";
    refreshDashboard();
}

function exportCsv() {
    window.location.href = `/api/batch/export?key=${encodeURIComponent(currentKey())}`;
}

runButton.addEventListener("click", runBatch);
useExcelButton.addEventListener("click", useExcelDemo);
refreshButton.addEventListener("click", refreshDashboard);
exportButton.addEventListener("click", exportCsv);
refreshDashboard();
