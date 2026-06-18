package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

public record TeamRequest(
        Long leagueId,
        @NotBlank(message = "球队名称不能为空")
        String name,
        String shortName,
        String country,
        String city,
        String logoUrl,
        Integer ranking,
        Integer points,
        String formText,
        Integer status
) {
}
