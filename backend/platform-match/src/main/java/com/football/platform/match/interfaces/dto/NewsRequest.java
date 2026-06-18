package com.football.platform.match.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record NewsRequest(
        @NotNull(message = "比赛不能为空")
        Long matchId,
        Long teamId,
        @NotBlank(message = "新闻标题不能为空")
        String title,
        String url,
        String source,
        String summary,
        String sentiment,
        String impactLevel,
        String keywords,
        LocalDateTime publishedAt
) {
}
