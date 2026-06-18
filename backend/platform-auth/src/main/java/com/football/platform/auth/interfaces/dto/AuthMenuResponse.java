package com.football.platform.auth.interfaces.dto;

import java.util.List;

public record AuthMenuResponse(
        List<String> permissionCodes,
        List<RbacPermissionResponse> menus
) {
}
