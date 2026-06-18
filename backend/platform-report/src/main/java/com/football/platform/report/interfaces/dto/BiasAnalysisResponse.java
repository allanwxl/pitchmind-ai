package com.football.platform.report.interfaces.dto;

import java.math.BigDecimal;

public record BiasAnalysisResponse(
        BigDecimal brierScore,
        BigDecimal overConfidence,
        BigDecimal coldMissRate,
        int highConfidenceSamples,
        int highRiskSamples
) {
}
