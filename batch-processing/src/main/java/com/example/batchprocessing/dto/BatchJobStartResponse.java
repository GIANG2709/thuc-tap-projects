package com.example.batchprocessing.dto;

public record BatchJobStartResponse(
        Long jobExecutionId,
        String jobName,
        String status,
        String s3Key
) {
}
