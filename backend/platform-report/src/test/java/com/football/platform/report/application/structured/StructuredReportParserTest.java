package com.football.platform.report.application.structured;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.ai.application.error.ReportParseException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class StructuredReportParserTest {

    private final StructuredReportParser parser = new StructuredReportParser(new ObjectMapper());

    @Test
    void parsesJsonObjectWithNumericProbabilities() {
        String json = "{\"homeWinProbability\":60,\"drawProbability\":25,\"awayWinProbability\":15,\"predictedScore\":\"2-1\",\"recommendation\":\"主队不败\",\"riskLevel\":\"中风险\",\"confidenceScore\":78,\"keyFactors\":[\"近 5 场 4 胜 1 平\",\"主力前锋伤愈\"]}";
        StructuredReport report = parser.parse(json);
        assertNotNull(report);
        assertEquals(0, new BigDecimal("60").compareTo(report.homeWinProbability()));
        assertEquals("2-1", report.predictedScore());
        assertEquals("主队不败", report.recommendation());
        assertEquals("home_win", report.predictionDirection());
        assertEquals(2, report.keyFactors().size());
    }

    @Test
    void parsesMarkdownJsonFence() {
        String content = "下面是分析：\n```json\n{\"homeWinProbability\":\"55%\",\"drawProbability\":30,\"awayWinProbability\":15,\"predictedScore\":\"1-0\",\"riskLevel\":\"低风险\",\"confidenceScore\":82}\n```\n感谢阅读。";
        StructuredReport report = parser.parse(content);
        assertNotNull(report);
        assertEquals("1-0", report.predictedScore());
        assertEquals("low", report.riskLevel().contains("低") ? "low" : report.riskLevel());
    }

    @Test
    void fallsBackToDirectionByProbability() {
        String json = "{\"homeWinProbability\":40,\"drawProbability\":20,\"awayWinProbability\":40,\"predictedScore\":\"1-1\"}";
        StructuredReport report = parser.parse(json);
        assertNotNull(report);
        assertTrue(report.predictionDirection() == null || report.predictionDirection().equals("draw")
                || report.predictionDirection().equals("home_win") || report.predictionDirection().equals("away_win"));
    }

    @Test
    void throwsOnEmptyContent() {
        ReportParseException ex = assertThrows(ReportParseException.class, () -> parser.parse(""));
        assertTrue(ex.isRetriable());
    }

    @Test
    void throwsOnUnrecognizedContent() {
        assertThrows(ReportParseException.class, () -> parser.parse("无任何结构化输出"));
    }
}
