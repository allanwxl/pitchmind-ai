package com.football.platform.api.interfaces;

import com.football.platform.api.interfaces.dto.UserMatchDetailResponse;
import com.football.platform.api.interfaces.dto.UserMatchListItemResponse;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import com.football.platform.match.application.FootballMatchApplicationService;
import com.football.platform.match.application.MatchDataApplicationService;
import com.football.platform.report.domain.AiAnalysisReport;
import com.football.platform.report.domain.ReportStatus;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import com.football.platform.match.interfaces.dto.MatchQuery;
import com.football.platform.match.interfaces.dto.MatchResponse;
import com.football.platform.odds.application.MatchOddsApplicationService;
import com.football.platform.odds.interfaces.dto.LatestOddsResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
public class MatchApiController {

    private static final String RISK_NOTICE = "赛事结果具有不确定性，平台分析仅基于公开数据和模型推演，不构成投注建议，请理性参考。";

    private final FootballMatchApplicationService footballMatchApplicationService;
    private final MatchDataApplicationService matchDataApplicationService;
    private final MatchOddsApplicationService matchOddsApplicationService;
    private final AiAnalysisReportMapper reportMapper;

    public MatchApiController(
            FootballMatchApplicationService footballMatchApplicationService,
            MatchDataApplicationService matchDataApplicationService,
            MatchOddsApplicationService matchOddsApplicationService,
            AiAnalysisReportMapper reportMapper
    ) {
        this.footballMatchApplicationService = footballMatchApplicationService;
        this.matchDataApplicationService = matchDataApplicationService;
        this.matchOddsApplicationService = matchOddsApplicationService;
        this.reportMapper = reportMapper;
    }

    @GetMapping
    public ApiResponse<PageResult<UserMatchListItemResponse>> page(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String leagueName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) Integer minConfidence,
            @RequestParam(required = false) Boolean popular
    ) {
        PageResult<MatchResponse> matchPage = footballMatchApplicationService.page(new MatchQuery(
                page,
                pageSize,
                date,
                null,
                leagueName,
                status
        ));
        List<Long> matchIds = matchPage.items().stream().map(MatchResponse::id).toList();
        Map<Long, LatestOddsResponse> latestOdds = matchOddsApplicationService.latestWinDrawWinByMatchIds(matchIds);
        Map<Long, AiAnalysisReport> latestReports = loadLatestReports(matchIds);
        List<UserMatchListItemResponse> items = matchPage.items().stream()
                .map(match -> toListItem(match, latestOdds.get(match.id()), latestReports.get(match.id())))
                .filter(item -> filterByRisk(item, riskLevel))
                .filter(item -> filterByConfidence(item, minConfidence))
                .filter(item -> filterByPopular(item, popular))
                .toList();
        return ApiResponse.ok(PageResult.of(items, matchPage.page(), matchPage.pageSize(), items.size()));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserMatchDetailResponse> get(@PathVariable Long id) {
        MatchResponse match = footballMatchApplicationService.get(id);
        return ApiResponse.ok(toDetail(match, matchOddsApplicationService.latestWinDrawWin(id)));
    }

    private UserMatchListItemResponse toListItem(MatchResponse match, LatestOddsResponse latestOdds, AiAnalysisReport report) {
        return new UserMatchListItemResponse(
                match.id(),
                match.leagueName(),
                match.season(),
                match.matchTime(),
                match.homeTeam(),
                match.awayTeam(),
                match.status(),
                match.homeScore(),
                match.awayScore(),
                report == null ? null : report.getConfidenceScore(),
                report == null ? null : report.getRiskLevel(),
                report == null ? null : report.getPredictionDirection(),
                latestOdds
        );
    }

    private UserMatchDetailResponse toDetail(MatchResponse match, LatestOddsResponse latestOdds) {
        return new UserMatchDetailResponse(
                match.id(),
                match.leagueName(),
                match.season(),
                match.matchTime(),
                match.homeTeam(),
                match.awayTeam(),
                match.status(),
                match.homeScore(),
                match.awayScore(),
                latestOdds,
                matchDataApplicationService.bundle(match.id()),
                RISK_NOTICE
        );
    }

    private Map<Long, AiAnalysisReport> loadLatestReports(List<Long> matchIds) {
        if (matchIds.isEmpty()) {
            return Map.of();
        }
        List<AiAnalysisReport> reports = reportMapper.selectList(new LambdaQueryWrapper<AiAnalysisReport>()
                .in(AiAnalysisReport::getMatchId, matchIds)
                .in(AiAnalysisReport::getStatus, List.of(ReportStatus.PUBLISHED, ReportStatus.PENDING_REVIEW, ReportStatus.DRAFT))
                .orderByDesc(AiAnalysisReport::getCreatedAt));
        java.util.LinkedHashMap<Long, AiAnalysisReport> result = new java.util.LinkedHashMap<>();
        for (AiAnalysisReport report : reports) {
            result.putIfAbsent(report.getMatchId(), report);
        }
        return result;
    }

    private boolean filterByRisk(UserMatchListItemResponse item, String riskLevel) {
        if (riskLevel == null || riskLevel.isBlank() || "all".equalsIgnoreCase(riskLevel)) {
            return true;
        }
        if (item.riskLevel() == null) {
            return false;
        }
        return item.riskLevel().contains(riskLevel);
    }

    private boolean filterByConfidence(UserMatchListItemResponse item, Integer minConfidence) {
        if (minConfidence == null) {
            return true;
        }
        return item.confidenceScore() != null && item.confidenceScore() >= minConfidence;
    }

    private boolean filterByPopular(UserMatchListItemResponse item, Boolean popular) {
        if (popular == null || !popular) {
            return true;
        }
        return item.confidenceScore() != null && item.confidenceScore() >= 75;
    }
}
