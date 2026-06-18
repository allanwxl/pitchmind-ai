package com.football.platform.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RbacUserRequest(
        @NotBlank(message = "用户名不能为空")
        String username,

        String password,

        String nickname,

        @NotNull(message = "状态不能为空")
        Integer status,

        List<Long> roleIds
) {
}
