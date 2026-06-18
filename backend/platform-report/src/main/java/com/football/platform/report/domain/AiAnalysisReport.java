package com.football.platform.report.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("ai_analysis_report")
public class AiAnalysisReport extends BaseEntity {

    private Long matchId;
    private String reportContent;
    private String structuredJson;
    private BigDecimal homeWinProbability;
    private BigDecimal drawProbability;
    private BigDecimal awayWinProbability;
    private String predictedScore;
    private String predictionDirection;
    private String recommendation;
    private String keyFactors;
    private Integer confidenceScore;
    private String riskLevel;
    private String complianceStatus;
    private String rejectReason;
    private String complianceDetailJson;
    private Integer humanConfirmed;
    private LocalDateTime reviewRequestedAt;
    private LocalDateTime reviewedAt;
    private String status;
    private LocalDateTime generatedAt;
    private LocalDateTime publishedAt;

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public String getReportContent() {
        return reportContent;
    }

    public void setReportContent(String reportContent) {
        this.reportContent = reportContent;
    }

    public String getStructuredJson() {
        return structuredJson;
    }

    public void setStructuredJson(String structuredJson) {
        this.structuredJson = structuredJson;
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

    public String getPredictionDirection() {
        return predictionDirection;
    }

    public void setPredictionDirection(String predictionDirection) {
        this.predictionDirection = predictionDirection;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getKeyFactors() {
        return keyFactors;
    }

    public void setKeyFactors(String keyFactors) {
        this.keyFactors = keyFactors;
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

    public String getComplianceStatus() {
        return complianceStatus;
    }

    public void setComplianceStatus(String complianceStatus) {
        this.complianceStatus = complianceStatus;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public String getComplianceDetailJson() {
        return complianceDetailJson;
    }

    public void setComplianceDetailJson(String complianceDetailJson) {
        this.complianceDetailJson = complianceDetailJson;
    }

    public Integer getHumanConfirmed() {
        return humanConfirmed;
    }

    public void setHumanConfirmed(Integer humanConfirmed) {
        this.humanConfirmed = humanConfirmed;
    }

    public LocalDateTime getReviewRequestedAt() {
        return reviewRequestedAt;
    }

    public void setReviewRequestedAt(LocalDateTime reviewRequestedAt) {
        this.reviewRequestedAt = reviewRequestedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
