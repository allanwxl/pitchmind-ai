package com.football.platform.report.interfaces.dto;

import java.math.BigDecimal;

public record AccuracyBreakdownItem(
        String dimension,
        long sampleSize,
        BigDecimal winDrawWinHitRate,
        BigDecimal scoreHitRate,
        BigDecimal anyHitRate,
        BigDecimal wilsonLower,
        BigDecimal wilsonUpper
) {
}
