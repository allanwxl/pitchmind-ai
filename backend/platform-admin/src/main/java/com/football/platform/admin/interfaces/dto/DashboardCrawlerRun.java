package com.football.platform.admin.interfaces.dto;

import java.time.LocalDateTime;

public record DashboardCrawlerRun(
        Long id,
        Long jobId,
        String jobCode,
        String status,
        Integer successCount,
        Integer failureCount,
        Integer durationMs,
        String errorMessage,
        LocalDateTime startTime
) {
}
