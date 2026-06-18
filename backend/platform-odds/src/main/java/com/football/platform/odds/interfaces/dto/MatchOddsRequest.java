package com.football.platform.odds.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MatchOddsRequest(
        @NotBlank(message = "赔率类型不能为空")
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

        @NotNull(message = "采集时间不能为空")
        LocalDateTime collectTime
) {
}
