package com.football.platform.report.interfaces.dto;

import java.math.BigDecimal;
import java.util.Map;

public record AccuracyOverviewResponse(
        long totalReports,
        long evaluatedReports,
        BigDecimal winDrawWinHitRate,
        BigDecimal scoreHitRate,
        BigDecimal anyHitRate,
        BigDecimal averageConfidence,
        BigDecimal wilsonLower,
        BigDecimal wilsonUpper,
        AccuracyRiskDistribution riskDistribution
) {
}
