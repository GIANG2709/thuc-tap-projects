package com.example.batchprocessing.processor;

import com.example.batchprocessing.dto.InputRecordDto;
import com.example.batchprocessing.entity.ProcessedRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@StepScope
public class InputRecordProcessor implements ItemProcessor<InputRecordDto, ProcessedRecord> {

    private final ObjectMapper objectMapper;
    private final String sourceFile;

    public InputRecordProcessor(
            ObjectMapper objectMapper,
            @Value("#{jobParameters['s3Key']}") String sourceFile
    ) {
        this.objectMapper = objectMapper;
        this.sourceFile = sourceFile;
    }

    @Override
    public ProcessedRecord process(InputRecordDto item) {
        ProcessedRecord record = new ProcessedRecord();
        record.setSourceFile(sourceFile);
        record.setRowNumber(item.rowNumber());
        record.setFieldCount(item.values().size());
        record.setProcessedAt(LocalDateTime.now());
        record.setOriginalValues(toJson(item));

        boolean hasEmptyValue = item.values().values().stream()
                .anyMatch(value -> value == null || value.isBlank());

        if (hasEmptyValue) {
            record.setStatus("INVALID");
            record.setErrorMessage("Record contains empty value");
        } else {
            record.setStatus("VALID");
        }

        return record;
    }

    private String toJson(InputRecordDto item) {
        try {
            return objectMapper.writeValueAsString(item.values());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot serialize input record", exception);
        }
    }
}
