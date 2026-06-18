package com.football.platform.admin.interfaces.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OverviewDashboardResponse(
        long todayMatches,
        long pendingReports,
        long publishedToday,
        long failedRuns,
        long totalRuns,
        BigDecimal failureRate,
        List<DashboardReport> recentReports,
        List<DashboardCrawlerRun> recentRuns,
        DashboardAiCallSummary aiCallSummary
) {
}
