package com.example.batchprocessing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.scheduler")
public record SchedulerProperties(
        boolean enabled,
        String s3Key,
        String cron
) {
}
