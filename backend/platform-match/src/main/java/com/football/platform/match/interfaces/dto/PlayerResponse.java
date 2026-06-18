package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record PlayerResponse(
        Long id,
        Long teamId,
        String teamName,
        String name,
        String position,
        Integer shirtNumber,
        String nationality,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
