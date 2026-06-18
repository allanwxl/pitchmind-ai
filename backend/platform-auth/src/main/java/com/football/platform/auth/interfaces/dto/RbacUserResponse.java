package com.football.platform.auth.interfaces.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RbacUserResponse(
        Long id,
        String username,
        String nickname,
        Integer status,
        LocalDateTime lastLoginAt,
        List<Long> roleIds,
        List<String> roleNames,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
