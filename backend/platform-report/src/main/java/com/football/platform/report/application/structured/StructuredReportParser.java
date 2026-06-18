package com.football.platform.report.application.structured;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.ai.application.error.ReportParseException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class StructuredReportParser {

    private final ObjectMapper objectMapper;

    public StructuredReportParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public StructuredReport parse(String content) {
        if (!StringUtils.hasText(content)) {
            throw new ReportParseException("AI 报告内容为空", true);
        }
        JsonNode node = extractJsonNode(content);
        if (node == null) {
            throw new ReportParseException("未在 AI 输出中识别到 JSON 结构", true);
        }
        try {
            BigDecimal homeWin = decimal(node, "homeWinProbability", "home_win_probability");
            BigDecimal draw = decimal(node, "drawProbability", "draw_probability");
            BigDecimal awayWin = decimal(node, "awayWinProbability", "away_win_probability");
            String predictedScore = text(node, "predictedScore", "predicted_score", "score");
            String direction = direction(node, homeWin, draw, awayWin);
            String recommendation = text(node, "recommendation", "recommend", "suggestion", "advice");
            String riskLevel = text(node, "riskLevel", "risk_level", "risk");
            Integer confidence = integer(node, "confidenceScore", "confidence_score", "confidence");
            List<String> factors = listOfStrings(node, "keyFactors", "key_factors", "factors", "reasons");
            String serialized = objectMapper.writeValueAsString(node);
            return new StructuredReport(
                    serialized,
                    homeWin,
                    draw,
                    awayWin,
                    predictedScore,
                    direction,
                    recommendation,
                    confidence,
                    riskLevel,
                    factors
            );
        } catch (Exception exception) {
            throw new ReportParseException("结构化字段解析失败：" + exception.getMessage(), exception, true);
        }
    }

    private JsonNode extractJsonNode(String content) {
        String trimmed = content.trim();
        try {
            return objectMapper.readTree(trimmed);
        } catch (Exception ignored) {
            // 继续尝试从代码块中提取
        }
        int startFence = trimmed.indexOf("```json");
        if (startFence >= 0) {
            int bodyStart = trimmed.indexOf('\n', startFence);
            int endFence = bodyStart > 0 ? trimmed.indexOf("```", bodyStart) : -1;
            if (bodyStart > 0 && endFence > bodyStart) {
                String body = trimmed.substring(bodyStart, endFence).trim();
                try {
                    return objectMapper.readTree(body);
                } catch (Exception exception) {
                    throw new ReportParseException("无法解析 Markdown JSON 代码块", exception, true);
                }
            }
        }
        int braceStart = trimmed.indexOf('{');
        int braceEnd = trimmed.lastIndexOf('}');
        if (braceStart >= 0 && braceEnd > braceStart) {
            String body = trimmed.substring(braceStart, braceEnd + 1);
            try {
                return objectMapper.readTree(body);
            } catch (Exception exception) {
                throw new ReportParseException("无法解析嵌入 JSON", exception, true);
            }
        }
        return null;
    }

    private BigDecimal decimal(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child == null || child.isNull()) {
                continue;
            }
            if (child.isNumber()) {
                return new BigDecimal(child.asText());
            }
            if (child.isTextual()) {
                String text = child.asText().trim();
                if (text.isEmpty()) {
                    continue;
                }
                String stripped = text.endsWith("%") ? text.substring(0, text.length() - 1).trim() : text;
                try {
                    return new BigDecimal(stripped);
                } catch (NumberFormatException ignored) {
                    // 尝试下一个
                }
            }
        }
        return null;
    }

    private Integer integer(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child == null || child.isNull()) {
                continue;
            }
            if (child.isInt() || child.isLong()) {
                return child.intValue();
            }
            if (child.isTextual()) {
                try {
                    return Integer.parseInt(child.asText().trim());
                } catch (NumberFormatException ignored) {
                    // 尝试下一个
                }
            }
        }
        return null;
    }

    private String text(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child == null || child.isNull()) {
                continue;
            }
            String value = child.asText();
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private List<String> listOfStrings(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child == null || child.isNull() || !child.isArray()) {
                continue;
            }
            List<String> values = new ArrayList<>();
            for (JsonNode item : child) {
                String text = item.isTextual() ? item.asText() : item.toString();
                if (StringUtils.hasText(text)) {
                    values.add(text);
                }
            }
            if (!values.isEmpty()) {
                return values;
            }
        }
        return Collections.emptyList();
    }

    private String direction(JsonNode node, BigDecimal homeWin, BigDecimal draw, BigDecimal awayWin) {
        String text = text(node, "predictionDirection", "prediction_direction", "direction", "result");
        if (StringUtils.hasText(text)) {
            String lower = text.toLowerCase();
            if (lower.contains("主") || lower.contains("home") || lower.contains("1")) {
                return "home_win";
            }
            if (lower.contains("客") || lower.contains("away") || lower.contains("3")) {
                return "away_win";
            }
            if (lower.contains("平") || lower.contains("draw") || lower.contains("0")) {
                return "draw";
            }
        }
        if (homeWin == null && awayWin == null) {
            return null;
        }
        BigDecimal safeHome = homeWin == null ? BigDecimal.ZERO : homeWin;
        BigDecimal safeDraw = draw == null ? BigDecimal.ZERO : draw;
        BigDecimal safeAway = awayWin == null ? BigDecimal.ZERO : awayWin;
        if (safeHome.compareTo(safeAway) > 0 && safeHome.compareTo(safeDraw) > 0) {
            return "home_win";
        }
        if (safeAway.compareTo(safeHome) > 0 && safeAway.compareTo(safeDraw) > 0) {
            return "away_win";
        }
        if (safeDraw.compareTo(safeHome) > 0 && safeDraw.compareTo(safeAway) > 0) {
            return "draw";
        }
        return null;
    }
}
