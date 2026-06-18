package com.football.platform.report.application.hit;

import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.report.domain.PredictionResult;
import com.football.platform.report.domain.PredictionStatus;
import com.football.platform.report.infrastructure.mapper.PredictionResultMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchResultService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MatchResultService.class);

    private final FootballMatchMapper footballMatchMapper;
    private final PredictionResultMapper predictionResultMapper;
    private final HitRuleEvaluator hitRuleEvaluator;

    public MatchResultService(
            FootballMatchMapper footballMatchMapper,
            PredictionResultMapper predictionResultMapper,
            HitRuleEvaluator hitRuleEvaluator
    ) {
        this.footballMatchMapper = footballMatchMapper;
        this.predictionResultMapper = predictionResultMapper;
        this.hitRuleEvaluator = hitRuleEvaluator;
    }

    @Transactional
    public void recordResult(Long matchId, Integer homeScore, Integer awayScore, String source) {
        if (matchId == null || homeScore == null || awayScore == null) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "比赛 ID 和比分不能为空");
        }
        FootballMatch match = footballMatchMapper.selectById(matchId);
        if (match == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "比赛不存在");
        }
        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setFinalScore(homeScore + "-" + awayScore);
        match.setMatchResult(hitRuleEvaluator.computeMatchResult(homeScore, awayScore));
        match.setResultSource(source == null ? "manual" : source);
        match.setResultRecordedAt(LocalDateTime.now());
        match.setStatus("finished");
        footballMatchMapper.updateById(match);

        reevaluatePredictions(matchId, homeScore, awayScore);
    }

    public void reevaluatePredictions(Long matchId, Integer homeScore, Integer awayScore) {
        String actualResult = hitRuleEvaluator.computeMatchResult(homeScore, awayScore);
        String actualScore = hitRuleEvaluator.computeActualScore(homeScore, awayScore);
        if (actualResult == null) {
            return;
        }
        List<PredictionResult> pending = predictionResultMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PredictionResult>()
                        .eq(PredictionResult::getMatchId, matchId)
                        .eq(PredictionResult::getStatus, PredictionStatus.PENDING));
        for (PredictionResult prediction : pending) {
            evaluate(prediction, actualResult, actualScore, homeScore, awayScore);
            predictionResultMapper.updateById(prediction);
        }
    }

    private void evaluate(PredictionResult prediction, String actualResult, String actualScore,
                          Integer homeScore, Integer awayScore) {
        boolean winDrawWinHit = hitRuleEvaluator.isWinDrawWinHit(prediction.getPredictionDirection(), actualResult);
        boolean scoreHit = hitRuleEvaluator.isScoreHit(prediction.getPredictedScore(), actualScore);
        // 让球/大小球：MVP 阶段命中规则默认 false（需要真实盘口数据接入，阶段 F 后续可接）
        boolean handicapHit = false;
        boolean overUnderHit = false;
        boolean anyHit = winDrawWinHit || scoreHit || handicapHit || overUnderHit;
        prediction.setStatus(PredictionStatus.EVALUATED);
        prediction.setActualScore(actualScore);
        prediction.setMatchResult(actualResult);
        prediction.setWinDrawWinHit(booleanToInt(winDrawWinHit));
        prediction.setScoreHit(booleanToInt(scoreHit));
        prediction.setHandicapHit(booleanToInt(handicapHit));
        prediction.setOverUnderHit(booleanToInt(overUnderHit));
        prediction.setAnyHit(booleanToInt(anyHit));
        prediction.setEvaluatedAt(LocalDateTime.now());
        LOGGER.debug("预测报告 #{} 命中判定：WDW={} score={} any={}",
                prediction.getReportId(), winDrawWinHit, scoreHit, anyHit);
    }

    private int booleanToInt(boolean value) {
        return value ? 1 : 0;
    }
}
