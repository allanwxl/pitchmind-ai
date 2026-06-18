package com.football.platform.ai.application;

import java.util.List;

public record AiWorkflowResult(
        List<AiAgentRunResult> agentResults,
        String mergedContent,
        int promptTokens,
        int completionTokens
) {
}

