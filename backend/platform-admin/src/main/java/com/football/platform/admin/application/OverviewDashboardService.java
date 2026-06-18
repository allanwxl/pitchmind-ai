package com.football.platform.admin.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.admin.interfaces.dto.DashboardAiCallSummary;
import com.football.platform.admin.interfaces.dto.DashboardCrawlerRun;
import com.football.platform.admin.interfaces.dto.DashboardReport;
import com.football.platform.admin.interfaces.dto.OverviewDashboardResponse;
import com.football.platform.ai.domain.AiCallLog;
import com.football.platform.ai.infrastructure.mapper.AiCallLogMapper;
import com.football.platform.crawler.domain.CrawlerJobRun;
import com.football.platform.crawler.domain.CrawlerJobRunStatus;
import com.football.platform.crawler.infrastructure.mapper.CrawlerJobRunMapper;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.report.domain.AiAnalysisReport;
import com.football.platform.report.domain.ReportStatus;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OverviewDashboardService {

    private final FootballMatchMapper footballMatchMapper;
    private final AiAnalysisReportMapper reportMapper;
    private final CrawlerJobRunMapper crawlerJobRunMapper;
    private final AiCallLogMapper aiCallLogMapper;

    public OverviewDashboardService(
            FootballMatchMapper footballMatchMapper,
            AiAnalysisReportMapper reportMapper,
            CrawlerJobRunMapper crawlerJobRunMapper,
            AiCallLogMapper aiCallLogMapper
    ) {
        this.footballMatchMapper = footballMatchMapper;
        this.reportMapper = reportMapper;
        this.crawlerJobRunMapper = crawlerJobRunMapper;
        this.aiCallLogMapper = aiCallLogMapper;
    }

    public OverviewDashboardResponse dashboard() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        LocalDateTime last24Start = start.minusDays(1);

        long todayMatches = footballMatchMapper.selectCount(new LambdaQueryWrapper<FootballMatch>()
                .ge(FootballMatch::getMatchTime, start)
                .lt(FootballMatch::getMatchTime, end));
        long pendingReports = reportMapper.selectCount(new LambdaQueryWrapper<AiAnalysisReport>()
                .in(AiAnalysisReport::getStatus, List.of(ReportStatus.DRAFT, ReportStatus.PENDING_REVIEW)));
        long publishedToday = reportMapper.selectCount(new LambdaQueryWrapper<AiAnalysisReport>()
                .eq(AiAnalysisReport::getStatus, ReportStatus.PUBLISHED)
                .ge(AiAnalysisReport::getPublishedAt, start)
                .lt(AiAnalysisReport::getPublishedAt, end));
        long failedRuns = crawlerJobRunMapper.selectCount(new LambdaQueryWrapper<CrawlerJobRun>()
                .ge(CrawlerJobRun::getStartTime, last24Start)
                .eq(CrawlerJobRun::getStatus, CrawlerJobRunStatus.FAILED));
        long totalRuns = crawlerJobRunMapper.selectCount(new LambdaQueryWrapper<CrawlerJobRun>()
                .ge(CrawlerJobRun::getStartTime, last24Start));
        BigDecimal failureRate = totalRuns == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf((double) failedRuns / totalRuns).setScale(4, RoundingMode.HALF_UP);

        long totalCalls = aiCallLogMapper.selectCount(new LambdaQueryWrapper<AiCallLog>()
                .ge(AiCallLog::getCreatedAt, last24Start));
        long failedCalls = aiCallLogMapper.selectCount(new LambdaQueryWrapper<AiCallLog>()
                .ge(AiCallLog::getCreatedAt, last24Start)
                .eq(AiCallLog::getSuccess, 0));
        List<AiCallLog> recentCallLogs = aiCallLogMapper.selectList(new LambdaQueryWrapper<AiCallLog>()
                .orderByDesc(AiCallLog::getCreatedAt)
                .last("LIMIT 5"));
        BigDecimal recentCost = recentCallLogs.stream()
                .map(AiCallLog::getEstimatedCost)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(4, RoundingMode.HALF_UP);

        List<AiAnalysisReport> recentReports = reportMapper.selectList(new LambdaQueryWrapper<AiAnalysisReport>()
                .orderByDesc(AiAnalysisReport::getCreatedAt)
                .last("LIMIT 5"));
        List<DashboardReport> recentReportItems = new ArrayList<>();
        for (AiAnalysisReport report : recentReports) {
            FootballMatch match = footballMatchMapper.selectById(report.getMatchId());
            recentReportItems.add(new DashboardReport(
                    report.getId(),
                    report.getMatchId(),
                    match == null ? null : match.getHomeTeam(),
                    match == null ? null : match.getAwayTeam(),
                    match == null ? null : match.getLeagueName(),
                    report.getStatus(),
                    report.getPredictionDirection(),
                    report.getConfidenceScore(),
                    report.getCreatedAt()
            ));
        }

        List<CrawlerJobRun> recentRuns = crawlerJobRunMapper.selectList(new LambdaQueryWrapper<CrawlerJobRun>()
                .orderByDesc(CrawlerJobRun::getStartTime)
                .last("LIMIT 8"));
        List<DashboardCrawlerRun> recentRunItems = new ArrayList<>();
        for (CrawlerJobRun run : recentRuns) {
            recentRunItems.add(new DashboardCrawlerRun(
                    run.getId(),
                    run.getJobId(),
                    run.getJobCode(),
                    run.getStatus(),
                    run.getSuccessCount(),
                    run.getFailureCount(),
                    run.getDurationMs(),
                    run.getErrorMessage(),
                    run.getStartTime()
            ));
        }

        return new OverviewDashboardResponse(
                todayMatches,
                pendingReports,
                publishedToday,
                failedRuns,
                totalRuns,
                failureRate,
                recentReportItems,
                recentRunItems,
                new DashboardAiCallSummary(totalCalls, failedCalls, recentCost)
        );
    }
}
