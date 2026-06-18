package com.football.platform.report.interfaces.dto;

import java.util.Map;

public record AccuracyRiskDistribution(
        long low,
        long medium,
        long high,
        Map<String, Long> raw
) {
}
