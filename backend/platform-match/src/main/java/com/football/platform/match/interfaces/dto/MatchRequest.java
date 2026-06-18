package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record MatchRequest(
        String externalId,

        Long leagueId,

        @NotBlank(message = "赛事名称不能为空")
        String leagueName,

        String season,

        @NotNull(message = "比赛时间不能为空")
        LocalDateTime matchTime,

        Long homeTeamId,

        Long awayTeamId,

        @NotBlank(message = "主队不能为空")
        String homeTeam,

        @NotBlank(message = "客队不能为空")
        String awayTeam,

        @NotBlank(message = "比赛状态不能为空")
        String status,

        Integer homeScore,

        Integer awayScore
) {
}
