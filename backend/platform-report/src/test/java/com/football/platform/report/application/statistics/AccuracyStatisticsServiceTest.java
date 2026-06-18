package com.football.platform.report.application.statistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.football.platform.report.interfaces.dto.AccuracyOverviewResponse;
import com.football.platform.report.interfaces.dto.AccuracyBreakdownItem;
import com.football.platform.report.interfaces.dto.BiasAnalysisResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.report.domain.PredictionResult;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import com.football.platform.report.infrastructure.mapper.PredictionResultMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;

class AccuracyStatisticsServiceTest {

    @Test
    void overviewComputesRatesAndWilson() {
        PredictionResultMapper predictionMapper = Mockito.mock(PredictionResultMapper.class);
        AiAnalysisReportMapper reportMapper = Mockito.mock(AiAnalysisReportMapper.class);
        FootballMatchMapper matchMapper = Mockito.mock(FootballMatchMapper.class);
        Mockito.when(predictionMapper.selectList(Mockito.<Wrapper<PredictionResult>>any())).thenReturn(List.of(
                result(1L, "evaluated", "home_win", "home_win", 80, "中风险"),
                result(2L, "evaluated", "draw", "home_win", 70, "中风险"),
                result(3L, "pending", null, null, 60, "高风险"),
                result(4L, "evaluated", "away_win", "away_win", 75, "低风险")
        ));
        AccuracyStatisticsService service = new AccuracyStatisticsService(predictionMapper, reportMapper, matchMapper);
        AccuracyOverviewResponse overview = service.overview(null, null);
        assertNotNull(overview);
        assertEquals(4L, overview.totalReports());
        assertEquals(3L, overview.evaluatedReports());
        assertEquals(0, new BigDecimal("0.6667").compareTo(overview.winDrawWinHitRate()));
        assertTrue(overview.wilsonLower().doubleValue() > 0);
        assertTrue(overview.wilsonUpper().doubleValue() <= 1);
        assertEquals(2L, overview.riskDistribution().medium());
    }

    @Test
    void breakdownGroupsByRisk() {
        PredictionResultMapper predictionMapper = Mockito.mock(PredictionResultMapper.class);
        AiAnalysisReportMapper reportMapper = Mockito.mock(AiAnalysisReportMapper.class);
        FootballMatchMapper matchMapper = Mockito.mock(FootballMatchMapper.class);
        Mockito.when(predictionMapper.selectList(Mockito.<Wrapper<PredictionResult>>any())).thenReturn(List.of(
                result(1L, "evaluated", "home_win", "home_win", 80, "低风险"),
                result(2L, "evaluated", "home_win", "home_win", 80, "高风险"),
                result(3L, "evaluated", "away_win", "home_win", 80, "高风险")
        ));
        AccuracyStatisticsService service = new AccuracyStatisticsService(predictionMapper, reportMapper, matchMapper);
        List<AccuracyBreakdownItem> items = service.breakdown("risk", null, null);
        assertEquals(2, items.size());
        AccuracyBreakdownItem high = items.stream().filter(item -> "高风险".equals(item.dimension())).findFirst().orElseThrow();
        assertEquals(2, high.sampleSize());
    }

    @Test
    void biasReturnsBrierOverConfidenceAndColdMiss() {
        PredictionResultMapper predictionMapper = Mockito.mock(PredictionResultMapper.class);
        AiAnalysisReportMapper reportMapper = Mockito.mock(AiAnalysisReportMapper.class);
        FootballMatchMapper matchMapper = Mockito.mock(FootballMatchMapper.class);
        Mockito.when(predictionMapper.selectList(Mockito.<Wrapper<PredictionResult>>any())).thenReturn(List.of(
                result(1L, "evaluated", "home_win", "home_win", 80, "高风险"),
                result(2L, "evaluated", "home_win", "away_win", 80, "高风险"),
                result(3L, "evaluated", "draw", "draw", 60, "中风险")
        ));
        AccuracyStatisticsService service = new AccuracyStatisticsService(predictionMapper, reportMapper, matchMapper);
        BiasAnalysisResponse bias = service.biasAnalysis(null, null);
        assertNotNull(bias);
        assertEquals(2, bias.highRiskSamples());
        assertTrue(bias.brierScore().doubleValue() >= 0);
    }

    private PredictionResult result(Long id, String status, String prediction, String actual, int confidence, String risk) {
        PredictionResult p = new PredictionResult();
        p.setId(id);
        p.setStatus(status);
        p.setMatchId(100L + id);
        p.setPredictionDirection(prediction);
        p.setMatchResult(actual);
        p.setConfidenceScore(confidence);
        p.setRiskLevel(risk);
        if ("evaluated".equals(status)) {
            p.setWinDrawWinHit(actual != null && actual.equals(prediction) ? 1 : 0);
            p.setAnyHit(actual != null && actual.equals(prediction) ? 1 : 0);
            p.setHomeWinProbability(BigDecimal.valueOf(confidence));
        }
        p.setCreatedAt(LocalDateTime.now());
        return p;
    }
}
