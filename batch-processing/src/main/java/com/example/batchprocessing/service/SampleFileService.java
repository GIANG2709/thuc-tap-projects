package com.example.batchprocessing.service;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class SampleFileService {

    private static final String[][] STUDENT_ROWS = {
            {"studentId", "name", "email", "score"},
            {"SV001", "Nguyen Van A", "a@example.com", "8.5"},
            {"SV002", "Tran Thi B", "b@example.com", "9.0"},
            {"SV003", "Le Van C", "", "7.0"},
            {"SV004", "Pham Thi D", "d@example.com", "6.5"}
    };

    public byte[] createStudentExcelFile() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("students");

            for (int rowIndex = 0; rowIndex < STUDENT_ROWS.length; rowIndex++) {
                Row row = sheet.createRow(rowIndex);
                for (int cellIndex = 0; cellIndex < STUDENT_ROWS[rowIndex].length; cellIndex++) {
                    row.createCell(cellIndex).setCellValue(STUDENT_ROWS[rowIndex][cellIndex]);
                }
            }

            for (int cellIndex = 0; cellIndex < STUDENT_ROWS[0].length; cellIndex++) {
                sheet.autoSizeColumn(cellIndex);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot create sample Excel file", exception);
        }
    }
}
