package com.example.batchprocessing.dto;

public record BatchStatisticsResponse(
        String s3Key,
        long totalRows,
        long validRows,
        long invalidRows
) {
}
