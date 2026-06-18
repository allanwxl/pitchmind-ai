package com.football.platform.odds.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("match_odds")
public class MatchOdds extends BaseEntity {

    private Long matchId;
    private String oddsType;
    private String marketName;
    private BigDecimal homeWin;
    private BigDecimal draw;
    private BigDecimal awayWin;
    private BigDecimal homeLine;
    private BigDecimal awayLine;
    private BigDecimal handicap;
    private BigDecimal overUnderLine;
    private BigDecimal overOdds;
    private BigDecimal underOdds;
    private String source;
    private String changeDirection;
    private LocalDateTime collectTime;

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public String getOddsType() {
        return oddsType;
    }

    public void setOddsType(String oddsType) {
        this.oddsType = oddsType;
    }

    public String getMarketName() {
        return marketName;
    }

    public void setMarketName(String marketName) {
        this.marketName = marketName;
    }

    public BigDecimal getHomeWin() {
        return homeWin;
    }

    public void setHomeWin(BigDecimal homeWin) {
        this.homeWin = homeWin;
    }

    public BigDecimal getDraw() {
        return draw;
    }

    public void setDraw(BigDecimal draw) {
        this.draw = draw;
    }

    public BigDecimal getAwayWin() {
        return awayWin;
    }

    public void setAwayWin(BigDecimal awayWin) {
        this.awayWin = awayWin;
    }

    public BigDecimal getHomeLine() {
        return homeLine;
    }

    public void setHomeLine(BigDecimal homeLine) {
        this.homeLine = homeLine;
    }

    public BigDecimal getAwayLine() {
        return awayLine;
    }

    public void setAwayLine(BigDecimal awayLine) {
        this.awayLine = awayLine;
    }

    public BigDecimal getHandicap() {
        return handicap;
    }

    public void setHandicap(BigDecimal handicap) {
        this.handicap = handicap;
    }

    public BigDecimal getOverUnderLine() {
        return overUnderLine;
    }

    public void setOverUnderLine(BigDecimal overUnderLine) {
        this.overUnderLine = overUnderLine;
    }

    public BigDecimal getOverOdds() {
        return overOdds;
    }

    public void setOverOdds(BigDecimal overOdds) {
        this.overOdds = overOdds;
    }

    public BigDecimal getUnderOdds() {
        return underOdds;
    }

    public void setUnderOdds(BigDecimal underOdds) {
        this.underOdds = underOdds;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getChangeDirection() {
        return changeDirection;
    }

    public void setChangeDirection(String changeDirection) {
        this.changeDirection = changeDirection;
    }

    public LocalDateTime getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(LocalDateTime collectTime) {
        this.collectTime = collectTime;
    }
}
