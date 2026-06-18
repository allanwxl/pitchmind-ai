package com.football.platform.crawler.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CrawlerJobRequest(
        @NotBlank(message = "任务编码不能为空")
        String jobCode,

        @NotBlank(message = "任务名称不能为空")
        String jobName,

        @NotBlank(message = "任务类型不能为空")
        String jobType,

        Long dataSourceId,

        Long searchProviderId,

        String cronExpression,

        @NotNull(message = "启用状态不能为空")
        Integer enabled,

        Integer priority,

        Integer timeoutSeconds,

        Integer maxRetry,

        String paramsJson,

        String remark
) {
}
