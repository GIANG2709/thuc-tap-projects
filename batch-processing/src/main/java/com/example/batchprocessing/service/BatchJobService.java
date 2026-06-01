package com.example.batchprocessing.service;

import com.example.batchprocessing.dto.BatchJobStartResponse;
import com.example.batchprocessing.repository.ProcessedRecordRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class BatchJobService {

    private final JobLauncher jobLauncher;
    private final Job importS3FileJob;
    private final ProcessedRecordRepository processedRecordRepository;

    public BatchJobService(
            JobLauncher jobLauncher,
            Job importS3FileJob,
            ProcessedRecordRepository processedRecordRepository
    ) {
        this.jobLauncher = jobLauncher;
        this.importS3FileJob = importS3FileJob;
        this.processedRecordRepository = processedRecordRepository;
    }

    public BatchJobStartResponse runImportS3FileJob(String s3Key) throws Exception {
        processedRecordRepository.deleteBySourceFile(s3Key);

        JobParameters parameters = new JobParametersBuilder()
                .addString("s3Key", s3Key)
                .addLong("startedAt", Instant.now().toEpochMilli())
                .toJobParameters();

        JobExecution execution = jobLauncher.run(importS3FileJob, parameters);

        return new BatchJobStartResponse(
                execution.getId(),
                importS3FileJob.getName(),
                execution.getStatus().name(),
                s3Key
        );
    }
}
