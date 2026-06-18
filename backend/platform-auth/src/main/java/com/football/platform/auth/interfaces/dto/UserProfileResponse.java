package com.football.platform.auth.interfaces.dto;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String phone,
        String nickname,
        String avatarUrl,
        String membershipLevel,
        LocalDateTime lastLoginAt
) {
}