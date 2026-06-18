package com.football.platform.report.application.statistics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.report.domain.AiAnalysisReport;
import com.football.platform.report.domain.PredictionResult;
import com.football.platform.report.infrastructure.mapper.AiAnalysisReportMapper;
import com.football.platform.report.infrastructure.mapper.PredictionResultMapper;
import com.football.platform.report.interfaces.dto.AccuracyBreakdownItem;
import com.football.platform.report.interfaces.dto.AccuracyOverviewResponse;
import com.football.platform.report.interfaces.dto.AccuracyRecord;
import com.football.platform.report.interfaces.dto.AccuracyRiskDistribution;
import com.football.platform.report.interfaces.dto.BiasAnalysisResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AccuracyStatisticsService {

    private static final double WILSON_Z = 1.96;

    private final PredictionResultMapper predictionResultMapper;
    private final AiAnalysisReportMapper reportMapper;
    private final FootballMatchMapper matchMapper;

    public AccuracyStatisticsService(
            PredictionResultMapper predictionResultMapper,
            AiAnalysisReportMapper reportMapper,
            FootballMatchMapper matchMapper
    ) {
        this.predictionResultMapper = predictionResultMapper;
        this.reportMapper = reportMapper;
        this.matchMapper = matchMapper;
    }

    public AccuracyOverviewResponse overview(LocalDateTime startTime, LocalDateTime endTime) {
        List<PredictionResult> rows = loadPredictions(startTime, endTime);
        long total = rows.size();
        long evaluated = rows.stream().filter(p -> "evaluated".equals(p.getStatus())).count();
        AccuracyMetrics wdw = computeHit(rows, p -> p.getWinDrawWinHit());
        AccuracyMetrics score = computeHit(rows, p -> p.getScoreHit());
        AccuracyMetrics any = computeHit(rows, p -> p.getAnyHit());
        double averageConfidence = rows.stream()
                .filter(p -> p.getConfidenceScore() != null)
                .mapToInt(PredictionResult::getConfidenceScore)
                .average()
                .orElse(0);
        Map<String, Long> riskDist = new LinkedHashMap<>();
        for (PredictionResult p : rows) {
            String key = p.getRiskLevel() == null ? "unknown" : p.getRiskLevel();
            riskDist.merge(key, 1L, Long::sum);
        }
        AccuracyRiskDistribution distribution = new AccuracyRiskDistribution(
                riskDist.getOrDefault("低风险", 0L),
                riskDist.getOrDefault("中风险", 0L),
                riskDist.getOrDefault("高风险", 0L),
                riskDist
        );
        return new AccuracyOverviewResponse(
                total,
                evaluated,
                wdw.hitRate(),
                score.hitRate(),
                any.hitRate(),
                BigDecimal.valueOf(averageConfidence).setScale(2, RoundingMode.HALF_UP),
                wdw.wilsonLower(),
                wdw.wilsonUpper(),
                distribution
        );
    }

    public List<AccuracyBreakdownItem> breakdown(String groupBy, LocalDateTime startTime, LocalDateTime endTime) {
        List<PredictionResult> rows = loadPredictions(startTime, endTime);
        if (rows.isEmpty()) {
            return List.of();
        }
        Map<String, List<PredictionResult>> grouped = new LinkedHashMap<>();
        for (PredictionResult p : rows) {
            String key = resolveKey(p, groupBy);
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(p);
        }
        List<AccuracyBreakdownItem> items = new ArrayList<>();
        for (Map.Entry<String, List<PredictionResult>> entry : grouped.entrySet()) {
            List<PredictionResult> group = entry.getValue();
            AccuracyMetrics wdw = computeHit(group, p -> p.getWinDrawWinHit());
            AccuracyMetrics score = computeHit(group, p -> p.getScoreHit());
            AccuracyMetrics any = computeHit(group, p -> p.getAnyHit());
            items.add(new AccuracyBreakdownItem(
                    entry.getKey(),
                    group.size(),
                    wdw.hitRate(),
                    score.hitRate(),
                    any.hitRate(),
                    wdw.wilsonLower(),
                    wdw.wilsonUpper()
            ));
        }
        items.sort(Comparator.comparingLong(AccuracyBreakdownItem::sampleSize).reversed());
        return items;
    }

    public List<AccuracyRecord> listRecords(LocalDateTime startTime, LocalDateTime endTime, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 200);
        List<PredictionResult> rows = loadPredictions(startTime, endTime);
        Map<Long, AiAnalysisReport> reportMap = loadReports(rows);
        Map<Long, FootballMatch> matchMap = loadMatches(rows);
        List<AccuracyRecord> records = new ArrayList<>();
        for (PredictionResult p : rows) {
            AiAnalysisReport report = reportMap.get(p.getReportId());
            FootballMatch match = matchMap.get(p.getMatchId());
            records.add(new AccuracyRecord(
                    p.getId(),
                    p.getReportId(),
                    p.getMatchId(),
                    match == null ? null : match.getLeagueName(),
                    match == null ? null : match.getHomeTeam(),
                    match == null ? null : match.getAwayTeam(),
                    p.getPredictionDirection(),
                    p.getPredictedScore(),
                    p.getConfidenceScore(),
                    p.getRiskLevel(),
                    p.getMatchResult(),
                    p.getActualScore(),
                    p.getWinDrawWinHit(),
                    p.getScoreHit(),
                    p.getAnyHit(),
                    p.getStatus(),
                    p.getEvaluatedAt(),
                    report == null ? null : report.getRecommendation()
            ));
        }
        records.sort(Comparator.comparing(AccuracyRecord::evaluatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        if (records.size() > safeLimit) {
            return records.subList(0, safeLimit);
        }
        return records;
    }

    public BiasAnalysisResponse biasAnalysis(LocalDateTime startTime, LocalDateTime endTime) {
        List<PredictionResult> rows = loadPredictions(startTime, endTime);
        if (rows.isEmpty()) {
            return new BiasAnalysisResponse(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, 0);
        }
        double brier = 0.0;
        int brierCount = 0;
        int highConfidenceCount = 0;
        int highConfidenceHit = 0;
        int highRiskCount = 0;
        int highRiskUpset = 0;
        for (PredictionResult p : rows) {
            if (!"evaluated".equals(p.getStatus())) {
                continue;
            }
            String actual = p.getMatchResult();
            if (p.getHomeWinProbability() != null && "home_win".equals(actual)) {
                double err = p.getHomeWinProbability().doubleValue() / 100.0 - 1.0;
                brier += err * err;
                brierCount++;
            } else if (p.getHomeWinProbability() != null) {
                double err = p.getHomeWinProbability().doubleValue() / 100.0;
                brier += err * err;
                brierCount++;
            }
            if (p.getConfidenceScore() != null && p.getConfidenceScore() >= 75) {
                highConfidenceCount++;
                if (Integer.valueOf(1).equals(p.getWinDrawWinHit())) {
                    highConfidenceHit++;
                }
            }
            if (p.getRiskLevel() != null && p.getRiskLevel().contains("高")) {
                highRiskCount++;
                if (Integer.valueOf(0).equals(p.getWinDrawWinHit())) {
                    highRiskUpset++;
                }
            }
        }
        BigDecimal brierScore = brierCount == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(brier / brierCount).setScale(4, RoundingMode.HALF_UP);
        BigDecimal highConfidenceRate = highConfidenceCount == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf((double) highConfidenceHit / highConfidenceCount).setScale(4, RoundingMode.HALF_UP);
        BigDecimal overall = computeHit(rows, p -> p.getWinDrawWinHit()).hitRate();
        BigDecimal overConfidence = highConfidenceRate.subtract(overall).setScale(4, RoundingMode.HALF_UP);
        BigDecimal coldMissRate = highRiskCount == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf((double) highRiskUpset / highRiskCount).setScale(4, RoundingMode.HALF_UP);
        return new BiasAnalysisResponse(brierScore, overConfidence, coldMissRate, highConfidenceCount, highRiskCount);
    }

    public byte[] exportCsv(LocalDateTime startTime, LocalDateTime endTime) {
        List<AccuracyRecord> records = listRecords(startTime, endTime, 10000);
        StringBuilder builder = new StringBuilder();
        builder.append("report_id,match_id,league,home_team,away_team,prediction_direction,predicted_score,")
                .append("confidence,risk_level,actual_result,actual_score,win_draw_win_hit,score_hit,any_hit,status,recommendation\n");
        for (AccuracyRecord record : records) {
            builder.append(csv(record.reportId())).append(',')
                    .append(csv(record.matchId())).append(',')
                    .append(csv(record.leagueName())).append(',')
                    .append(csv(record.homeTeam())).append(',')
                    .append(csv(record.awayTeam())).append(',')
                    .append(csv(record.predictionDirection())).append(',')
                    .append(csv(record.predictedScore())).append(',')
                    .append(csv(record.confidenceScore())).append(',')
                    .append(csv(record.riskLevel())).append(',')
                    .append(csv(record.actualResult())).append(',')
                    .append(csv(record.actualScore())).append(',')
                    .append(csv(record.winDrawWinHit())).append(',')
                    .append(csv(record.scoreHit())).append(',')
                    .append(csv(record.anyHit())).append(',')
                    .append(csv(record.status())).append(',')
                    .append(csv(record.recommendation()))
                    .append('\n');
        }
        return builder.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private List<PredictionResult> loadPredictions(LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<PredictionResult> wrapper = new LambdaQueryWrapper<>();
        if (startTime != null) {
            wrapper.ge(PredictionResult::getCreatedAt, startTime);
        }
        if (endTime != null) {
            wrapper.le(PredictionResult::getCreatedAt, endTime);
        }
        return predictionResultMapper.selectList(wrapper.orderByDesc(PredictionResult::getCreatedAt));
    }

    private Map<Long, AiAnalysisReport> loadReports(List<PredictionResult> rows) {
        if (rows.isEmpty()) {
            return Map.of();
        }
        return reportMapper.selectBatchIds(rows.stream().map(PredictionResult::getReportId).toList()).stream()
                .collect(java.util.stream.Collectors.toMap(AiAnalysisReport::getId, r -> r));
    }

    private Map<Long, FootballMatch> loadMatches(List<PredictionResult> rows) {
        if (rows.isEmpty()) {
            return Map.of();
        }
        return matchMapper.selectBatchIds(rows.stream().map(PredictionResult::getMatchId).toList()).stream()
                .collect(java.util.stream.Collectors.toMap(FootballMatch::getId, m -> m));
    }

    private AccuracyMetrics computeHit(List<PredictionResult> rows, java.util.function.Function<PredictionResult, Integer> field) {
        long hits = rows.stream()
                .filter(p -> "evaluated".equals(p.getStatus()))
                .filter(p -> Integer.valueOf(1).equals(field.apply(p)))
                .count();
        long evaluated = rows.stream().filter(p -> "evaluated".equals(p.getStatus())).count();
        BigDecimal rate = evaluated == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf((double) hits / evaluated).setScale(4, RoundingMode.HALF_UP);
        return new AccuracyMetrics(rate, hits, evaluated, wilsonLower(hits, evaluated), wilsonUpper(hits, evaluated));
    }

    private BigDecimal wilsonLower(long hits, long total) {
        return BigDecimal.valueOf(wilson(hits, total, WILSON_Z, true)).setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal wilsonUpper(long hits, long total) {
        return BigDecimal.valueOf(wilson(hits, total, WILSON_Z, false)).setScale(4, RoundingMode.HALF_UP);
    }

    private double wilson(long hits, long total, double z, boolean lower) {
        if (total == 0) {
            return 0;
        }
        double phat = (double) hits / total;
        double denominator = 1.0 + (z * z) / total;
        double center = phat + (z * z) / (2.0 * total);
        double offset = z * Math.sqrt(phat * (1 - phat) / total + (z * z) / (4 * total * total));
        double value = lower ? (center - offset) / denominator : (center + offset) / denominator;
        return Math.max(0.0, Math.min(1.0, value));
    }

    private String resolveKey(PredictionResult p, String groupBy) {
        if (!StringUtils.hasText(groupBy)) {
            return "all";
        }
        return switch (groupBy) {
            case "league" -> p.getMatchId() == null ? "unknown" : leagueNameFor(p.getMatchId());
            case "agent" -> p.getAgentId() == null ? "system" : "agent-" + p.getAgentId();
            case "risk" -> p.getRiskLevel() == null ? "unknown" : p.getRiskLevel();
            case "month" -> p.getCreatedAt() == null ? "unknown" : p.getCreatedAt().toLocalDate().withDayOfMonth(1).toString();
            default -> "all";
        };
    }

    private String leagueNameFor(Long matchId) {
        FootballMatch match = matchMapper.selectById(matchId);
        return match == null ? "unknown" : (match.getLeagueName() == null ? "unknown" : match.getLeagueName());
    }

    private String csv(Object value) {
        if (value == null) {
            return "";
        }
        String string = value.toString();
        if (string.contains(",") || string.contains("\"") || string.contains("\n")) {
            return "\"" + string.replace("\"", "\"\"") + "\"";
        }
        return string;
    }

    private record AccuracyMetrics(
            BigDecimal hitRate,
            long hits,
            long evaluated,
            BigDecimal wilsonLower,
            BigDecimal wilsonUpper
    ) {
    }
}
