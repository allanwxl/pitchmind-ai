package com.football.platform.report.application;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ReportMetricExtractor {

    private static final Pattern HOME_WIN = Pattern.compile("主胜概率[^0-9]{0,12}(\\d+(?:\\.\\d+)?)\\s*%");
    private static final Pattern DRAW = Pattern.compile("平局概率[^0-9]{0,12}(\\d+(?:\\.\\d+)?)\\s*%");
    private static final Pattern AWAY_WIN = Pattern.compile("客胜概率[^0-9]{0,12}(\\d+(?:\\.\\d+)?)\\s*%");
    private static final Pattern CONFIDENCE = Pattern.compile("信心指数[^0-9]{0,12}(\\d{1,3})");
    private static final Pattern RISK = Pattern.compile("风险等级[:：\\s|]*([\\u4e00-\\u9fa5A-Za-z]+风险)");
    private static final Pattern SCORE = Pattern.compile("比分预测[:：\\s|]*([0-9]{1,2}\\s*[-:]\\s*[0-9]{1,2})");

    public ExtractedReportMetrics extract(String content) {
        return new ExtractedReportMetrics(
                decimal(content, HOME_WIN),
                decimal(content, DRAW),
                decimal(content, AWAY_WIN),
                score(content),
                integer(content, CONFIDENCE),
                text(content, RISK)
        );
    }

    public String extractRiskLevel(String content) {
        if (!StringUtils.hasText(content)) {
            return null;
        }
        Matcher matcher = RISK.matcher(content);
        return matcher.find() ? matcher.group(1) : null;
    }

    private BigDecimal decimal(String content, Pattern pattern) {
        String text = text(content, pattern);
        return text == null ? null : new BigDecimal(text);
    }

    private Integer integer(String content, Pattern pattern) {
        String text = text(content, pattern);
        return text == null ? null : Integer.valueOf(text);
    }

    private String score(String content) {
        String text = text(content, SCORE);
        return text == null ? null : text.replace(" ", "").replace(":", "-");
    }

    private String text(String content, Pattern pattern) {
        Matcher matcher = pattern.matcher(content == null ? "" : content);
        return matcher.find() ? matcher.group(1) : null;
    }
}
