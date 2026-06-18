package com.football.platform.ai.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.ai.application.error.AiCallException;
import com.football.platform.system.application.SecretCryptoService;
import com.football.platform.system.domain.AiProvider;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class OpenAiCompatibleClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final SecretCryptoService secretCryptoService;

    public OpenAiCompatibleClient(ObjectMapper objectMapper, SecretCryptoService secretCryptoService) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
        this.secretCryptoService = secretCryptoService;
    }

    public AiCompletionResult complete(AiProvider provider, String systemPrompt, String userPrompt) {
        Map<String, Object> body = Map.of(
                "model", provider.getModelName(),
                "temperature", provider.getTemperature(),
                "max_tokens", provider.getMaxTokens(),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );
        String rawResponse;
        try {
            rawResponse = restClient.post()
                    .uri(chatCompletionUrl(provider.getApiBaseUrl()))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + secretCryptoService.decrypt(provider.getApiKeyEncrypted()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.TooManyRequests exception) {
            throw AiCallException.retriable("AI 服务触发限流：" + exception.getMessage(), 429);
        } catch (HttpClientErrorException exception) {
            int status = exception.getStatusCode().value();
            boolean retriable = status == 408 || status == 425 || status == 429;
            throw new AiCallException("AI 服务调用失败 (" + status + "): " + exception.getMessage(), retriable, status);
        } catch (HttpServerErrorException exception) {
            throw AiCallException.retriable("AI 服务端错误：" + exception.getMessage(), exception.getStatusCode().value());
        } catch (ResourceAccessException exception) {
            throw AiCallException.retriable("AI 服务连接超时：" + exception.getMessage(), null);
        } catch (Exception exception) {
            throw AiCallException.notRetriable("AI 服务调用失败：" + exception.getMessage(), null);
        }
        if (rawResponse == null || rawResponse.isBlank()) {
            throw AiCallException.retriable("AI 服务返回为空", null);
        }
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            int promptTokens = root.path("usage").path("prompt_tokens").asInt(0);
            int completionTokens = root.path("usage").path("completion_tokens").asInt(0);
            return new AiCompletionResult(content, promptTokens, completionTokens, rawResponse);
        } catch (Exception exception) {
            throw AiCallException.notRetriable("解析 AI 返回失败：" + exception.getMessage(), null);
        }
    }

    public BigDecimal estimateCost(AiProvider provider, int promptTokens, int completionTokens) {
        if (provider == null || provider.getUnitPrice() == null) {
            return null;
        }
        int totalTokens = promptTokens + completionTokens;
        if (totalTokens <= 0) {
            return BigDecimal.ZERO;
        }
        return provider.getUnitPrice()
                .multiply(BigDecimal.valueOf(totalTokens))
                .divide(BigDecimal.valueOf(1000), 4, java.math.RoundingMode.HALF_UP);
    }

    private String chatCompletionUrl(String apiBaseUrl) {
        String normalized = apiBaseUrl.endsWith("/") ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1) : apiBaseUrl;
        if (normalized.endsWith("/chat/completions")) {
            return normalized;
        }
        return normalized + "/chat/completions";
    }
}
