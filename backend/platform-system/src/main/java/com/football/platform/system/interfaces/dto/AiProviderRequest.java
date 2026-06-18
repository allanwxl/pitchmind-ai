package com.football.platform.system.interfaces.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AiProviderRequest(
        @NotBlank(message = "服务商名称不能为空")
        String name,

        @NotBlank(message = "API 地址不能为空")
        String apiBaseUrl,

        String apiKey,

        @NotBlank(message = "模型名称不能为空")
        String modelName,

        @NotNull(message = "温度参数不能为空")
        @DecimalMin(value = "0.00", message = "温度参数不能小于 0")
        @DecimalMax(value = "2.00", message = "温度参数不能大于 2")
        BigDecimal temperature,

        @NotNull(message = "最大 Token 不能为空")
        @Min(value = 1, message = "最大 Token 必须大于 0")
        Integer maxTokens,

        @NotNull(message = "超时时间不能为空")
        @Min(value = 1, message = "超时时间必须大于 0")
        Integer timeoutSeconds,

        @NotNull(message = "优先级不能为空")
        Integer priority,

        BigDecimal unitPrice,

        @NotNull(message = "状态不能为空")
        Integer status
) {
}

