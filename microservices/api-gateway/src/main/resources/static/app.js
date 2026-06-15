const state = {
    users: [],
    products: [],
    orders: [],
    currentPage: "overview",
    modalType: null,
    editingId: null,
    search: { users: "", products: "", orders: "" },
    orderStatus: ""
};

const api = {
    users: "/api/users",
    products: "/api/products",
    orders: "/api/orders"
};

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

document.addEventListener("DOMContentLoaded", () => {
    bindNavigation();
    bindActions();
    setCurrentDate();
    loadAll();
});

function bindNavigation() {
    $$(".nav-item").forEach(button => button.addEventListener("click", () => showPage(button.dataset.page)));
    $$("[data-go]").forEach(button => button.addEventListener("click", () => showPage(button.dataset.go)));

    $("#menu-button").addEventListener("click", () => $("#sidebar").classList.toggle("open"));
    document.addEventListener("keydown", event => {
        if (event.ctrlKey && event.key.toLowerCase() === "k") {
            event.preventDefault();
            $("#global-search").focus();
        }
        if (event.key === "Escape") closeModal();
    });
}

function bindActions() {
    $$("[data-open-modal]").forEach(button =>
        button.addEventListener("click", () => openModal(button.dataset.openModal))
    );
    $("#modal-close").addEventListener("click", closeModal);
    $("#modal-cancel").addEventListener("click", closeModal);
    $("#modal-backdrop").addEventListener("click", event => {
        if (event.target === event.currentTarget) closeModal();
    });
    $("#entity-form").addEventListener("submit", submitForm);
    $("#refresh-button").addEventListener("click", loadAll);
    $("#global-search").addEventListener("input", event => {
        if (state.currentPage === "users" || state.currentPage === "products" || state.currentPage === "orders") {
            state.search[state.currentPage] = event.target.value.toLowerCase().trim();
            renderCurrentPage();
        }
    });
    $$("[data-table-search]").forEach(input => input.addEventListener("input", event => {
        const page = input.dataset.tableSearch;
        state.search[page] = event.target.value.toLowerCase().trim();
        if ($("#global-search").value !== event.target.value) $("#global-search").value = event.target.value;
        renderCurrentPage();
    }));
    $("#order-filter").addEventListener("change", event => {
        state.orderStatus = event.target.value;
        renderOrders();
    });
}

function showPage(page) {
    state.currentPage = page;
    $$(".page").forEach(section => section.classList.toggle("active", section.id === `page-${page}`));
    $$(".nav-item").forEach(button => button.classList.toggle("active", button.dataset.page === page));
    $("#sidebar").classList.remove("open");
    $("#global-search").value = state.search[page] || "";
    renderCurrentPage();
}

async function loadAll() {
    const refresh = $("#refresh-button");
    refresh.classList.add("loading");
    try {
        const [users, products, orders] = await Promise.all([
            request(api.users),
            request(api.products),
            request(api.orders)
        ]);
        state.users = users;
        state.products = products;
        state.orders = orders;
        renderAll();
    } catch (error) {
        toast(error.message || "Không thể tải dữ liệu từ hệ thống.", true);
    } finally {
        refresh.classList.remove("loading");
    }
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: { "Content-Type": "application/json", ...(options.headers || {}) }
    });
    if (!response.ok) {
        let detail = "";
        try {
            const body = await response.json();
            detail = body.detail || body.message || "";
        } catch (_) {
            detail = await response.text();
        }
        throw new Error(detail || `Yêu cầu thất bại (${response.status})`);
    }
    return response.status === 204 ? null : response.json();
}

function renderAll() {
    renderOverview();
    renderUsers();
    renderProducts();
    renderOrders();
    $("#nav-user-count").textContent = state.users.length;
    $("#nav-product-count").textContent = state.products.length;
    $("#nav-order-count").textContent = state.orders.length;
}

function renderCurrentPage() {
    if (state.currentPage === "users") renderUsers();
    if (state.currentPage === "products") renderProducts();
    if (state.currentPage === "orders") renderOrders();
}

