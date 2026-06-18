package com.football.platform.report.application.hit;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.report.domain.AiAnalysisReport;
import com.football.platform.report.domain.PredictionResult;
import com.football.platform.report.domain.PredictionStatus;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import com.football.platform.report.infrastructure.mapper.PredictionResultMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PredictionResultService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PredictionResultService.class);

    private final PredictionResultMapper predictionResultMapper;
    private final AiAnalysisReportMapper reportMapper;

    public PredictionResultService(
            PredictionResultMapper predictionResultMapper,
            AiAnalysisReportMapper reportMapper
    ) {
        this.predictionResultMapper = predictionResultMapper;
        this.reportMapper = reportMapper;
    }

    @Transactional
    public void recordForReport(Long reportId) {
        AiAnalysisReport report = reportMapper.selectById(reportId);
        if (report == null) {
            LOGGER.warn("报告 #{} 不存在，跳过预测结果落库", reportId);
            return;
        }
        PredictionResult existing = predictionResultMapper.selectOne(new LambdaQueryWrapper<PredictionResult>()
                .eq(PredictionResult::getReportId, reportId)
                .last("LIMIT 1"));
        PredictionResult record = existing == null ? new PredictionResult() : existing;
        record.setReportId(reportId);
        record.setMatchId(report.getMatchId());
        record.setAgentId(null);
        record.setPredictionDirection(report.getPredictionDirection());
        record.setHomeWinProbability(report.getHomeWinProbability());
        record.setDrawProbability(report.getDrawProbability());
        record.setAwayWinProbability(report.getAwayWinProbability());
        record.setPredictedScore(report.getPredictedScore());
        record.setConfidenceScore(report.getConfidenceScore());
        record.setRiskLevel(report.getRiskLevel());
        record.setStatus(PredictionStatus.PENDING);
        if (existing == null) {
            predictionResultMapper.insert(record);
        } else {
            predictionResultMapper.updateById(record);
        }
    }

    public List<PredictionResult> findByMatchId(Long matchId) {
        return predictionResultMapper.selectList(new LambdaQueryWrapper<PredictionResult>()
                .eq(PredictionResult::getMatchId, matchId));
    }

    public List<PredictionResult> findByStatus(String status) {
        return predictionResultMapper.selectList(new LambdaQueryWrapper<PredictionResult>()
                .eq(PredictionResult::getStatus, status));
    }
}
