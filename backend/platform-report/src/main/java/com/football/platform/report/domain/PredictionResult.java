package com.football.platform.report.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("prediction_result")
public class PredictionResult extends BaseEntity {

    private Long reportId;
    private Long matchId;
    private Long agentId;
    private String predictionDirection;
    private BigDecimal homeWinProbability;
    private BigDecimal drawProbability;
    private BigDecimal awayWinProbability;
    private String predictedScore;
    private Integer confidenceScore;
    private String riskLevel;
    private String status;
    private String actualScore;
    private String matchResult;
    private Integer winDrawWinHit;
    private Integer scoreHit;
    private Integer handicapHit;
    private Integer overUnderHit;
    private Integer anyHit;
    private LocalDateTime evaluatedAt;

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Long getAgentId() {
        return agentId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public String getPredictionDirection() {
        return predictionDirection;
    }

    public void setPredictionDirection(String predictionDirection) {
        this.predictionDirection = predictionDirection;
    }

    public BigDecimal getHomeWinProbability() {
        return homeWinProbability;
    }

    public void setHomeWinProbability(BigDecimal homeWinProbability) {
        this.homeWinProbability = homeWinProbability;
    }

    public BigDecimal getDrawProbability() {
        return drawProbability;
    }

    public void setDrawProbability(BigDecimal drawProbability) {
        this.drawProbability = drawProbability;
    }

    public BigDecimal getAwayWinProbability() {
        return awayWinProbability;
    }

    public void setAwayWinProbability(BigDecimal awayWinProbability) {
        this.awayWinProbability = awayWinProbability;
    }

    public String getPredictedScore() {
        return predictedScore;
    }

    public void setPredictedScore(String predictedScore) {
        this.predictedScore = predictedScore;
    }

    public Integer getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Integer confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getActualScore() {
        return actualScore;
    }

    public void setActualScore(String actualScore) {
        this.actualScore = actualScore;
    }

    public String getMatchResult() {
        return matchResult;
    }

    public void setMatchResult(String matchResult) {
        this.matchResult = matchResult;
    }

    public Integer getWinDrawWinHit() {
        return winDrawWinHit;
    }

    public void setWinDrawWinHit(Integer winDrawWinHit) {
        this.winDrawWinHit = winDrawWinHit;
    }

    public Integer getScoreHit() {
        return scoreHit;
    }

    public void setScoreHit(Integer scoreHit) {
        this.scoreHit = scoreHit;
    }

    public Integer getHandicapHit() {
        return handicapHit;
    }

    public void setHandicapHit(Integer handicapHit) {
        this.handicapHit = handicapHit;
    }

    public Integer getOverUnderHit() {
        return overUnderHit;
    }

    public void setOverUnderHit(Integer overUnderHit) {
        this.overUnderHit = overUnderHit;
    }

    public Integer getAnyHit() {
        return anyHit;
    }

    public void setAnyHit(Integer anyHit) {
        this.anyHit = anyHit;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
