package com.football.platform.report.application.hit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HitRuleEvaluatorTest {

    private final HitRuleEvaluator evaluator = new HitRuleEvaluator();

    @Test
    void winDrawWinHitMatchesDirection() {
        assertTrue(evaluator.isWinDrawWinHit("home_win", "home_win"));
        assertTrue(evaluator.isWinDrawWinHit("draw", "draw"));
        assertFalse(evaluator.isWinDrawWinHit("home_win", "away_win"));
    }

    @Test
    void winDrawWinHitHandlesBlanks() {
        assertFalse(evaluator.isWinDrawWinHit(null, "home_win"));
        assertFalse(evaluator.isWinDrawWinHit("home_win", ""));
    }

    @Test
    void scoreHitNormalizes() {
        assertTrue(evaluator.isScoreHit("2-1", "2 : 1"));
        assertTrue(evaluator.isScoreHit("0-0", "0:0"));
        assertFalse(evaluator.isScoreHit("2-1", "3-1"));
    }

    @Test
    void computeMatchResultReturnsCorrect() {
        assertEquals("home_win", evaluator.computeMatchResult(2, 1));
        assertEquals("draw", evaluator.computeMatchResult(0, 0));
        assertEquals("away_win", evaluator.computeMatchResult(1, 2));
    }

    @Test
    void computeActualScoreFormats() {
        assertEquals("3-1", evaluator.computeActualScore(3, 1));
    }

    @Test
    void overUnderHitRequiresLineMatch() {
        assertTrue(evaluator.isOverUnderHit(java.math.BigDecimal.valueOf(2.5), java.math.BigDecimal.valueOf(2.5), 3));
        assertFalse(evaluator.isOverUnderHit(java.math.BigDecimal.valueOf(2.5), java.math.BigDecimal.valueOf(2.5), 1));
        assertFalse(evaluator.isOverUnderHit(java.math.BigDecimal.valueOf(2.5), java.math.BigDecimal.valueOf(3.0), 3));
    }
}
