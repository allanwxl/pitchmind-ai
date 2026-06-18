package com.football.platform.report.interfaces.dto;

import java.time.LocalDateTime;

public record AccuracyRecord(
        Long id,
        Long reportId,
        Long matchId,
        String leagueName,
        String homeTeam,
        String awayTeam,
        String predictionDirection,
        String predictedScore,
        Integer confidenceScore,
        String riskLevel,
        String actualResult,
        String actualScore,
        Integer winDrawWinHit,
        Integer scoreHit,
        Integer anyHit,
        String status,
        LocalDateTime evaluatedAt,
        String recommendation
) {
}
