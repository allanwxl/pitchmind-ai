package com.football.platform.system.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DataSourceRequest(
        @NotBlank(message = "数据源名称不能为空")
        String name,

        @NotBlank(message = "数据源类型不能为空")
        String sourceType,

        String apiUrl,

        String apiKey,

        @NotBlank(message = "认证方式不能为空")
        String authType,

        @NotBlank(message = "请求方法不能为空")
        String requestMethod,

        String headersJson,

        String paramsJson,

        @NotNull(message = "限流值不能为空")
        @Min(value = 0, message = "限流值不能小于 0")
        Integer rateLimitPerMinute,

        @NotNull(message = "优先级不能为空")
        Integer priority,

        @NotNull(message = "状态不能为空")
        Integer status,

        @Size(max = 255, message = "备注不能超过 255 个字符")
        String remark
) {
}
