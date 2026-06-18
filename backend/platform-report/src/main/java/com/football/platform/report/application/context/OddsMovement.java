package com.football.platform.report.application.context;

import java.math.BigDecimal;
import java.util.Map;

public record OddsMovement(
        boolean abnormal,
        String summary,
        Map<String, BigDecimal> changes
) {
    public boolean isAbnormal() {
        return abnormal;
    }
}