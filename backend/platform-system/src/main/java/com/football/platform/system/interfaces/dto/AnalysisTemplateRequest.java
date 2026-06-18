package com.football.platform.system.interfaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnalysisTemplateRequest(
        @NotBlank(message = "模板名称不能为空")
        String name,

        @NotBlank(message = "模板类型不能为空")
        String templateType,

        @NotBlank(message = "使用场景不能为空")
        String scene,

        @NotBlank(message = "模板标题不能为空")
        String title,

        @NotBlank(message = "模板内容不能为空")
        String content,

        String variablesJson,

        @NotBlank(message = "输出格式不能为空")
        String outputFormat,

        @NotNull(message = "版本号不能为空")
        @Min(value = 1, message = "版本号不能小于 1")
        Integer version,

        @NotNull(message = "默认状态不能为空")
        Integer defaultFlag,

        @NotNull(message = "状态不能为空")
        Integer status,

        @Size(max = 255, message = "备注不能超过 255 个字符")
        String remark
) {
}
