package com.football.platform.ai.application;

public record AiCompletionResult(
        String content,
        int promptTokens,
        int completionTokens,
        long latencyMs,
        Long providerId
) {
    public AiCompletionResult(String content, int promptTokens, int completionTokens, String rawResponse) {
        this(content, promptTokens, completionTokens, 0L, null);
    }
}
