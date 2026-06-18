package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record RecentFormResponse(
        Long id,
        Long teamId,
        String teamName,
        String leagueName,
        LocalDateTime matchTime,
        String opponentName,
        String homeAway,
        Integer goalsFor,
        Integer goalsAgainst,
        String result,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
