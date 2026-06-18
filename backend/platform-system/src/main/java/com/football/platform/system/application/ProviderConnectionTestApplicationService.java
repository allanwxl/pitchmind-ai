package com.football.platform.system.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.domain.ExternalDataSource;
import com.football.platform.system.domain.SearchProvider;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import com.football.platform.system.infrastructure.mapper.ExternalDataSourceMapper;
import com.football.platform.system.infrastructure.mapper.SearchProviderMapper;
import com.football.platform.system.interfaces.dto.ConnectionTestResponse;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class ProviderConnectionTestApplicationService {

    private final AiProviderMapper aiProviderMapper;
    private final SearchProviderMapper searchProviderMapper;
    private final ExternalDataSourceMapper externalDataSourceMapper;
    private final SecretCryptoService secretCryptoService;
    private final RestClient restClient;

    public ProviderConnectionTestApplicationService(
            AiProviderMapper aiProviderMapper,
            SearchProviderMapper searchProviderMapper,
            ExternalDataSourceMapper externalDataSourceMapper,
            SecretCryptoService secretCryptoService,
            ObjectMapper objectMapper
    ) {
        this.aiProviderMapper = aiProviderMapper;
        this.searchProviderMapper = searchProviderMapper;
        this.externalDataSourceMapper = externalDataSourceMapper;
        this.secretCryptoService = secretCryptoService;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .messageConverters(converters -> converters.stream()
                        .filter(converter -> converter.getClass().getName().contains("MappingJackson2"))
                        .findFirst()
                        .ifPresent(converter -> {
                            // Keep Spring Boot's default converters; ObjectMapper is injected to ensure Jackson is present.
                            objectMapper.getFactory();
                        }))
                .build();
    }

    public ConnectionTestResponse testAiProvider(Long id) {
        AiProvider provider = aiProviderMapper.selectById(id);
        if (provider == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "AI 服务商不存在");
        }
        return measure(() -> {
            Map<String, Object> body = Map.of(
                    "model", provider.getModelName(),
                    "temperature", 0,
                    "max_tokens", 8,
                    "messages", List.of(
                            Map.of("role", "system", "content", "You are a connectivity checker."),
                            Map.of("role", "user", "content", "Reply OK.")
                    )
            );
            restClient.post()
                    .uri(chatCompletionUrl(provider.getApiBaseUrl()))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + secretCryptoService.decrypt(provider.getApiKeyEncrypted()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        });
    }

    public ConnectionTestResponse testSearchProvider(Long id) {
        SearchProvider provider = searchProviderMapper.selectById(id);
        if (provider == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "搜索服务商不存在");
        }
        return measure(() -> restClient.get()
                .uri(provider.getApiUrl())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + secretCryptoService.decrypt(provider.getApiKeyEncrypted()))
                .retrieve()
                .toBodilessEntity());
    }

    public ConnectionTestResponse testDataSource(Long id) {
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(id);
        if (dataSource == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "数据源不存在");
        }
        if (!StringUtils.hasText(dataSource.getApiUrl())) {
            return new ConnectionTestResponse(false, 0L, "API 地址为空，无法测试", LocalDateTime.now());
        }
        return measure(() -> requestDataSource(dataSource));
    }

    private void requestDataSource(ExternalDataSource dataSource) {
        String apiKey = secretCryptoService.decrypt(dataSource.getApiKeyEncrypted());
        URI uri = dataSourceUri(dataSource, apiKey);
        HttpMethod method = HttpMethod.valueOf(StringUtils.hasText(dataSource.getRequestMethod()) ? dataSource.getRequestMethod() : "GET");
        var request = restClient.method(method).uri(uri);
        if ("bearer".equalsIgnoreCase(dataSource.getAuthType()) && StringUtils.hasText(apiKey)) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        }
        if ("api_key_header".equalsIgnoreCase(dataSource.getAuthType()) && StringUtils.hasText(apiKey)) {
            request.header("X-API-Key", apiKey);
        }
        request.retrieve().toBodilessEntity();
    }

    private URI dataSourceUri(ExternalDataSource dataSource, String apiKey) {
        if ("api_key_query".equalsIgnoreCase(dataSource.getAuthType()) && StringUtils.hasText(apiKey)) {
            return UriComponentsBuilder.fromUriString(dataSource.getApiUrl())
                    .queryParam("api_key", apiKey)
                    .build(true)
                    .toUri();
        }
        return URI.create(dataSource.getApiUrl());
    }

    private ConnectionTestResponse measure(CheckedRunnable runnable) {
        Instant start = Instant.now();
        try {
            runnable.run();
            return new ConnectionTestResponse(true, elapsed(start), "ok", LocalDateTime.now());
        } catch (Exception exception) {
            return new ConnectionTestResponse(false, elapsed(start), limit(exception.getMessage()), LocalDateTime.now());
        }
    }

    private long elapsed(Instant start) {
        return Duration.between(start, Instant.now()).toMillis();
    }

    private String chatCompletionUrl(String apiBaseUrl) {
        String normalized = apiBaseUrl.endsWith("/") ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1) : apiBaseUrl;
        if (normalized.endsWith("/chat/completions")) {
            return normalized;
        }
        return normalized + "/chat/completions";
    }

    private String limit(String value) {
        if (value == null || value.length() <= 255) {
            return value;
        }
        return value.substring(0, 255);
    }

    @FunctionalInterface
    private interface CheckedRunnable {
        void run() throws Exception;
    }
}