function renderOverview() {
    const revenue = state.orders
        .filter(order => order.status !== "CANCELLED")
        .reduce((total, order) => total + Number(order.totalPrice || 0), 0);
    const totalStock = state.products.reduce((total, product) => total + Number(product.stock || 0), 0);
    const healthy = state.products.filter(product => product.stock > 5).length;
    const low = state.products.filter(product => product.stock > 0 && product.stock <= 5).length;
    const empty = state.products.filter(product => product.stock === 0).length;
    const totalProducts = Math.max(state.products.length, 1);

    $("#metric-users").textContent = state.users.length;
    $("#metric-products").textContent = state.products.length;
    $("#metric-orders").textContent = state.orders.length;
    $("#metric-revenue").textContent = money(revenue);
    $("#stock-total").textContent = totalStock;
    $("#healthy-products").textContent = healthy;
    $("#low-products").textContent = low;
    $("#empty-products").textContent = empty;

    const healthyStop = Math.round(healthy / totalProducts * 100);
    const lowStop = healthyStop + Math.round(low / totalProducts * 100);
    $("#stock-donut").style.background =
        `conic-gradient(var(--green) 0 ${healthyStop}%, var(--orange) ${healthyStop}% ${lowStop}%, #e6e8ee ${lowStop}% 100%)`;

    const recent = [...state.orders].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)).slice(0, 4);
    $("#recent-orders").innerHTML = recent.length ? recent.map(order => `
        <div class="recent-item">
            <div class="recent-icon">#${order.id}</div>
            <div class="recent-copy">
                <strong>${escapeHtml(userName(order.userId))}</strong>
                <span>${escapeHtml(productName(order.productId))} · ${formatDate(order.createdAt)}</span>
            </div>
            <div class="recent-value">
                <strong>${money(order.totalPrice)}</strong>
                ${statusBadge(order.status)}
            </div>
        </div>
    `).join("") : emptyInline("Chưa có hoạt động đơn hàng.");
}

function renderUsers() {
    const query = state.search.users;
    const users = state.users.filter(user =>
        `${user.name} ${user.email} ${user.id}`.toLowerCase().includes(query)
    );
    $("#users-result-count").textContent = `${users.length} kết quả`;
    $("#users-table").innerHTML = users.map(user => `
        <tr>
            <td>
                <div class="user-cell">
                    <div class="table-avatar">${initials(user.name)}</div>
                    <div><strong>${escapeHtml(user.name)}</strong><span>Khách hàng hệ thống</span></div>
                </div>
            </td>
            <td>${escapeHtml(user.email)}</td>
            <td><span class="id-chip">USR-${String(user.id).padStart(4, "0")}</span></td>
            <td class="actions-cell">
                <button class="action-button" onclick="editUser(${user.id})">Sửa</button>
                <button class="action-button danger" onclick="removeEntity('users', ${user.id})">Xóa</button>
            </td>
        </tr>
    `).join("");
    toggleEmpty("users-empty", users.length === 0);
}

function renderProducts() {
    const query = state.search.products;
    const products = state.products.filter(product =>
        `${product.name} ${product.price} ${product.stock}`.toLowerCase().includes(query)
    );
    $("#product-cards").innerHTML = products.map(product => `
        <article class="product-card">
            <div class="product-visual"><span>${escapeHtml(product.name.slice(0, 1).toUpperCase())}</span></div>
            <div class="product-card-top">
                <div>
                    <h3>${escapeHtml(product.name)}</h3>
                    <span class="price">${money(product.price)}</span>
                </div>
                ${stockBadge(product.stock)}
            </div>
            <div class="product-card-actions">
                <button class="action-button" onclick="editProduct(${product.id})">Chỉnh sửa</button>
                <button class="action-button danger" onclick="removeEntity('products', ${product.id})">Xóa</button>
            </div>
        </article>
    `).join("");
    toggleEmpty("products-empty", products.length === 0);
}

