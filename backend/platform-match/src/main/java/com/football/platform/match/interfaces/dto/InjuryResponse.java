package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record InjuryResponse(
        Long id,
        Long matchId,
        Long teamId,
        String teamName,
        Long playerId,
        String playerName,
        String reason,
        String impactLevel,
        LocalDateTime expectedReturnAt,
        String status,
        String source,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
