package com.football.platform.auth.interfaces.dto;

public record LoginResponse<T>(
        String token,
        String tokenType,
        long expiresInSeconds,
        T profile
) {
}