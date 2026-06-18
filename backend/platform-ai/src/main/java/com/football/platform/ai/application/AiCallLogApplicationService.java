package com.football.platform.ai.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.football.platform.ai.domain.AiCallLog;
import com.football.platform.ai.infrastructure.mapper.AiCallLogMapper;
import com.football.platform.ai.interfaces.dto.AiCallLogResponse;
import com.football.platform.ai.interfaces.dto.AiCallLogSummaryResponse;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.PageResult;
import com.football.platform.system.domain.AiAgent;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.infrastructure.mapper.AiAgentMapper;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class AiCallLogApplicationService {

    private final AiCallLogMapper aiCallLogMapper;
    private final AiProviderMapper aiProviderMapper;
    private final AiAgentMapper aiAgentMapper;

    public AiCallLogApplicationService(
            AiCallLogMapper aiCallLogMapper,
            AiProviderMapper aiProviderMapper,
            AiAgentMapper aiAgentMapper
    ) {
        this.aiCallLogMapper = aiCallLogMapper;
        this.aiProviderMapper = aiProviderMapper;
        this.aiAgentMapper = aiAgentMapper;
    }

    public PageResult<AiCallLogResponse> page(
            long page,
            long pageSize,
            Long providerId,
            Long agentId,
            Long matchId,
            Integer success,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        Page<AiCallLog> result = aiCallLogMapper.selectPage(
                Page.of(Math.max(page, 1), Math.min(Math.max(pageSize, 1), 100)),
                buildQuery(providerId, agentId, matchId, success, startTime, endTime)
        );
        Map<Long, AiProvider> providers = loadProviders(result);
        Map<Long, AiAgent> agents = loadAgents(result);
        return PageResult.of(
                result.getRecords().stream().map(log -> toResponse(log, providers, agents)).toList(),
                result.getCurrent(),
                result.getSize(),
                result.getTotal()
        );
    }

    public AiCallLogResponse get(Long id) {
        AiCallLog log = aiCallLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "AI 调用日志不存在");
        }
        AiProvider provider = log.getProviderId() == null ? null : aiProviderMapper.selectById(log.getProviderId());
        AiAgent agent = log.getAgentId() == null ? null : aiAgentMapper.selectById(log.getAgentId());
        return toResponse(
                log,
                provider == null ? Collections.emptyMap() : Map.of(provider.getId(), provider),
                agent == null ? Collections.emptyMap() : Map.of(agent.getId(), agent)
        );
    }

    public AiCallLogSummaryResponse summary(
            Long providerId,
            Long agentId,
            Long matchId,
            Integer success,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        var logs = aiCallLogMapper.selectList(buildQuery(providerId, agentId, matchId, success, startTime, endTime));
        long totalCalls = logs.size();
        long successCalls = logs.stream().filter(log -> Integer.valueOf(1).equals(log.getSuccess())).count();
        long failedCalls = totalCalls - successCalls;
        long promptTokens = logs.stream().mapToLong(log -> value(log.getPromptTokens())).sum();
        long completionTokens = logs.stream().mapToLong(log -> value(log.getCompletionTokens())).sum();
        long averageLatencyMs = totalCalls == 0 ? 0 : Math.round(logs.stream().mapToLong(log -> value(log.getLatencyMs())).average().orElse(0));
        double successRate = totalCalls == 0 ? 0 : Math.round((successCalls * 10000.0 / totalCalls)) / 100.0;
        BigDecimal totalCost = logs.stream()
                .map(AiCallLog::getEstimatedCost)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<AiCallLogSummaryResponse.ProviderCostBreakdown> breakdown = providerBreakdown(logs);
        return new AiCallLogSummaryResponse(
                totalCalls,
                successCalls,
                failedCalls,
                successRate,
                promptTokens + completionTokens,
                promptTokens,
                completionTokens,
                averageLatencyMs,
                totalCost,
                breakdown
        );
    }

    private List<AiCallLogSummaryResponse.ProviderCostBreakdown> providerBreakdown(List<AiCallLog> logs) {
        Map<Long, List<AiCallLog>> grouped = logs.stream()
                .filter(log -> log.getProviderId() != null)
                .collect(Collectors.groupingBy(AiCallLog::getProviderId));
        if (grouped.isEmpty()) {
            return List.of();
        }
        Map<Long, AiProvider> providers = aiProviderMapper.selectBatchIds(grouped.keySet()).stream()
                .collect(Collectors.toMap(AiProvider::getId, Function.identity()));
        return grouped.entrySet().stream()
                .map(entry -> {
                    AiProvider provider = providers.get(entry.getKey());
                    List<AiCallLog> list = entry.getValue();
                    long calls = list.size();
                    long totalTokens = list.stream().mapToLong(log -> value(log.getPromptTokens()) + value(log.getCompletionTokens())).sum();
                    BigDecimal cost = list.stream()
                            .map(AiCallLog::getEstimatedCost)
                            .filter(c -> c != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new AiCallLogSummaryResponse.ProviderCostBreakdown(
                            entry.getKey(),
                            provider == null ? null : provider.getName(),
                            calls,
                            totalTokens,
                            cost
                    );
                })
                .sorted((a, b) -> Long.compare(b.calls(), a.calls()))
                .toList();
    }

    private LambdaQueryWrapper<AiCallLog> buildQuery(
            Long providerId,
            Long agentId,
            Long matchId,
            Integer success,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        LambdaQueryWrapper<AiCallLog> wrapper = new LambdaQueryWrapper<>();
        if (providerId != null) {
            wrapper.eq(AiCallLog::getProviderId, providerId);
        }
        if (agentId != null) {
            wrapper.eq(AiCallLog::getAgentId, agentId);
        }
        if (matchId != null) {
            wrapper.eq(AiCallLog::getMatchId, matchId);
        }
        if (success != null) {
            wrapper.eq(AiCallLog::getSuccess, success);
        }
        if (startTime != null) {
            wrapper.ge(AiCallLog::getCreatedAt, startTime);
        }
        if (endTime != null) {
            wrapper.le(AiCallLog::getCreatedAt, endTime);
        }
        return wrapper.orderByDesc(AiCallLog::getCreatedAt);
    }

    private Map<Long, AiProvider> loadProviders(Page<AiCallLog> result) {
        var ids = result.getRecords().stream()
                .map(AiCallLog::getProviderId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return aiProviderMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(AiProvider::getId, Function.identity()));
    }

    private Map<Long, AiAgent> loadAgents(Page<AiCallLog> result) {
        var ids = result.getRecords().stream()
                .map(AiCallLog::getAgentId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return aiAgentMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(AiAgent::getId, Function.identity()));
    }

    private AiCallLogResponse toResponse(AiCallLog log, Map<Long, AiProvider> providers, Map<Long, AiAgent> agents) {
        AiProvider provider = providers.get(log.getProviderId());
        AiAgent agent = agents.get(log.getAgentId());
        int promptTokens = value(log.getPromptTokens());
        int completionTokens = value(log.getCompletionTokens());
        return new AiCallLogResponse(
                log.getId(),
                log.getProviderId(),
                provider == null ? null : provider.getName(),
                log.getModelName(),
                log.getAgentId(),
                agent == null ? null : agent.getName(),
                log.getMatchId(),
                log.getRequestId(),
                log.getPromptTokens(),
                log.getCompletionTokens(),
                promptTokens + completionTokens,
                log.getUnitPrice(),
                log.getEstimatedCost(),
                log.getRetryCount(),
                log.getRetriable(),
                log.getLatencyMs(),
                log.getSuccess(),
                log.getErrorMessage(),
                log.getCreatedAt()
        );
    }

    private int value(Integer value) {
        return value == null ? 0 : value;
    }
}
