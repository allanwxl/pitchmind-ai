package com.football.platform.system.interfaces.dto;

import java.time.LocalDateTime;

public record AiAgentResponse(
        Long id,
        String name,
        Long providerId,
        String systemPrompt,
        String userPromptTemplate,
        String outputFormat,
        Integer sortOrder,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

