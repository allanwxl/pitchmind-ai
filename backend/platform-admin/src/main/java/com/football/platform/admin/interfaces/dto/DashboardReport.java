package com.football.platform.admin.interfaces.dto;

import java.time.LocalDateTime;

public record DashboardReport(
        Long id,
        Long matchId,
        String homeTeam,
        String awayTeam,
        String leagueName,
        String status,
        String predictionDirection,
        Integer confidenceScore,
        LocalDateTime createdAt
) {
}
