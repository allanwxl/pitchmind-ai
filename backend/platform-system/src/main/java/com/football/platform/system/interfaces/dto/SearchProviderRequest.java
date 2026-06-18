package com.football.platform.system.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SearchProviderRequest(
        @NotBlank(message = "服务商名称不能为空")
        String name,

        @NotBlank(message = "API 地址不能为空")
        String apiUrl,

        String apiKey,

        @NotBlank(message = "搜索类型不能为空")
        String providerType,

        @NotNull(message = "每日限额不能为空")
        @Min(value = 0, message = "每日限额不能小于 0")
        Integer dailyLimit,

        @NotNull(message = "优先级不能为空")
        Integer priority,

        @NotNull(message = "状态不能为空")
        Integer status
) {
}

