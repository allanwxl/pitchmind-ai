package com.football.platform.api.interfaces.dto;

import com.football.platform.odds.interfaces.dto.LatestOddsResponse;
import java.time.LocalDateTime;

public record UserMatchListItemResponse(
        Long id,
        String leagueName,
        String season,
        LocalDateTime matchTime,
        String homeTeam,
        String awayTeam,
        String status,
        Integer homeScore,
        Integer awayScore,
        Integer confidenceScore,
        String riskLevel,
        String predictionDirection,
        LatestOddsResponse latestOdds
) {
}
