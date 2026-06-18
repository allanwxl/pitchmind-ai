package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

public record LeagueRequest(
        String country,
        @NotBlank(message = "赛事名称不能为空")
        String name,
        String levelName,
        String season,
        String logoUrl,
        Integer status
) {
}
