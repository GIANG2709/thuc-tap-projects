package com.example.batchprocessing.scheduler;

import com.example.batchprocessing.config.SchedulerProperties;
import com.example.batchprocessing.dto.BatchJobStartResponse;
import com.example.batchprocessing.service.BatchJobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchJobScheduler {

    private static final Logger logger = LoggerFactory.getLogger(BatchJobScheduler.class);

    private final SchedulerProperties properties;
    private final BatchJobService batchJobService;

    public BatchJobScheduler(SchedulerProperties properties, BatchJobService batchJobService) {
        this.properties = properties;
        this.batchJobService = batchJobService;
    }

    @Scheduled(cron = "${app.scheduler.cron}")
    public void runScheduledImportJob() {
        if (!properties.enabled()) {
            logger.info("Scheduled batch job is disabled");
            return;
        }

        try {
            BatchJobStartResponse response = batchJobService.runImportS3FileJob(properties.s3Key());
            logger.info(
                    "Scheduled batch job started. executionId={}, status={}, s3Key={}",
                    response.jobExecutionId(),
                    response.status(),
                    response.s3Key()
            );
        } catch (Exception exception) {
            logger.error("Scheduled batch job failed for s3Key={}", properties.s3Key(), exception);
        }
    }
}
