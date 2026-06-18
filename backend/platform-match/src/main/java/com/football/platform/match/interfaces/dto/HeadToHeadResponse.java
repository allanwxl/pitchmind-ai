package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record HeadToHeadResponse(
        Long id,
        Long homeTeamId,
        Long awayTeamId,
        String homeTeam,
        String awayTeam,
        String leagueName,
        LocalDateTime matchTime,
        Integer homeScore,
        Integer awayScore,
        String result,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
