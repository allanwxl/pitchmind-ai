package com.football.platform.report.interfaces.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReportResponse(
        Long id,
        Long matchId,
        String reportContent,
        String structuredJson,
        BigDecimal homeWinProbability,
        BigDecimal drawProbability,
        BigDecimal awayWinProbability,
        String predictedScore,
        String predictionDirection,
        String recommendation,
        List<String> keyFactors,
        Integer confidenceScore,
        String riskLevel,
        String complianceStatus,
        String rejectReason,
        String complianceDetailJson,
        Integer humanConfirmed,
        String status,
        LocalDateTime generatedAt,
        LocalDateTime publishedAt,
        LocalDateTime reviewRequestedAt,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
