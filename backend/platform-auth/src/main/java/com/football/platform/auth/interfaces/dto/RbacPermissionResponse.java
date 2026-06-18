package com.football.platform.auth.interfaces.dto;

public record RbacPermissionResponse(
        Long id,
        String permissionCode,
        String permissionName,
        String permissionType,
        Long parentId,
        String routePath,
        String apiPattern,
        Integer sortOrder,
        Integer status
) {
}
