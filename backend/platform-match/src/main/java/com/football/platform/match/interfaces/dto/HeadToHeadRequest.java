package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record HeadToHeadRequest(
        Long homeTeamId,
        Long awayTeamId,
        @NotBlank(message = "主队不能为空")
        String homeTeam,
        @NotBlank(message = "客队不能为空")
        String awayTeam,
        String leagueName,
        @NotNull(message = "比赛时间不能为空")
        LocalDateTime matchTime,
        Integer homeScore,
        Integer awayScore,
        String result
) {
}
