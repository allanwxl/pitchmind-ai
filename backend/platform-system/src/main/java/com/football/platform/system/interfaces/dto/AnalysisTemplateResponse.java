package com.football.platform.system.interfaces.dto;

import java.time.LocalDateTime;

public record AnalysisTemplateResponse(
        Long id,
        String name,
        String templateType,
        String scene,
        String title,
        String content,
        String variablesJson,
        String outputFormat,
        Integer version,
        Integer defaultFlag,
        Integer status,
        String remark,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
