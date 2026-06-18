package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record NewsResponse(
        Long id,
        Long matchId,
        Long teamId,
        String teamName,
        String title,
        String url,
        String source,
        String summary,
        String sentiment,
        String impactLevel,
        String keywords,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
