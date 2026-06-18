package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlayerRequest(
        @NotNull(message = "球队不能为空")
        Long teamId,
        @NotBlank(message = "球员名称不能为空")
        String name,
        String position,
        Integer shirtNumber,
        String nationality,
        String status
) {
}
