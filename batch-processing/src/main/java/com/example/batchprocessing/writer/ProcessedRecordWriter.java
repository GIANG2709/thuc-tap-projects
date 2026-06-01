package com.example.batchprocessing.writer;

import com.example.batchprocessing.entity.ProcessedRecord;
import com.example.batchprocessing.repository.ProcessedRecordRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
public class ProcessedRecordWriter implements ItemWriter<ProcessedRecord> {

    private final ProcessedRecordRepository repository;

    public ProcessedRecordWriter(ProcessedRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    public void write(Chunk<? extends ProcessedRecord> chunk) {
        repository.saveAll(chunk.getItems());
    }
}
