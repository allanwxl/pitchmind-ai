package com.football.platform.ai.application;

public record AiAgentRunResult(
        Long agentId,
        String agentName,
        String content,
        int promptTokens,
        int completionTokens,
        long latencyMs
) {
}

