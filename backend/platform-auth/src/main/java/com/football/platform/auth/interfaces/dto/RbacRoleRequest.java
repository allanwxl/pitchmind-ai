package com.football.platform.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RbacRoleRequest(
        @NotBlank(message = "角色编码不能为空")
        String roleCode,

        @NotBlank(message = "角色名称不能为空")
        String roleName,

        String description,

        @NotNull(message = "状态不能为空")
        Integer status,

        List<Long> permissionIds
) {
}
