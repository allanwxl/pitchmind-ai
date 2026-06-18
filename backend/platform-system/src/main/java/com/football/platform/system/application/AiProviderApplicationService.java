package com.football.platform.system.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.AiProvider;
import com.football.platform.system.infrastructure.mapper.AiProviderMapper;
import com.football.platform.system.interfaces.dto.AiProviderRequest;
import com.football.platform.system.interfaces.dto.AiProviderResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AiProviderApplicationService {

    private final AiProviderMapper aiProviderMapper;
    private final SecretCryptoService secretCryptoService;

    public AiProviderApplicationService(AiProviderMapper aiProviderMapper, SecretCryptoService secretCryptoService) {
        this.aiProviderMapper = aiProviderMapper;
        this.secretCryptoService = secretCryptoService;
    }

    public List<AiProviderResponse> list() {
        return aiProviderMapper.selectList(new LambdaQueryWrapper<AiProvider>()
                        .orderByAsc(AiProvider::getPriority)
                        .orderByDesc(AiProvider::getUpdatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AiProviderResponse create(AiProviderRequest request) {
        if (!StringUtils.hasText(request.apiKey())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "API Key 不能为空");
        }
        AiProvider provider = new AiProvider();
        fill(provider, request, true);
        aiProviderMapper.insert(provider);
        return toResponse(provider);
    }

    @Transactional
    public AiProviderResponse update(Long id, AiProviderRequest request) {
        AiProvider provider = getRequired(id);
        fill(provider, request, false);
        aiProviderMapper.updateById(provider);
        return toResponse(provider);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        AiProvider provider = getRequired(id);
        provider.setStatus(status);
        aiProviderMapper.updateById(provider);
    }

    private void fill(AiProvider provider, AiProviderRequest request, boolean create) {
        provider.setName(request.name());
        provider.setApiBaseUrl(request.apiBaseUrl());
        if (create || StringUtils.hasText(request.apiKey())) {
            provider.setApiKeyEncrypted(secretCryptoService.encrypt(request.apiKey()));
            provider.setKeyRotatedAt(LocalDateTime.now());
        }
        provider.setModelName(request.modelName());
        provider.setTemperature(request.temperature());
        provider.setMaxTokens(request.maxTokens());
        provider.setTimeoutSeconds(request.timeoutSeconds());
        provider.setPriority(request.priority());
        provider.setUnitPrice(request.unitPrice());
        provider.setStatus(request.status());
    }

    private AiProvider getRequired(Long id) {
        AiProvider provider = aiProviderMapper.selectById(id);
        if (provider == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "AI 服务商不存在");
        }
        return provider;
    }

    private AiProviderResponse toResponse(AiProvider provider) {
        return new AiProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getApiBaseUrl(),
                secretCryptoService.mask(provider.getApiKeyEncrypted()),
                provider.getKeyRotatedAt(),
                provider.getModelName(),
                provider.getTemperature(),
                provider.getMaxTokens(),
                provider.getTimeoutSeconds(),
                provider.getPriority(),
                provider.getUnitPrice(),
                provider.getStatus(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }
}
