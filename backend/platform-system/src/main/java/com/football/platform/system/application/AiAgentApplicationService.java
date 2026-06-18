package com.football.platform.system.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.AiAgent;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.infrastructure.mapper.AiAgentMapper;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import com.football.platform.system.interfaces.dto.AiAgentRequest;
import com.football.platform.system.interfaces.dto.AiAgentResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiAgentApplicationService {

    private final AiAgentMapper aiAgentMapper;
    private final AiProviderMapper aiProviderMapper;

    public AiAgentApplicationService(AiAgentMapper aiAgentMapper, AiProviderMapper aiProviderMapper) {
        this.aiAgentMapper = aiAgentMapper;
        this.aiProviderMapper = aiProviderMapper;
    }

    public List<AiAgentResponse> list() {
        return aiAgentMapper.selectList(new LambdaQueryWrapper<AiAgent>()
                        .orderByAsc(AiAgent::getSortOrder)
                        .orderByDesc(AiAgent::getUpdatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AiAgentResponse create(AiAgentRequest request) {
        ensureProviderExists(request.providerId());
        AiAgent agent = new AiAgent();
        fill(agent, request);
        aiAgentMapper.insert(agent);
        return toResponse(agent);
    }

    @Transactional
    public AiAgentResponse update(Long id, AiAgentRequest request) {
        ensureProviderExists(request.providerId());
        AiAgent agent = getRequired(id);
        fill(agent, request);
        aiAgentMapper.updateById(agent);
        return toResponse(agent);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        AiAgent agent = getRequired(id);
        agent.setStatus(status);
        aiAgentMapper.updateById(agent);
    }

    private void fill(AiAgent agent, AiAgentRequest request) {
        agent.setName(request.name());
        agent.setProviderId(request.providerId());
        agent.setSystemPrompt(request.systemPrompt());
        agent.setUserPromptTemplate(request.userPromptTemplate());
        agent.setOutputFormat(request.outputFormat());
        agent.setSortOrder(request.sortOrder());
        agent.setStatus(request.status());
    }

    private void ensureProviderExists(Long providerId) {
        AiProvider provider = aiProviderMapper.selectById(providerId);
        if (provider == null) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "绑定的 AI 服务商不存在");
        }
    }

    private AiAgent getRequired(Long id) {
        AiAgent agent = aiAgentMapper.selectById(id);
        if (agent == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "智能体不存在");
        }
        return agent;
    }

    private AiAgentResponse toResponse(AiAgent agent) {
        return new AiAgentResponse(
                agent.getId(),
                agent.getName(),
                agent.getProviderId(),
                agent.getSystemPrompt(),
                agent.getUserPromptTemplate(),
                agent.getOutputFormat(),
                agent.getSortOrder(),
                agent.getStatus(),
                agent.getCreatedAt(),
                agent.getUpdatedAt()
        );
    }
}

