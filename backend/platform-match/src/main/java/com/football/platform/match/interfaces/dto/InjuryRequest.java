package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record InjuryRequest(
        @NotNull(message = "比赛不能为空")
        Long matchId,
        Long teamId,
        Long playerId,
        @NotBlank(message = "球员名称不能为空")
        String playerName,
        String reason,
        String impactLevel,
        LocalDateTime expectedReturnAt,
        String status,
        String source
) {
}
