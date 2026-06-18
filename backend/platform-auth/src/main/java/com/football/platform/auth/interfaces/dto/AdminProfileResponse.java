package com.football.platform.auth.interfaces.dto;

public record AdminProfileResponse(
        Long id,
        String username,
        String nickname
) {
}

