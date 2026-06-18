package com.football.platform.report.application.context;

import com.football.platform.match.interfaces.dto.MatchResponse;

public record MatchContext(
        MatchResponse match,
        String text,
        OddsMovement movement,
        int newsCount,
        int injuryCount
) {
}