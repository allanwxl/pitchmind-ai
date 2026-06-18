package com.football.platform.ai.interfaces.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AiCallLogResponse(
        Long id,
        Long providerId,
        String providerName,
        String modelName,
        Long agentId,
        String agentName,
        Long matchId,
        String requestId,
        Integer promptTokens,
        Integer completionTokens,
        Integer totalTokens,
        BigDecimal unitPrice,
        BigDecimal estimatedCost,
        Integer retryCount,
        Integer retriable,
        Integer latencyMs,
        Integer success,
        String errorMessage,
        LocalDateTime createdAt
) {
}
