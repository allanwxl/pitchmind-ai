package com.football.platform.report.application.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.report.application.AiAnalysisReportApplicationService;
import com.football.platform.report.domain.AiAnalysisReport;
import com.football.platform.report.domain.ReportStatus;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import com.football.platform.report.interfaces.dto.GenerateReportRequest;
import com.football.platform.report.interfaces.dto.ReportResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReportScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportScheduler.class);

    private final FootballMatchMapper footballMatchMapper;
    private final AiAnalysisReportMapper reportMapper;
    private final AiAnalysisReportApplicationService reportApplicationService;
    private final int defaultAutoGenerateHours;

    public ReportScheduler(
            FootballMatchMapper footballMatchMapper,
            AiAnalysisReportMapper reportMapper,
            AiAnalysisReportApplicationService reportApplicationService,
            @Value("${platform.report.auto-generate-hours:6}") int defaultAutoGenerateHours
    ) {
        this.footballMatchMapper = footballMatchMapper;
        this.reportMapper = reportMapper;
        this.reportApplicationService = reportApplicationService;
        this.defaultAutoGenerateHours = Math.max(1, Math.min(defaultAutoGenerateHours, 72));
    }

    @Scheduled(fixedDelayString = "PT5M", initialDelay = 60_000L)
    public void dispatch() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusHours(defaultAutoGenerateHours);
        List<FootballMatch> matches = footballMatchMapper.selectList(new LambdaQueryWrapper<FootballMatch>()
                .eq(FootballMatch::getStatus, "scheduled")
                .ge(FootballMatch::getMatchTime, now.minusMinutes(30))
                .lt(FootballMatch::getMatchTime, end)
                .orderByAsc(FootballMatch::getMatchTime)
                .last("LIMIT 100"));
        if (matches.isEmpty()) {
            return;
        }
        Set<Long> generatedMatchIds = loadAlreadyGeneratedMatchIds(matches);
        for (FootballMatch match : matches) {
            if (generatedMatchIds.contains(match.getId())) {
                continue;
            }
            try {
                reportApplicationService.generate(new GenerateReportRequest(match.getId(), null));
                LOGGER.info("已为比赛 #{} 自动生成草稿", match.getId());
            } catch (Exception exception) {
                LOGGER.warn("比赛 #{} 自动生成报告失败: {}", match.getId(), exception.getMessage());
            }
        }
    }

    private Set<Long> loadAlreadyGeneratedMatchIds(List<FootballMatch> matches) {
        Set<Long> matchIds = new HashSet<>();
        for (FootballMatch match : matches) {
            matchIds.add(match.getId());
        }
        if (matchIds.isEmpty()) {
            return Set.of();
        }
        List<AiAnalysisReport> existing = reportMapper.selectList(new LambdaQueryWrapper<AiAnalysisReport>()
                .in(AiAnalysisReport::getMatchId, matchIds)
                .in(AiAnalysisReport::getStatus, List.of(ReportStatus.DRAFT, ReportStatus.PENDING_REVIEW, ReportStatus.PUBLISHED)));
        Set<Long> result = new HashSet<>();
        for (AiAnalysisReport report : existing) {
            if (Duration.between(report.getCreatedAt(), LocalDateTime.now()).toHours() < 24) {
                result.add(report.getMatchId());
            }
        }
        return result;
    }
}
