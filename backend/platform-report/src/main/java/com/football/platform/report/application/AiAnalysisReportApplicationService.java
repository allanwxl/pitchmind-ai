package com.football.platform.report.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.football.platform.ai.application.AiWorkflowExecutor;
import com.football.platform.ai.application.AiWorkflowResult;
import com.football.platform.ai.application.error.ReportParseException;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.PageResult;
import com.football.platform.report.application.context.MatchContext;
import com.football.platform.report.application.context.MatchContextBuilder;
import com.football.platform.report.application.hit.PredictionResultService;
import com.football.platform.report.application.structured.StructuredReport;
import com.football.platform.report.application.structured.StructuredReportParser;
import com.football.platform.report.domain.AiAnalysisReport;
import com.football.platform.report.domain.ReportStatus;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import com.football.platform.report.interfaces.dto.GenerateReportRequest;
import com.football.platform.report.interfaces.dto.RejectReportRequest;
import com.football.platform.report.interfaces.dto.ReportResponse;
import com.football.platform.report.interfaces.dto.ReviewRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiAnalysisReportApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiAnalysisReportApplicationService.class);
    private static final int MAX_PARSE_RETRY = 2;

    private final AiAnalysisReportMapper reportMapper;
    private final AiWorkflowExecutor aiWorkflowExecutor;
    private final ComplianceGuard complianceGuard;
    private final ReportMetricExtractor metricExtractor;
    private final StructuredReportParser structuredReportParser;
    private final MatchContextBuilder matchContextBuilder;
    private final PredictionResultService predictionResultService;

    public AiAnalysisReportApplicationService(
            AiAnalysisReportMapper reportMapper,
            AiWorkflowExecutor aiWorkflowExecutor,
            ComplianceGuard complianceGuard,
            ReportMetricExtractor metricExtractor,
            StructuredReportParser structuredReportParser,
            MatchContextBuilder matchContextBuilder,
            PredictionResultService predictionResultService
    ) {
        this.reportMapper = reportMapper;
        this.aiWorkflowExecutor = aiWorkflowExecutor;
        this.complianceGuard = complianceGuard;
        this.metricExtractor = metricExtractor;
        this.structuredReportParser = structuredReportParser;
        this.matchContextBuilder = matchContextBuilder;
        this.predictionResultService = predictionResultService;
    }

    @Transactional
    public ReportResponse generate(GenerateReportRequest request) {
        MatchContext context = matchContextBuilder.build(request.matchId());
        AiWorkflowResult workflowResult = aiWorkflowExecutor.execute(
                request.matchId(),
                request.agentIds(),
                context.text()
        );
        String reportContent = complianceGuard.sanitize(workflowResult.mergedContent());

        AiAnalysisReport report = new AiAnalysisReport();
        report.setMatchId(request.matchId());
        report.setReportContent(reportContent);
        report.setStatus(ReportStatus.DRAFT);
        report.setGeneratedAt(LocalDateTime.now());

        StructuredReport structured = parseStructured(reportContent);
        if (structured != null) {
            report.setStructuredJson(structured.structuredJson());
            report.setHomeWinProbability(structured.homeWinProbability());
            report.setDrawProbability(structured.drawProbability());
            report.setAwayWinProbability(structured.awayWinProbability());
            report.setPredictedScore(structured.predictedScore());
            report.setPredictionDirection(structured.predictionDirection());
            report.setRecommendation(structured.recommendation());
            report.setKeyFactors(joinFactors(structured.keyFactors()));
            report.setConfidenceScore(structured.confidenceScore());
            report.setRiskLevel(structured.riskLevel());
        } else {
            ExtractedReportMetrics metrics = metricExtractor.extract(reportContent);
            report.setHomeWinProbability(metrics.homeWinProbability());
            report.setDrawProbability(metrics.drawProbability());
            report.setAwayWinProbability(metrics.awayWinProbability());
            report.setPredictedScore(metrics.predictedScore());
            report.setConfidenceScore(metrics.confidenceScore());
            report.setRiskLevel(metrics.riskLevel() == null ? metricExtractor.extractRiskLevel(reportContent) : metrics.riskLevel());
        }

        ComplianceGuard.ComplianceResult review = complianceGuard.review(reportContent);
        report.setReportContent(review.content());
        report.setComplianceStatus(review.aiReviewRequired() ? "needs_review" : "passed");
        report.setComplianceDetailJson(review.detailJson());

        if (context.movement() != null && context.movement().isAbnormal() && report.getRiskLevel() == null) {
            report.setRiskLevel("高风险");
        }

        reportMapper.insert(report);
        predictionResultService.recordForReport(report.getId());
        return toResponse(report);
    }

    public PageResult<ReportResponse> page(long page, long pageSize, Long matchId, String status) {
        Page<AiAnalysisReport> result = reportMapper.selectPage(
                Page.of(Math.max(page, 1), Math.min(Math.max(pageSize, 1), 100)),
                buildReportQuery(matchId, status)
        );
        return PageResult.of(
                result.getRecords().stream().map(this::toResponse).toList(),
                result.getCurrent(),
                result.getSize(),
                result.getTotal()
        );
    }

    public ReportResponse get(Long id) {
        return toResponse(getRequired(id));
    }

    public ReportResponse getLatestPublishedByMatchId(Long matchId) {
        AiAnalysisReport report = reportMapper.selectOne(new LambdaQueryWrapper<AiAnalysisReport>()
                .eq(AiAnalysisReport::getMatchId, matchId)
                .eq(AiAnalysisReport::getStatus, ReportStatus.PUBLISHED)
                .orderByDesc(AiAnalysisReport::getPublishedAt)
                .orderByDesc(AiAnalysisReport::getCreatedAt)
                .last("LIMIT 1"));
        if (report == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "暂无已发布分析报告");
        }
        return toResponse(report);
    }

    public List<ReportResponse> latestPublished(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return reportMapper.selectList(new LambdaQueryWrapper<AiAnalysisReport>()
                        .eq(AiAnalysisReport::getStatus, ReportStatus.PUBLISHED)
                        .orderByDesc(AiAnalysisReport::getPublishedAt)
                        .orderByDesc(AiAnalysisReport::getCreatedAt)
                        .last("LIMIT " + safeLimit))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReportResponse submitForReview(Long id, ReviewRequest request) {
        AiAnalysisReport report = getRequired(id);
        if (!ReportStatus.DRAFT.equals(report.getStatus())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "仅草稿状态可送审");
        }
        report.setStatus(ReportStatus.PENDING_REVIEW);
        report.setReviewRequestedAt(LocalDateTime.now());
        report.setHumanConfirmed(request.humanConfirmed() == null ? 0 : request.humanConfirmed());
        reportMapper.updateById(report);
        return toResponse(report);
    }

    @Transactional
    public void publish(Long id) {
        AiAnalysisReport report = getRequired(id);
        ComplianceGuard.ComplianceResult review = complianceGuard.review(report.getReportContent());
        report.setReportContent(review.content());
        report.setComplianceDetailJson(review.detailJson());
        report.setComplianceStatus(review.aiReviewRequired() ? "needs_review" : "passed");
        report.setStatus(ReportStatus.PUBLISHED);
        report.setPublishedAt(LocalDateTime.now());
        report.setReviewedAt(LocalDateTime.now());
        report.setHumanConfirmed(1);
        reportMapper.updateById(report);
    }

    @Transactional
    public void reject(Long id, RejectReportRequest request) {
        AiAnalysisReport report = getRequired(id);
        report.setStatus(ReportStatus.REJECTED);
        report.setRejectReason(request.rejectReason());
        report.setReviewedAt(LocalDateTime.now());
        report.setHumanConfirmed(request.humanConfirmed() == null ? 1 : request.humanConfirmed());
        reportMapper.updateById(report);
    }

    private StructuredReport parseStructured(String content) {
        ReportParseException last = null;
        for (int attempt = 0; attempt <= MAX_PARSE_RETRY; attempt++) {
            try {
                return structuredReportParser.parse(content);
            } catch (ReportParseException exception) {
                last = exception;
                if (!exception.isRetriable()) {
                    LOGGER.warn("结构化解析不可重试: {}", exception.getMessage());
                    return null;
                }
                try {
                    Thread.sleep(200L * (attempt + 1));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        if (last != null) {
            LOGGER.warn("结构化解析最终失败: {}", last.getMessage());
        }
        return null;
    }

    private String joinFactors(List<String> factors) {
        if (factors == null || factors.isEmpty()) {
            return null;
        }
        return String.join("\n", factors);
    }

    private LambdaQueryWrapper<AiAnalysisReport> buildReportQuery(Long matchId, String status) {
        LambdaQueryWrapper<AiAnalysisReport> wrapper = new LambdaQueryWrapper<>();
        if (matchId != null) {
            wrapper.eq(AiAnalysisReport::getMatchId, matchId);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(AiAnalysisReport::getStatus, status);
        }
        return wrapper.orderByDesc(AiAnalysisReport::getCreatedAt);
    }

    private AiAnalysisReport getRequired(Long id) {
        AiAnalysisReport report = reportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "分析报告不存在");
        }
        return report;
    }

    private ReportResponse toResponse(AiAnalysisReport report) {
        return new ReportResponse(
                report.getId(),
                report.getMatchId(),
                report.getReportContent(),
                report.getStructuredJson(),
                report.getHomeWinProbability(),
                report.getDrawProbability(),
                report.getAwayWinProbability(),
                report.getPredictedScore(),
                report.getPredictionDirection(),
                report.getRecommendation(),
                splitFactors(report.getKeyFactors()),
                report.getConfidenceScore(),
                report.getRiskLevel(),
                report.getComplianceStatus(),
                report.getRejectReason(),
                report.getComplianceDetailJson(),
                report.getHumanConfirmed(),
                report.getStatus(),
                report.getGeneratedAt(),
                report.getPublishedAt(),
                report.getReviewRequestedAt(),
                report.getReviewedAt(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }

    private List<String> splitFactors(String factors) {
        if (factors == null || factors.isBlank()) {
            return List.of();
        }
        return List.of(factors.split("\\R"));
    }
}
