package com.football.platform.ai.interfaces.dto;

import java.math.BigDecimal;
import java.util.List;

public record AiCallLogSummaryResponse(
        long totalCalls,
        long successCalls,
        long failedCalls,
        double successRate,
        long totalTokens,
        long promptTokens,
        long completionTokens,
        long averageLatencyMs,
        BigDecimal totalEstimatedCost,
        List<ProviderCostBreakdown> providerBreakdown
) {
    public record ProviderCostBreakdown(
            Long providerId,
            String providerName,
            long calls,
            long totalTokens,
            BigDecimal estimatedCost
    ) {
    }
}
