package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record RecentFormRequest(
        Long teamId,
        @NotBlank(message = "球队名称不能为空")
        String teamName,
        String leagueName,
        @NotNull(message = "比赛时间不能为空")
        LocalDateTime matchTime,
        @NotBlank(message = "对手不能为空")
        String opponentName,
        String homeAway,
        Integer goalsFor,
        Integer goalsAgainst,
        String result
) {
}
