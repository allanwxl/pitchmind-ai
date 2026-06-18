package com.football.platform.odds.interfaces.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MatchOddsResponse(
        Long id,
        Long matchId,
        String oddsType,
        String marketName,
        BigDecimal homeWin,
        BigDecimal draw,
        BigDecimal awayWin,
        BigDecimal homeLine,
        BigDecimal awayLine,
        BigDecimal handicap,
        BigDecimal overUnderLine,
        BigDecimal overOdds,
        BigDecimal underOdds,
        String source,
        String changeDirection,
        LocalDateTime collectTime,
        LocalDateTime createdAt
) {
}