function renderOrders() {
    const query = state.search.orders;
    const orders = [...state.orders]
        .filter(order => !state.orderStatus || order.status === state.orderStatus)
        .filter(order => `${order.id} ${order.userId} ${order.productId} ${userName(order.userId)} ${productName(order.productId)}`
            .toLowerCase().includes(query))
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

    $("#orders-table").innerHTML = orders.map(order => `
        <tr>
            <td><strong>#ORD-${String(order.id).padStart(4, "0")}</strong><br><small>${formatDate(order.createdAt)}</small></td>
            <td>${escapeHtml(userName(order.userId))}<br><small>ID: ${order.userId}</small></td>
            <td>${escapeHtml(productName(order.productId))}<br><small>ID: ${order.productId}</small></td>
            <td>${order.quantity}</td>
            <td><strong>${money(order.totalPrice)}</strong></td>
            <td>
                <select class="status-select" onchange="changeOrderStatus(${order.id}, this.value)">
                    ${statusOptions(order.status)}
                </select>
            </td>
            <td class="actions-cell">
                <button class="action-button danger" onclick="removeEntity('orders', ${order.id})">Xóa</button>
            </td>
        </tr>
    `).join("");
    toggleEmpty("orders-empty", orders.length === 0);
}

function openModal(type, entity = null) {
    state.modalType = type;
    state.editingId = entity?.id || null;
    const editing = Boolean(entity);
    $("#modal-eyebrow").textContent = editing ? "CẬP NHẬT" : "THÊM MỚI";
    $("#modal-title").textContent = modalTitle(type, editing);
    $("#form-fields").innerHTML = formFields(type, entity);
    $("#form-submit").textContent = editing ? "Lưu thay đổi" : "Tạo mới";
    $("#modal-backdrop").classList.add("open");
    setTimeout(() => $("#form-fields input, #form-fields select")?.focus(), 80);
}

function closeModal() {
    $("#modal-backdrop").classList.remove("open");
    $("#entity-form").reset();
    state.modalType = null;
    state.editingId = null;
}

function modalTitle(type, editing) {
    const names = { user: "người dùng", product: "sản phẩm", order: "đơn hàng" };
    return `${editing ? "Chỉnh sửa" : "Tạo"} ${names[type]}`;
}

function formFields(type, entity) {
    if (type === "user") return `
        <div class="form-group"><label>HỌ VÀ TÊN</label><input name="name" required maxlength="120" value="${attr(entity?.name)}" placeholder="Ví dụ: Nguyễn Văn An"></div>
        <div class="form-group"><label>EMAIL</label><input name="email" type="email" required value="${attr(entity?.email)}" placeholder="name@example.com"></div>
    `;
    if (type === "product") return `
        <div class="form-group"><label>TÊN SẢN PHẨM</label><input name="name" required maxlength="150" value="${attr(entity?.name)}" placeholder="Ví dụ: Laptop Pro"></div>
        <div class="form-grid">
            <div class="form-group"><label>GIÁ BÁN (VND)</label><input name="price" type="number" min="0" step="1000" required value="${attr(entity?.price)}"></div>
            <div class="form-group"><label>TỒN KHO</label><input name="stock" type="number" min="0" required value="${attr(entity?.stock ?? 0)}"></div>
        </div>
    `;
    return `
        <div class="form-grid">
            <div class="form-group"><label>NGƯỜI DÙNG</label><select name="userId" required>${userOptions()}</select></div>
            <div class="form-group"><label>SẢN PHẨM</label><select name="productId" id="order-product" required>${productOptions()}</select></div>
            <div class="form-group full"><label>SỐ LƯỢNG</label><input name="quantity" type="number" min="1" value="1" required></div>
        </div>
        <span class="form-hint">Giá bán được order-service lấy trực tiếp từ product-service để bảo đảm chính xác.</span>
    `;
}

async function submitForm(event) {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.currentTarget));
    let url;
    let method;
    let payload;

    if (state.modalType === "user") {
        url = state.editingId ? `${api.users}/${state.editingId}` : api.users;
        method = state.editingId ? "PUT" : "POST";
        payload = { name: data.name.trim(), email: data.email.trim() };
    } else if (state.modalType === "product") {
        url = state.editingId ? `${api.products}/${state.editingId}` : api.products;
        method = state.editingId ? "PUT" : "POST";
        payload = { name: data.name.trim(), price: Number(data.price), stock: Number(data.stock) };
    } else {
        url = api.orders;
        method = "POST";
        payload = {
            userId: Number(data.userId),
            productId: Number(data.productId),
            quantity: Number(data.quantity)
        };
    }

    const button = $("#form-submit");
    button.disabled = true;
    button.textContent = "Đang lưu...";
    try {
        await request(url, { method, body: JSON.stringify(payload) });
        closeModal();
        toast("Dữ liệu đã được lưu thành công.");
        await loadAll();
    } catch (error) {
        toast(error.message, true);
    } finally {
        button.disabled = false;
    }
}

