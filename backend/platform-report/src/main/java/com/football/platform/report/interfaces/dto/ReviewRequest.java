package com.football.platform.report.interfaces.dto;

import jakarta.validation.constraints.NotNull;

public record ReviewRequest(
        @NotNull(message = "状态不能为空")
        Integer humanConfirmed
) {
}
