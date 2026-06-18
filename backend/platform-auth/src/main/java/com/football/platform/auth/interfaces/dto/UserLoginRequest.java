package com.football.platform.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

public record UserLoginRequest(
        @NotBlank(message = "用户名/邮箱/手机号不能为空")
        String username,

        @NotBlank(message = "密码不能为空")
        String password
) {
}