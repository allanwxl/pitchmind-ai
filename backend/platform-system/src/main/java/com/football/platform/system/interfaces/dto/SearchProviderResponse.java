package com.football.platform.system.interfaces.dto;

import java.time.LocalDateTime;

public record SearchProviderResponse(
        Long id,
        String name,
        String apiUrl,
        String apiKeyMasked,
        LocalDateTime keyRotatedAt,
        String providerType,
        Integer dailyLimit,
        Integer priority,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
