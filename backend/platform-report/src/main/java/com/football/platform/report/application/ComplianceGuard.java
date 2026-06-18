package com.football.platform.report.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class ComplianceGuard {

    private static final String NOTICE = "赛事结果具有不确定性，平台分析仅基于公开数据和模型推演，不构成投注建议，请理性参考。";
    private static final List<String> BANNED_TERMS = List.of(
            "必中",
            "稳赚",
            "包赔",
            "重仓",
            "梭哈",
            "无脑买",
            "稳胆"
    );
    private static final List<Pattern> RED_FLAG_PATTERNS = List.of(
            Pattern.compile("(\\d+)\\s*倍\\s*投"),
            Pattern.compile("一定(?:能|会)(?:赢|中)"),
            Pattern.compile("赔率(?:过低|过高|没风险)")
    );

    private final ObjectMapper objectMapper;

    public ComplianceGuard(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ComplianceResult review(String content) {
        List<String> matchedTerms = new ArrayList<>();
        List<String> matchedPatterns = new ArrayList<>();
        String sanitized = content == null ? "" : content;
        for (String term : BANNED_TERMS) {
            if (sanitized.contains(term)) {
                matchedTerms.add(term);
                sanitized = sanitized.replace(term, "理性参考");
            }
        }
        for (Pattern pattern : RED_FLAG_PATTERNS) {
            if (pattern.matcher(sanitized).find()) {
                matchedPatterns.add(pattern.pattern());
                sanitized = pattern.matcher(sanitized).replaceAll("（话术待优化）");
            }
        }
        boolean aiReviewRequired = !matchedTerms.isEmpty() || !matchedPatterns.isEmpty();
        if (!sanitized.contains(NOTICE)) {
            sanitized = sanitized + "\n\n> " + NOTICE;
        }
        return new ComplianceResult(sanitized, aiReviewRequired, matchedTerms, matchedPatterns, NOTICE, toJson(matchedTerms, matchedPatterns));
    }

    public String sanitize(String content) {
        return review(content).content();
    }

    public String toJson(List<String> terms, List<String> patterns) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("bannedTerms", terms);
            payload.put("redFlagPatterns", patterns);
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    public record ComplianceResult(
            String content,
            boolean aiReviewRequired,
            List<String> matchedTerms,
            List<String> matchedPatterns,
            String notice,
            String detailJson
    ) {
    }
}
