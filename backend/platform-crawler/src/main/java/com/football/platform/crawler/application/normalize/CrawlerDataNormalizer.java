package com.football.platform.crawler.application.normalize;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CrawlerDataNormalizer {

    private static final Pattern CLUB_SUFFIX = Pattern.compile(
            "\\s*(FC|CF|SC|Club|Club de Futbol|Utd|United|City|热刺|俱乐部|足球俱乐部|队)\\s*$",
            Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> LEAGUE_ALIAS = Map.ofEntries(
            Map.entry("premier league", "Premier League"),
            Map.entry("epl", "Premier League"),
            Map.entry("english premier league", "Premier League"),
            Map.entry("英格兰超级联赛", "Premier League"),
            Map.entry("la liga", "La Liga"),
            Map.entry("laliga", "La Liga"),
            Map.entry("西班牙甲级联赛", "La Liga"),
            Map.entry("serie a", "Serie A"),
            Map.entry("意大利甲级联赛", "Serie A"),
            Map.entry("bundesliga", "Bundesliga"),
            Map.entry("德国甲级联赛", "Bundesliga"),
            Map.entry("ligue 1", "Ligue 1"),
            Map.entry("法国甲级联赛", "Ligue 1"),
            Map.entry("champions league", "UEFA Champions League"),
            Map.entry("ucl", "UEFA Champions League"),
            Map.entry("欧洲冠军联赛", "UEFA Champions League"),
            Map.entry("europa league", "UEFA Europa League"),
            Map.entry("欧罗巴联赛", "UEFA Europa League"),
            Map.entry("world cup", "FIFA World Cup"),
            Map.entry("世界杯", "FIFA World Cup"),
            Map.entry("euro", "UEFA Euro"),
            Map.entry("european championship", "UEFA Euro"),
            Map.entry("欧洲杯", "UEFA Euro"),
            Map.entry("csl", "Chinese Super League"),
            Map.entry("中超", "Chinese Super League"),
            Map.entry("中超联赛", "Chinese Super League")
    );

    private static final List<String> POSITIVE_KEYWORDS = List.of(
            "连胜", "晋级", "复出", "大胜", "完胜", "首胜", "不败", "破门", "world cup", "won", "victory", "advance");
    private static final List<String> NEGATIVE_KEYWORDS = List.of(
            "伤停", "缺阵", "停赛", "红牌", "失利", "惨败", "换帅", "降级", "injury", "injured", "suspension", "red card", "loss");

    public String normalizeTeamName(String name) {
        if (!StringUtils.hasText(name)) {
            return name;
        }
        String trimmed = name.trim().replaceAll("\\s+", " ");
        String noSuffix = CLUB_SUFFIX.matcher(trimmed).replaceAll("");
        return noSuffix.trim();
    }

    public String teamKey(String name) {
        String normalized = normalizeTeamName(name);
        return normalized == null ? "" : normalized.toLowerCase(Locale.ROOT);
    }

    public String normalizeLeagueName(String name) {
        if (!StringUtils.hasText(name)) {
            return name;
        }
        String key = name.trim().toLowerCase(Locale.ROOT);
        return LEAGUE_ALIAS.getOrDefault(key, name.trim());
    }

    public String normalizeSource(String source, String fallback) {
        if (StringUtils.hasText(source)) {
            return source.trim();
        }
        return StringUtils.hasText(fallback) ? fallback.trim() : "unknown";
    }

    public LocalDateTime parseMatchTime(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String[] patterns = new String[] {
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy/MM/dd HH:mm",
                "yyyy-MM-dd"
        };
        for (String pattern : patterns) {
            try {
                return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
                // 尝试下一个格式
            }
        }
        return null;
    }

    public String classifySentiment(String text) {
        if (!StringUtils.hasText(text)) {
            return "neutral";
        }
        String lower = text.toLowerCase(Locale.ROOT);
        int positive = matchCount(lower, POSITIVE_KEYWORDS);
        int negative = matchCount(lower, NEGATIVE_KEYWORDS);
        if (positive > negative) {
            return "positive";
        }
        if (negative > positive) {
            return "negative";
        }
        return "neutral";
    }

    public String classifyImpactLevel(String text, String sentiment) {
        if (!StringUtils.hasText(text)) {
            return "low";
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("伤停") || lower.contains("缺阵") || lower.contains("停赛")
                || lower.contains("injury") || lower.contains("suspension") || lower.contains("红牌")) {
            return "high";
        }
        if ("positive".equalsIgnoreCase(sentiment) || "negative".equalsIgnoreCase(sentiment)) {
            return "medium";
        }
        return "low";
    }

    private int matchCount(String text, List<String> keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase(Locale.ROOT))) {
                count++;
            }
        }
        return count;
    }
}
