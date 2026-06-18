package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record TeamResponse(
        Long id,
        Long leagueId,
        String leagueName,
        String name,
        String shortName,
        String country,
        String city,
        String logoUrl,
        Integer ranking,
        Integer points,
        String formText,
        Integer status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
