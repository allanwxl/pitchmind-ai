package com.football.platform.admin.interfaces.dto;

import java.math.BigDecimal;

public record DashboardAiCallSummary(
        long totalCalls,
        long failedCalls,
        BigDecimal estimatedCost
) {
}
