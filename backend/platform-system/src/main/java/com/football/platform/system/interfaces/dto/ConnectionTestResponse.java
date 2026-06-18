package com.football.platform.system.interfaces.dto;

import java.time.LocalDateTime;

public record ConnectionTestResponse(
        Boolean success,
        Long latencyMs,
        String message,
        LocalDateTime checkedAt
) {
}
