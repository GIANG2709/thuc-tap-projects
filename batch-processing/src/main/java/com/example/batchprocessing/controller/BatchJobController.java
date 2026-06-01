package com.example.batchprocessing.controller;

import com.example.batchprocessing.dto.BatchJobStartResponse;
import com.example.batchprocessing.dto.BatchStatisticsResponse;
import com.example.batchprocessing.entity.ProcessedRecord;
import com.example.batchprocessing.repository.ProcessedRecordRepository;
import com.example.batchprocessing.service.BatchJobService;
import com.example.batchprocessing.service.ProcessedRecordExportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/batch")
public class BatchJobController {

    private final BatchJobService batchJobService;
    private final ProcessedRecordRepository processedRecordRepository;
    private final ProcessedRecordExportService exportService;

    public BatchJobController(
            BatchJobService batchJobService,
            ProcessedRecordRepository processedRecordRepository,
            ProcessedRecordExportService exportService
    ) {
        this.batchJobService = batchJobService;
        this.processedRecordRepository = processedRecordRepository;
        this.exportService = exportService;
    }

    @PostMapping("/import-s3-file")
    public BatchJobStartResponse importS3File(@RequestParam String key) throws Exception {
        return batchJobService.runImportS3FileJob(key);
    }

    @GetMapping("/processed-records")
    public List<ProcessedRecord> getProcessedRecords(@RequestParam String key) {
        return processedRecordRepository.findBySourceFileOrderByRowNumberAsc(key);
    }

    @GetMapping("/statistics")
    public BatchStatisticsResponse getStatistics(@RequestParam String key) {
        long totalRows = processedRecordRepository.countBySourceFile(key);
        long validRows = processedRecordRepository.countBySourceFileAndStatus(key, "VALID");
        long invalidRows = processedRecordRepository.countBySourceFileAndStatus(key, "INVALID");

        return new BatchStatisticsResponse(key, totalRows, validRows, invalidRows);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportProcessedRecords(@RequestParam String key) {
        byte[] csvBytes = exportService.exportToCsv(key).getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("processed-records.csv")
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csvBytes);
    }
}
