package com.football.platform.report.application.structured;

import java.math.BigDecimal;
import java.util.List;

public record StructuredReport(
        String structuredJson,
        BigDecimal homeWinProbability,
        BigDecimal drawProbability,
        BigDecimal awayWinProbability,
        String predictedScore,
        String predictionDirection,
        String recommendation,
        Integer confidenceScore,
        String riskLevel,
        List<String> keyFactors
) {
}
