package com.football.platform.report.application.hit;

import com.football.platform.odds.domain.MatchOdds;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class HitRuleEvaluator {

    public boolean isWinDrawWinHit(String prediction, String actualResult) {
        if (!StringUtils.hasText(prediction) || !StringUtils.hasText(actualResult)) {
            return false;
        }
        return prediction.equalsIgnoreCase(actualResult);
    }

    public boolean isScoreHit(String predictedScore, String actualScore) {
        if (!StringUtils.hasText(predictedScore) || !StringUtils.hasText(actualScore)) {
            return false;
        }
        return normalize(predictedScore).equals(normalize(actualScore));
    }

    public boolean isHandicapHit(BigDecimal predictedHandicap, BigDecimal predictedHomeLine, BigDecimal predictedAwayLine,
                                  BigDecimal actualHandicap, BigDecimal actualHomeLine, BigDecimal actualAwayLine) {
        if (predictedHandicap == null || actualHandicap == null) {
            return false;
        }
        if (predictedHandicap.signum() < 0) {
            return isLineHit(predictedHomeLine, actualHomeLine);
        }
        if (predictedHandicap.signum() > 0) {
            return isLineHit(predictedAwayLine, actualAwayLine);
        }
        return isLineHit(predictedHomeLine, actualHomeLine) || isLineHit(predictedAwayLine, actualAwayLine);
    }

    public boolean isOverUnderHit(BigDecimal predictedLine, BigDecimal actualLine, int totalGoals) {
        if (predictedLine == null || actualLine == null) {
            return false;
        }
        if (predictedLine.compareTo(actualLine) != 0) {
            return false;
        }
        return totalGoals > actualLine.intValue();
    }

    public String computeMatchResult(Integer homeScore, Integer awayScore) {
        if (homeScore == null || awayScore == null) {
            return null;
        }
        if (homeScore > awayScore) {
            return "home_win";
        }
        if (homeScore < awayScore) {
            return "away_win";
        }
        return "draw";
    }

    public String computeActualScore(Integer homeScore, Integer awayScore) {
        if (homeScore == null || awayScore == null) {
            return null;
        }
        return homeScore + "-" + awayScore;
    }

    public MatchOdds pickHandicapSnapshot(List<MatchOdds> oddsList) {
        if (oddsList == null || oddsList.isEmpty()) {
            return null;
        }
        return oddsList.get(oddsList.size() - 1);
    }

    public MatchOdds pickOverUnderSnapshot(List<MatchOdds> oddsList) {
        if (oddsList == null || oddsList.isEmpty()) {
            return null;
        }
        return oddsList.get(oddsList.size() - 1);
    }

    private boolean isLineHit(BigDecimal predicted, BigDecimal actual) {
        if (predicted == null || actual == null) {
            return false;
        }
        return predicted.compareTo(actual) >= 0;
    }

    private String normalize(String score) {
        if (score == null) {
            return null;
        }
        return score.replace(" ", "").replace(":", "-").trim();
    }
}
