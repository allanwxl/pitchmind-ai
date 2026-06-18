package com.football.platform.auth.interfaces.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RbacRoleResponse(
        Long id,
        String roleCode,
        String roleName,
        String description,
        Integer status,
        List<Long> permissionIds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
