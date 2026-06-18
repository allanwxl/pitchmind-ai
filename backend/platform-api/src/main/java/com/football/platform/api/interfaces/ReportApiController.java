package com.football.platform.api.interfaces;

import com.football.platform.auth.application.MembershipLevel;
import com.football.platform.auth.application.UserPrincipal;
import com.football.platform.auth.application.UserService;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.report.application.AiAnalysisReportApplicationService;
import com.football.platform.report.domain.ReportStatus;
import com.football.platform.report.interfaces.dto.ReportResponse;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReportApiController {

    private final AiAnalysisReportApplicationService reportApplicationService;
    private final UserService userService;

    public ReportApiController(
            AiAnalysisReportApplicationService reportApplicationService,
            UserService userService
    ) {
        this.reportApplicationService = reportApplicationService;
        this.userService = userService;
    }

    @GetMapping("/matches/{matchId}/report")
    public ApiResponse<ReportResponse> getMatchReport(@PathVariable Long matchId) {
        ReportResponse full = reportApplicationService.getLatestPublishedByMatchId(matchId);
        String level = currentLevel();
        if (MembershipLevel.FREE.equals(level)) {
            return ApiResponse.ok(toFreePreview(full));
        }
        return ApiResponse.ok(full);
    }

    @GetMapping("/reports/latest")
    public ApiResponse<List<ReportResponse>> latest(@RequestParam(defaultValue = "10") int limit) {
        List<ReportResponse> list = reportApplicationService.latestPublished(limit);
        String level = currentLevel();
        if (MembershipLevel.FREE.equals(level)) {
            list = list.stream().map(this::toFreePreview).toList();
        }
        return ApiResponse.ok(list);
    }

    private String currentLevel() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return userService.currentLevel(principal.getId());
        }
        return MembershipLevel.FREE;
    }

    private ReportResponse toFreePreview(ReportResponse full) {
        // 普通用户只看到概率、风险等级、推荐方向，正文仅保留摘要
        String summary = full.reportContent() == null ? "" : full.reportContent();
        if (summary.length() > 220) {
            summary = summary.substring(0, 220) + "…";
        }
        return new ReportResponse(
                full.id(),
                full.matchId(),
                summary,
                null,
                full.homeWinProbability(),
                full.drawProbability(),
                full.awayWinProbability(),
                full.predictedScore(),
                full.predictionDirection(),
                full.recommendation(),
                null,
                full.confidenceScore(),
                full.riskLevel(),
                full.complianceStatus(),
                null,
                null,
                0,
                ReportStatus.PUBLISHED,
                full.generatedAt(),
                full.publishedAt(),
                null,
                null,
                full.createdAt(),
                full.updatedAt()
        );
    }
}

