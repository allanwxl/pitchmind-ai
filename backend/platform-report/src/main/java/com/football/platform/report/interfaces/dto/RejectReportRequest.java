package com.football.platform.report.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RejectReportRequest(
        @NotNull(message = "状态不能为空")
        Integer humanConfirmed,

        @NotBlank(message = "驳回原因不能为空")
        String rejectReason
) {
}
