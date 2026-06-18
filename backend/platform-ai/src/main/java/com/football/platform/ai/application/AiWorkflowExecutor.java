package com.football.platform.ai.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.ai.application.error.AiCallException;
import com.football.platform.ai.application.prompt.PromptTemplateEngine;
import com.football.platform.ai.application.router.AiProviderRouter;
import com.football.platform.ai.domain.AiCallLog;
import com.football.platform.ai.infrastructure.mapper.AiCallLogMapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.AiAgent;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.infrastructure.mapper.AiAgentMapper;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AiWorkflowExecutor {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiWorkflowExecutor.class);
    private static final int MAX_BACKOFF_MS = 9_000;

    private final AiAgentMapper aiAgentMapper;
    private final AiProviderMapper aiProviderMapper;
    private final AiCallLogMapper aiCallLogMapper;
    private final OpenAiCompatibleClient openAiCompatibleClient;
    private final AiProviderRouter providerRouter;
    private final PromptTemplateEngine promptTemplateEngine;

    public AiWorkflowExecutor(
            AiAgentMapper aiAgentMapper,
            AiProviderMapper aiProviderMapper,
            AiCallLogMapper aiCallLogMapper,
            OpenAiCompatibleClient openAiCompatibleClient,
            AiProviderRouter providerRouter,
            PromptTemplateEngine promptTemplateEngine
    ) {
        this.aiAgentMapper = aiAgentMapper;
        this.aiProviderMapper = aiProviderMapper;
        this.aiCallLogMapper = aiCallLogMapper;
        this.openAiCompatibleClient = openAiCompatibleClient;
        this.providerRouter = providerRouter;
        this.promptTemplateEngine = promptTemplateEngine;
    }

    @Transactional
    public AiWorkflowResult execute(Long matchId, List<Long> requestedAgentIds, String matchContext) {
        List<AiAgent> agents = loadAgents(requestedAgentIds);
        if (agents.isEmpty()) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "没有可用的智能体");
        }

        List<AiAgentRunResult> results = new ArrayList<>();
        String previousResults = "";
        int promptTokens = 0;
        int completionTokens = 0;

        for (AiAgent agent : agents) {
            AiProvider preferred = loadProvider(agent.getProviderId());
            String systemPrompt = resolveSystemPrompt(agent);
            String userPrompt = renderUserPrompt(agent, matchId, matchContext, previousResults);
            AiCompletionResult completion = callWithRetry(agent, preferred, systemPrompt, userPrompt, matchId);
            AiAgentRunResult runResult = new AiAgentRunResult(
                    agent.getId(),
                    agent.getName(),
                    completion.content(),
                    completion.promptTokens(),
                    completion.completionTokens(),
                    completion.latencyMs()
            );
            results.add(runResult);
            promptTokens += completion.promptTokens();
            completionTokens += completion.completionTokens();
            previousResults = appendResult(previousResults, runResult);
        }

        return new AiWorkflowResult(results, previousResults, promptTokens, completionTokens);
    }

    private AiCompletionResult callWithRetry(
            AiAgent agent,
            AiProvider preferred,
            String systemPrompt,
            String userPrompt,
            Long matchId
    ) {
        AiProvider current = preferred;
        int retryCount = 0;
        AiCallException lastError = null;
        for (int attempt = 0; attempt <= 2; attempt++) {
            String requestId = UUID.randomUUID().toString().replace("-", "");
            Instant start = Instant.now();
            try {
                AiCompletionResult completion = openAiCompatibleClient.complete(current, systemPrompt, userPrompt);
                long latency = Duration.between(start, Instant.now()).toMillis();
                BigDecimal cost = openAiCompatibleClient.estimateCost(current, completion.promptTokens(), completion.completionTokens());
                logCall(current, agent, matchId, requestId, completion, latency, retryCount, cost, null);
                return new AiCompletionResult(
                        completion.content(),
                        completion.promptTokens(),
                        completion.completionTokens(),
                        latency,
                        current.getId()
                );
            } catch (AiCallException exception) {
                long latency = Duration.between(start, Instant.now()).toMillis();
                lastError = exception;
                logCall(current, agent, matchId, requestId, null, latency, retryCount, null, exception.getMessage());
                if (!exception.isRetriable()) {
                    throw new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR, exception.getMessage());
                }
                AiProvider fallback = providerRouter.selectFallback(current);
                if (fallback == null) {
                    if (attempt >= 2) {
                        break;
                    }
                    sleepBackoff(attempt);
                    retryCount++;
                    continue;
                }
                current = fallback;
                retryCount++;
                sleepBackoff(attempt);
            } catch (Exception exception) {
                long latency = Duration.between(start, Instant.now()).toMillis();
                logCall(current, agent, matchId, requestId, null, latency, retryCount, null, exception.getMessage());
                throw new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR, "AI 调用异常：" + exception.getMessage());
            }
        }
        String message = lastError == null ? "AI 调用失败" : lastError.getMessage();
        throw new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR, message);
    }

    private List<AiAgent> loadAgents(List<Long> requestedAgentIds) {
        LambdaQueryWrapper<AiAgent> wrapper = new LambdaQueryWrapper<AiAgent>()
                .eq(AiAgent::getStatus, 1)
                .orderByAsc(AiAgent::getSortOrder)
                .orderByAsc(AiAgent::getId);
        if (requestedAgentIds != null && !requestedAgentIds.isEmpty()) {
            Set<Long> ids = new HashSet<>(requestedAgentIds);
            wrapper.in(AiAgent::getId, ids);
        }
        return aiAgentMapper.selectList(wrapper);
    }

    private AiProvider loadProvider(Long providerId) {
        AiProvider provider = aiProviderMapper.selectById(providerId);
        if (provider == null) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "智能体未绑定 AI 服务商");
        }
        return provider;
    }

    private String resolveSystemPrompt(AiAgent agent) {
        String fromTemplate = promptTemplateEngine.selectDefaultPrompt("system", "match_report");
        if (StringUtils.hasText(fromTemplate)) {
            return promptTemplateEngine.render(fromTemplate, Map.of("agentName", agent.getName()));
        }
        return agent.getSystemPrompt();
    }

    private String renderUserPrompt(AiAgent agent, Long matchId, String matchContext, String previousResults) {
        String fromTemplate = promptTemplateEngine.selectDefaultPrompt("prompt", "match_report");
        String template = fromTemplate == null ? agent.getUserPromptTemplate() : fromTemplate;
        String rendered = promptTemplateEngine.render(template, Map.of(
                "match_id", matchId == null ? "" : matchId,
                "context", matchContext == null ? "" : matchContext,
                "previous_results", previousResults == null ? "" : previousResults,
                "agentName", agent.getName() == null ? "" : agent.getName()
        ));
        if (!StringUtils.hasText(rendered) || rendered.equals(template)) {
            return template + "\n\n比赛上下文：\n" + matchContext + "\n\n前序智能体结论：\n" + previousResults;
        }
        return rendered;
    }

    private String appendResult(String previousResults, AiAgentRunResult runResult) {
        return previousResults
                + "\n\n## "
                + runResult.agentName()
                + "\n"
                + runResult.content();
    }

    private void logCall(
            AiProvider provider,
            AiAgent agent,
            Long matchId,
            String requestId,
            AiCompletionResult completion,
            long latencyMs,
            int retryCount,
            BigDecimal cost,
            String errorMessage
    ) {
        AiCallLog log = new AiCallLog();
        log.setProviderId(provider == null ? null : provider.getId());
        log.setModelName(provider == null ? null : provider.getModelName());
        log.setAgentId(agent == null ? null : agent.getId());
        log.setMatchId(matchId);
        log.setRequestId(requestId);
        log.setPromptTokens(completion == null ? 0 : completion.promptTokens());
        log.setCompletionTokens(completion == null ? 0 : completion.completionTokens());
        log.setUnitPrice(provider == null ? null : provider.getUnitPrice());
        log.setEstimatedCost(cost);
        log.setRetryCount(retryCount);
        log.setRetriable(errorMessage == null ? null : 1);
        log.setLatencyMs((int) Math.min(latencyMs, Integer.MAX_VALUE));
        log.setSuccess(errorMessage == null ? 1 : 0);
        log.setErrorMessage(errorMessage);
        aiCallLogMapper.insert(log);
    }

    private void sleepBackoff(int attempt) {
        long delay = (long) Math.min(MAX_BACKOFF_MS, 1_000L * Math.pow(3, attempt));
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
