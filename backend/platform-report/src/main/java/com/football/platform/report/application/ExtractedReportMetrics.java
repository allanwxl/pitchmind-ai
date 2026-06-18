package com.football.platform.report.application;

import java.math.BigDecimal;

public record ExtractedReportMetrics(
        BigDecimal homeWinProbability,
        BigDecimal drawProbability,
        BigDecimal awayWinProbability,
        String predictedScore,
        Integer confidenceScore,
        String riskLevel
) {
}

