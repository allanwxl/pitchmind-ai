package com.football.platform.crawler.interfaces.dto;

import java.time.LocalDateTime;

public record CrawlerJobResponse(
        Long id,
        String jobCode,
        String jobName,
        String jobType,
        Long dataSourceId,
        Long searchProviderId,
        String cronExpression,
        Integer enabled,
        Integer priority,
        Integer timeoutSeconds,
        Integer maxRetry,
        String paramsJson,
        String remark,
        LocalDateTime lastRunAt,
        String lastRunStatus,
        Long lastRunId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
