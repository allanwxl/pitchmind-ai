package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record LeagueResponse(
        Long id,
        String country,
        String name,
        String levelName,
        String season,
        String logoUrl,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
