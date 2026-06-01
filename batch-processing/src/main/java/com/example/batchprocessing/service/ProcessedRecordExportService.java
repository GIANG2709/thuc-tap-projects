package com.example.batchprocessing.service;

import com.example.batchprocessing.entity.ProcessedRecord;
import com.example.batchprocessing.repository.ProcessedRecordRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

@Service
public class ProcessedRecordExportService {

    private final ProcessedRecordRepository repository;

    public ProcessedRecordExportService(ProcessedRecordRepository repository) {
        this.repository = repository;
    }

    public String exportToCsv(String sourceFile) {
        List<ProcessedRecord> records = repository.findBySourceFileOrderByRowNumberAsc(sourceFile);

        try (StringWriter writer = new StringWriter();
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader("id", "sourceFile", "rowNumber", "status", "fieldCount", "processedAt", "errorMessage", "originalValues")
                     .build())) {

            for (ProcessedRecord record : records) {
                printer.printRecord(
                        record.getId(),
                        record.getSourceFile(),
                        record.getRowNumber(),
                        record.getStatus(),
                        record.getFieldCount(),
                        record.getProcessedAt(),
                        record.getErrorMessage(),
                        record.getOriginalValues()
                );
            }

            printer.flush();
            return writer.toString();
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot export processed records to CSV", exception);
        }
    }
}
