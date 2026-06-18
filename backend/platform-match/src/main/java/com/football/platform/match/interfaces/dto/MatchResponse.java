package com.football.platform.match.interfaces.dto;

import java.time.LocalDateTime;

public record MatchResponse(
        Long id,
        String externalId,
        Long leagueId,
        String leagueName,
        String season,
        LocalDateTime matchTime,
        Long homeTeamId,
        Long awayTeamId,
        String homeTeam,
        String awayTeam,
        String status,
        Integer homeScore,
        Integer awayScore,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
