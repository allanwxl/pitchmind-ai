package com.football.platform.crawler.application.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.MatchItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.OddsItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.NewsItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.InjuryItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import com.football.platform.system.application.SecretCryptoService;
import com.football.platform.system.domain.ExternalDataSource;
import com.football.platform.system.infrastructure.mapper.ExternalDataSourceMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class HttpJsonDataSourceAdapter {

    private final ExternalDataSourceMapper externalDataSourceMapper;
    private final SecretCryptoService secretCryptoService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public HttpJsonDataSourceAdapter(
            ExternalDataSourceMapper externalDataSourceMapper,
            SecretCryptoService secretCryptoService,
            ObjectMapper objectMapper
    ) {
        this.externalDataSourceMapper = externalDataSourceMapper;
        this.secretCryptoService = secretCryptoService;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public FetchResult<MatchItem> fetchMatches(Long dataSourceId, CrawlerQuery query) {
        ExternalDataSource dataSource = requireDataSource(dataSourceId);
        String body = call(dataSource, query);
        JsonNode root = parse(body);
        List<MatchItem> items = new ArrayList<>();
        for (JsonNode node : collectArray(root, "matches", "data", "items", "results")) {
            MatchItem item = new MatchItem();
            item.externalId = textOrNull(node, "id", "externalId", "match_id");
            item.leagueName = textOrNull(node, "league", "leagueName", "competition");
            item.season = textOrNull(node, "season");
            item.matchTime = parseDate(textOrNull(node, "matchTime", "kickoff", "date"));
            item.homeTeam = textOrNull(node, "homeTeam", "home", "home_team");
            item.awayTeam = textOrNull(node, "awayTeam", "away", "away_team");
            item.status = textOrNull(node, "status");
            item.homeScore = numberOrNull(node, "homeScore", "home_score");
            item.awayScore = numberOrNull(node, "awayScore", "away_score");
            items.add(item);
        }
        return new FetchResult<>(items, dataSource.getName());
    }

    public FetchResult<OddsItem> fetchOdds(Long dataSourceId, CrawlerQuery query) {
        ExternalDataSource dataSource = requireDataSource(dataSourceId);
        String body = call(dataSource, query);
        JsonNode root = parse(body);
        List<OddsItem> items = new ArrayList<>();
        for (JsonNode node : collectArray(root, "odds", "data", "items", "results")) {
            OddsItem item = new OddsItem();
            String externalId = textOrNull(node, "matchId", "match_id", "externalId");
            if (externalId != null) {
                try {
                    item.matchExternalId = Long.parseLong(externalId);
                } catch (NumberFormatException ignored) {
                    item.matchExternalId = null;
                }
            }
            item.oddsType = textOrNull(node, "oddsType", "market");
            item.marketName = textOrNull(node, "marketName", "name");
            item.homeWin = decimalOrNull(node, "homeWin", "home");
            item.draw = decimalOrNull(node, "draw", "draw_odds");
            item.awayWin = decimalOrNull(node, "awayWin", "away");
            item.homeLine = decimalOrNull(node, "homeLine", "home_line");
            item.awayLine = decimalOrNull(node, "awayLine", "away_line");
            item.handicap = decimalOrNull(node, "handicap");
            item.overUnderLine = decimalOrNull(node, "overUnderLine", "line");
            item.overOdds = decimalOrNull(node, "overOdds", "over");
            item.underOdds = decimalOrNull(node, "underOdds", "under");
            item.source = dataSource.getName();
            item.changeDirection = textOrNull(node, "changeDirection", "direction");
            item.collectTime = LocalDateTime.now();
            items.add(item);
        }
        return new FetchResult<>(items, dataSource.getName());
    }

    public FetchResult<NewsItem> fetchNews(Long dataSourceId, CrawlerQuery query) {
        ExternalDataSource dataSource = requireDataSource(dataSourceId);
        String body = call(dataSource, query);
        JsonNode root = parse(body);
        List<NewsItem> items = new ArrayList<>();
        for (JsonNode node : collectArray(root, "news", "data", "items", "results")) {
            NewsItem item = new NewsItem();
            String externalId = textOrNull(node, "matchId", "match_id");
            if (externalId != null) {
                try {
                    item.matchExternalId = Long.parseLong(externalId);
                } catch (NumberFormatException ignored) {
                    item.matchExternalId = null;
                }
            }
            item.title = textOrNull(node, "title");
            item.url = textOrNull(node, "url", "link");
            item.source = textOrNull(node, "source");
            item.summary = textOrNull(node, "summary", "snippet");
            item.sentiment = textOrNull(node, "sentiment");
            item.impactLevel = textOrNull(node, "impactLevel", "impact");
            item.keywords = textOrNull(node, "keywords");
            item.publishedAt = parseDate(textOrNull(node, "publishedAt", "date"));
            items.add(item);
        }
        return new FetchResult<>(items, dataSource.getName());
    }

    public FetchResult<InjuryItem> fetchInjuries(Long dataSourceId, CrawlerQuery query) {
        ExternalDataSource dataSource = requireDataSource(dataSourceId);
        String body = call(dataSource, query);
        JsonNode root = parse(body);
        List<InjuryItem> items = new ArrayList<>();
        for (JsonNode node : collectArray(root, "injuries", "data", "items", "results")) {
            InjuryItem item = new InjuryItem();
            String externalId = textOrNull(node, "matchId", "match_id");
            if (externalId != null) {
                try {
                    item.matchExternalId = Long.parseLong(externalId);
                } catch (NumberFormatException ignored) {
                    item.matchExternalId = null;
                }
            }
            item.teamName = textOrNull(node, "teamName", "team");
            item.playerName = textOrNull(node, "playerName", "player");
            item.reason = textOrNull(node, "reason", "injury");
            item.impactLevel = textOrNull(node, "impactLevel", "impact");
            item.expectedReturnAt = parseDate(textOrNull(node, "expectedReturnAt", "returnDate"));
            item.status = textOrNull(node, "status");
            item.source = dataSource.getName();
            items.add(item);
        }
        return new FetchResult<>(items, dataSource.getName());
    }

    public List<SearchResultItem> fetchSearchResults(Long dataSourceId, CrawlerQuery query) {
        ExternalDataSource dataSource = requireDataSource(dataSourceId);
        String body = call(dataSource, query);
        JsonNode root = parse(body);
        List<SearchResultItem> results = new ArrayList<>();
        for (JsonNode node : collectArray(root, "results", "data", "items", "news", "articles")) {
            SearchResultItem item = new SearchResultItem();
            item.title = textOrNull(node, "title");
            item.url = textOrNull(node, "url", "link");
            item.snippet = textOrNull(node, "snippet", "summary", "content");
            item.source = textOrNull(node, "source");
            results.add(item);
        }
        return results;
    }

    private ExternalDataSource requireDataSource(Long dataSourceId) {
        if (dataSourceId == null) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "HTTP 数据源必须关联 data_source");
        }
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(dataSourceId);
        if (dataSource == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "数据源不存在");
        }
        if (!StringUtils.hasText(dataSource.getApiUrl())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "数据源未配置 API 地址");
        }
        return dataSource;
    }

    private String call(ExternalDataSource dataSource, CrawlerQuery query) {
        String apiKey = secretCryptoService.decrypt(dataSource.getApiKeyEncrypted());
        HttpMethod method = HttpMethod.valueOf(StringUtils.hasText(dataSource.getRequestMethod())
                ? dataSource.getRequestMethod() : "GET");
        URI uri = buildUri(dataSource.getApiUrl(), dataSource, apiKey, query);
        var request = restClient.method(method).uri(uri);
        if ("bearer".equalsIgnoreCase(dataSource.getAuthType()) && StringUtils.hasText(apiKey)) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        } else if ("api_key_header".equalsIgnoreCase(dataSource.getAuthType()) && StringUtils.hasText(apiKey)) {
            request.header("X-API-Key", apiKey);
        }
        request.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
        return request.retrieve().body(String.class);
    }

    private URI buildUri(String apiUrl, ExternalDataSource dataSource, String apiKey, CrawlerQuery query) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiUrl);
        if ("api_key_query".equalsIgnoreCase(dataSource.getAuthType()) && StringUtils.hasText(apiKey)) {
            builder.queryParam("api_key", apiKey);
        }
        if (StringUtils.hasText(dataSource.getParamsJson())) {
            try {
                JsonNode params = objectMapper.readTree(dataSource.getParamsJson());
                params.fields().forEachRemaining(entry -> {
                    String value = resolve(entry.getValue().asText(), query);
                    if (value != null) {
                        builder.queryParam(entry.getKey(), value);
                    }
                });
            } catch (Exception ignored) {
                // params 配置不合法时静默忽略
            }
        }
        return builder.build(true).toUri();
    }

    private String resolve(String template, CrawlerQuery query) {
        if (template == null) {
            return null;
        }
        String result = template;
        if (result.contains("${leagueName}")) {
            result = result.replace("${leagueName}", query.getLeagueName() == null ? "" : query.getLeagueName());
        }
        if (result.contains("${keyword}")) {
            result = result.replace("${keyword}", query.getKeyword() == null ? "" : query.getKeyword());
        }
        if (result.contains("${daysAhead}")) {
            result = result.replace("${daysAhead}", String.valueOf(query.getDaysAhead() == null ? 7 : query.getDaysAhead()));
        }
        return result;
    }

    private JsonNode parse(String body) {
        try {
            return objectMapper.readTree(body == null ? "{}" : body);
        } catch (Exception exception) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "数据源返回非 JSON 格式: " + exception.getMessage());
        }
    }

    private List<JsonNode> collectArray(JsonNode root, String... keys) {
        if (root == null || root.isMissingNode() || root.isNull()) {
            return List.of();
        }
        if (root.isArray()) {
            List<JsonNode> list = new ArrayList<>();
            root.forEach(list::add);
            return list;
        }
        for (String key : keys) {
            JsonNode node = root.get(key);
            if (node != null && node.isArray()) {
                List<JsonNode> list = new ArrayList<>();
                node.forEach(list::add);
                return list;
            }
        }
        return List.of();
    }

    private String textOrNull(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode child = node.get(key);
            if (child != null && !child.isNull() && child.isValueNode()) {
                String value = child.asText();
                if (StringUtils.hasText(value)) {
                    return value;
                }
            }
        }
        return null;
    }

    private BigDecimal decimalOrNull(JsonNode node, String... keys) {
        String value = textOrNull(node, keys);
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private Integer numberOrNull(JsonNode node, String... keys) {
        String value = textOrNull(node, keys);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private LocalDateTime parseDate(String value) {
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
                return LocalDateTime.parse(value, java.time.format.DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
                // 尝试下一个格式
            }
        }
        return null;
    }
}
