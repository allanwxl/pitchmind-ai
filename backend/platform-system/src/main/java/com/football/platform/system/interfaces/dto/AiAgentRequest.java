package com.football.platform.system.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AiAgentRequest(
        @NotBlank(message = "智能体名称不能为空")
        String name,

        @NotNull(message = "AI 服务商不能为空")
        Long providerId,

        @NotBlank(message = "系统提示词不能为空")
        String systemPrompt,

        @NotBlank(message = "用户提示词模板不能为空")
        String userPromptTemplate,

        @NotBlank(message = "输出格式不能为空")
        String outputFormat,

        @NotNull(message = "执行顺序不能为空")
        Integer sortOrder,

        @NotNull(message = "状态不能为空")
        Integer status
) {
}

