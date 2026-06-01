package com.example.batchprocessing.service;

import com.example.batchprocessing.dto.InputRecordDto;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FileParsingService {

    public List<InputRecordDto> parse(String key, byte[] fileContent) {
        String normalizedKey = key.toLowerCase();

        if (normalizedKey.endsWith(".csv")) {
            return parseCsv(fileContent);
        }

        if (normalizedKey.endsWith(".xlsx") || normalizedKey.endsWith(".xls")) {
            return parseExcel(fileContent);
        }

        throw new IllegalArgumentException("Only CSV, XLS, and XLSX files are supported: " + key);
    }

    public String detectFileType(String key) {
        String normalizedKey = key.toLowerCase();

        if (normalizedKey.endsWith(".csv")) {
            return "CSV";
        }

        if (normalizedKey.endsWith(".xlsx")) {
            return "XLSX";
        }

        if (normalizedKey.endsWith(".xls")) {
            return "XLS";
        }

        return "UNKNOWN";
    }

    private List<InputRecordDto> parseCsv(byte[] fileContent) {
        try (
                Reader reader = new InputStreamReader(new ByteArrayInputStream(fileContent), StandardCharsets.UTF_8);
                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {
            List<InputRecordDto> rows = new ArrayList<>();

            for (CSVRecord record : parser) {
                Map<String, String> values = new LinkedHashMap<>();
                for (String header : parser.getHeaderNames()) {
                    values.put(header, record.get(header));
                }
                rows.add(new InputRecordDto((int) record.getRecordNumber(), values));
            }

            return rows;
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot parse CSV file", exception);
        }
    }

    private List<InputRecordDto> parseExcel(byte[] fileContent) {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(fileContent))) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());

            if (headerRow == null) {
                return List.of();
            }

            List<String> headers = readHeaders(headerRow, formatter);
            List<InputRecordDto> rows = new ArrayList<>();

            for (int rowIndex = sheet.getFirstRowNum() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                Map<String, String> values = new LinkedHashMap<>();
                for (int cellIndex = 0; cellIndex < headers.size(); cellIndex++) {
                    Cell cell = row.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    values.put(headers.get(cellIndex), cell == null ? "" : formatter.formatCellValue(cell));
                }

                rows.add(new InputRecordDto(rowIndex - sheet.getFirstRowNum(), values));
            }

            return rows;
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot parse Excel file", exception);
        }
    }

    private List<String> readHeaders(Row headerRow, DataFormatter formatter) {
        List<String> headers = new ArrayList<>();

        for (int cellIndex = 0; cellIndex < headerRow.getLastCellNum(); cellIndex++) {
            Cell cell = headerRow.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            String header = cell == null ? "" : formatter.formatCellValue(cell).trim();
            headers.add(header.isBlank() ? "column_" + (cellIndex + 1) : header);
        }

        return headers;
    }
}
