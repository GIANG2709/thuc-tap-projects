package com.example.batchprocessing.job;

import com.example.batchprocessing.dto.InputRecordDto;
import com.example.batchprocessing.entity.ProcessedRecord;
import com.example.batchprocessing.processor.InputRecordProcessor;
import com.example.batchprocessing.service.FileParsingService;
import com.example.batchprocessing.service.S3FileService;
import com.example.batchprocessing.writer.ProcessedRecordWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

@Configuration
public class S3BatchJobConfig {

    @Bean
    public Job importS3FileJob(JobRepository jobRepository, Step importS3FileStep) {
        return new JobBuilder("importS3FileJob", jobRepository)
                .start(importS3FileStep)
                .build();
    }

    @Bean
    public Step importS3FileStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<InputRecordDto> s3FileItemReader,
            InputRecordProcessor processor,
            ProcessedRecordWriter writer
    ) {
        return new StepBuilder("importS3FileStep", jobRepository)
                .<InputRecordDto, ProcessedRecord>chunk(50, transactionManager)
                .reader(s3FileItemReader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    @StepScope
    public ItemReader<InputRecordDto> s3FileItemReader(
            S3FileService s3FileService,
            FileParsingService fileParsingService,
            @Value("#{jobParameters['s3Key']}") String s3Key
    ) {
        byte[] fileContent = s3FileService.downloadFile(s3Key);
        List<InputRecordDto> rows = fileParsingService.parse(s3Key, fileContent);
        return new ListItemReader<>(rows);
    }
}
