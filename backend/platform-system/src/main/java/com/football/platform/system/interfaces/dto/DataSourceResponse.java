package com.football.platform.system.interfaces.dto;

import java.time.LocalDateTime;

public record DataSourceResponse(
        Long id,
        String name,
        String sourceType,
        String apiUrl,
        String apiKeyMasked,
        LocalDateTime keyRotatedAt,
        String authType,
        String requestMethod,
        String headersJson,
        String paramsJson,
        Integer rateLimitPerMinute,
        Integer priority,
        Integer status,
        String remark,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
