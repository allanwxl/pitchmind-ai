package com.football.platform.report.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record GenerateReportRequest(
        @NotNull(message = "比赛 ID 不能为空")
        Long matchId,

        List<Long> agentIds
) {
}

