package com.football.platform.system.interfaces.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AiProviderResponse(
        Long id,
        String name,
        String apiBaseUrl,
        String apiKeyMasked,
        LocalDateTime keyRotatedAt,
        String modelName,
        BigDecimal temperature,
        Integer maxTokens,
        Integer timeoutSeconds,
        Integer priority,
        BigDecimal unitPrice,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
