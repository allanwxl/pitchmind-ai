package com.football.platform.system.interfaces.dto;

import java.time.LocalDateTime;

public record OperationLogResponse(
        Long id,
        Long operatorId,
        String operatorName,
        String module,
        String action,
        String targetType,
        Long targetId,
        String summary,
        String beforeJson,
        String afterJson,
        String ipAddress,
        String userAgent,
        String traceId,
        Integer success,
        String errorMessage,
        LocalDateTime createdAt
) {
}
