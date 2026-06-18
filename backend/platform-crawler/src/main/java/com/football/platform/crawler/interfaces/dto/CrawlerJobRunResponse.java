package com.football.platform.crawler.interfaces.dto;

import java.time.LocalDateTime;

public record CrawlerJobRunResponse(
        Long id,
        Long jobId,
        String jobCode,
        String triggerType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer durationMs,
        String status,
        Integer retryCount,
        Integer successCount,
        Integer failureCount,
        String message,
        String errorMessage,
        String traceId,
        LocalDateTime createdAt
) {
}
