package com.football.platform.crawler.application.search;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import com.football.platform.system.application.SecretCryptoService;
import com.football.platform.system.domain.SearchProvider;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
public class HttpJsonSearchService implements CrawlerSearchService {

    private final SecretCryptoService secretCryptoService;
    private final RestClient restClient;

    public HttpJsonSearchService(SecretCryptoService secretCryptoService) {
        this.secretCryptoService = secretCryptoService;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public String name() {
        return "http-json";
    }

    @Override
    public List<SearchResultItem> search(String keyword, int limit) {
        // 此实现为通用兜底，未直接被调用；由 HttpSearchRouter 根据 provider 路由
        return Collections.emptyList();
    }

    public List<SearchResultItem> search(SearchProvider provider, String keyword, int limit) {
        if (provider == null || !StringUtils.hasText(provider.getApiUrl()) || !StringUtils.hasText(keyword)) {
            return List.of();
        }
        try {
            String body = restClient.get()
                    .uri(provider.getApiUrl() + "?q={keyword}&limit={limit}", keyword, limit)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + safeDecrypt(provider.getApiKeyEncrypted()))
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .retrieve()
                    .body(String.class);
            return parse(body, provider.getName());
        } catch (Exception exception) {
            return List.of();
        }
    }

    public List<SearchResultItem> parse(String body, String source) {
        if (body == null || body.isBlank()) {
            return List.of();
        }
        try {
            com.fasterxml.jackson.databind.JsonNode root = new com.fasterxml.jackson.databind.ObjectMapper().readTree(body);
            List<SearchResultItem> results = new ArrayList<>();
            collect(root, "results", source, results);
            collect(root, "data", source, results);
            collect(root, "items", source, results);
            collect(root, "news", source, results);
            collect(root, "articles", source, results);
            collect(root, "organic_results", source, results);
            return results;
        } catch (Exception exception) {
            return List.of();
        }
    }

    private void collect(com.fasterxml.jackson.databind.JsonNode root, String key, String source, List<SearchResultItem> results) {
        com.fasterxml.jackson.databind.JsonNode node = root == null ? null : root.get(key);
        if (node == null || !node.isArray()) {
            return;
        }
        for (com.fasterxml.jackson.databind.JsonNode item : node) {
            SearchResultItem result = new SearchResultItem();
            result.title = text(item, "title", "name");
            result.url = text(item, "url", "link");
            result.snippet = text(item, "snippet", "summary", "content");
            result.source = text(item, "source");
            if (result.source == null) {
                result.source = source;
            }
            if (result.title != null) {
                results.add(result);
            }
        }
    }

    private String text(com.fasterxml.jackson.databind.JsonNode node, String... keys) {
        for (String key : keys) {
            com.fasterxml.jackson.databind.JsonNode child = node.get(key);
            if (child != null && child.isValueNode()) {
                String value = child.asText();
                if (StringUtils.hasText(value)) {
                    return value;
                }
            }
        }
        return null;
    }

    private String safeDecrypt(String encrypted) {
        try {
            return secretCryptoService.decrypt(encrypted);
        } catch (Exception exception) {
            return "";
        }
    }
}
