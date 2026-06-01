package com.example.batchprocessing.dto;

import java.util.Map;

public record InputRecordDto(
        int rowNumber,
        Map<String, String> values
) {
}
