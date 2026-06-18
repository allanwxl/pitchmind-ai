package com.football.platform.report.interfaces.dto;

import jakarta.validation.constraints.NotNull;

public record MatchResultRequest(
        @NotNull(message = "主队比分不能为空")
        Integer homeScore,

        @NotNull(message = "客队比分不能为空")
        Integer awayScore,

        String source
) {
}
