package com.example.batchprocessing.dto;

import java.util.List;

public record S3FileReadResponse(
        String bucket,
        String key,
        String fileType,
        int totalRows,
        List<InputRecordDto> rows
) {
}