window.editUser = id => openModal("user", state.users.find(user => user.id === id));
window.editProduct = id => openModal("product", state.products.find(product => product.id === id));

window.removeEntity = async (collection, id) => {
    const labels = { users: "người dùng", products: "sản phẩm", orders: "đơn hàng" };
    if (!confirm(`Bạn có chắc muốn xóa ${labels[collection]} này?`)) return;
    try {
        await request(`${api[collection]}/${id}`, { method: "DELETE" });
        toast("Đã xóa dữ liệu.");
        await loadAll();
    } catch (error) {
        toast(error.message, true);
    }
};

window.changeOrderStatus = async (id, status) => {
    try {
        await request(`${api.orders}/${id}/status`, {
            method: "PATCH",
            body: JSON.stringify({ status })
        });
        toast("Đã cập nhật trạng thái đơn hàng.");
        await loadAll();
    } catch (error) {
        toast(error.message, true);
    }
};

function setCurrentDate() {
    $("#current-date").textContent = new Intl.DateTimeFormat("vi-VN", {
        weekday: "long", day: "2-digit", month: "2-digit", year: "numeric"
    }).format(new Date());
}

function userName(id) {
    return state.users.find(user => user.id === id)?.name || `Người dùng #${id}`;
}

function productName(id) {
    return state.products.find(product => product.id === id)?.name || `Sản phẩm #${id}`;
}

function money(value) {
    return `${new Intl.NumberFormat("vi-VN").format(Number(value || 0))} ₫`;
}

function formatDate(value) {
    if (!value) return "Không rõ thời gian";
    return new Intl.DateTimeFormat("vi-VN", {
        day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit"
    }).format(new Date(value));
}

function initials(name = "") {
    return name.split(/\s+/).filter(Boolean).slice(-2).map(part => part[0]).join("").toUpperCase() || "U";
}

function stockBadge(stock) {
    if (stock === 0) return `<span class="stock-pill empty">Hết hàng</span>`;
    if (stock <= 5) return `<span class="stock-pill low">Còn ${stock}</span>`;
    return `<span class="stock-pill ok">Còn ${stock}</span>`;
}

function statusBadge(status) {
    const labels = {
        CREATED: "Mới tạo", CONFIRMED: "Đã xác nhận", SHIPPING: "Đang giao",
        COMPLETED: "Hoàn thành", CANCELLED: "Đã hủy"
    };
    return `<span class="status-badge status-${String(status).toLowerCase()}">${labels[status] || escapeHtml(status)}</span>`;
}

function statusOptions(current) {
    const options = {
        CREATED: "Mới tạo", CONFIRMED: "Đã xác nhận", SHIPPING: "Đang giao",
        COMPLETED: "Hoàn thành", CANCELLED: "Đã hủy"
    };
    return Object.entries(options).map(([value, label]) =>
        `<option value="${value}" ${value === current ? "selected" : ""}>${label}</option>`
    ).join("");
}

function userOptions() {
    if (!state.users.length) return `<option value="">Chưa có người dùng</option>`;
    return `<option value="">Chọn người dùng</option>` + state.users.map(user =>
        `<option value="${user.id}">${escapeHtml(user.name)} · ${escapeHtml(user.email)}</option>`
    ).join("");
}

function productOptions() {
    if (!state.products.length) return `<option value="">Chưa có sản phẩm</option>`;
    return `<option value="">Chọn sản phẩm</option>` + state.products.map(product =>
        `<option value="${product.id}">${escapeHtml(product.name)} · ${money(product.price)}</option>`
    ).join("");
}

function emptyInline(message) {
    return `<div class="empty-state visible"><div class="empty-icon">▣</div><p>${message}</p></div>`;
}

function toggleEmpty(id, visible) {
    $(`#${id}`).classList.toggle("visible", visible);
}

function toast(message, error = false) {
    const element = document.createElement("div");
    element.className = `toast${error ? " error" : ""}`;
    element.textContent = message;
    $("#toast-container").appendChild(element);
    setTimeout(() => element.remove(), 3500);
}

function attr(value) {
    return escapeHtml(String(value ?? "")).replaceAll('"', "&quot;");
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
