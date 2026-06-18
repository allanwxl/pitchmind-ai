package com.football.platform.api.interfaces.dto;

import com.football.platform.odds.interfaces.dto.LatestOddsResponse;
import com.football.platform.match.interfaces.dto.MatchDataBundleResponse;
import java.time.LocalDateTime;

public record UserMatchDetailResponse(
        Long id,
        String leagueName,
        String season,
        LocalDateTime matchTime,
        String homeTeam,
        String awayTeam,
        String status,
        Integer homeScore,
        Integer awayScore,
        LatestOddsResponse latestOdds,
        MatchDataBundleResponse dataBundle,
        String riskNotice
) {
}
