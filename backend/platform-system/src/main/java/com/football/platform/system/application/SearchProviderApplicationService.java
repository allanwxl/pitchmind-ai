package com.football.platform.system.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.SearchProvider;
import com.football.platform.system.infrastructure.mapper.SearchProviderMapper;
import com.football.platform.system.interfaces.dto.SearchProviderRequest;
import com.football.platform.system.interfaces.dto.SearchProviderResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SearchProviderApplicationService {

    private final SearchProviderMapper searchProviderMapper;
    private final SecretCryptoService secretCryptoService;

    public SearchProviderApplicationService(
            SearchProviderMapper searchProviderMapper,
            SecretCryptoService secretCryptoService
    ) {
        this.searchProviderMapper = searchProviderMapper;
        this.secretCryptoService = secretCryptoService;
    }

    public List<SearchProviderResponse> list() {
        return searchProviderMapper.selectList(new LambdaQueryWrapper<SearchProvider>()
                        .orderByAsc(SearchProvider::getPriority)
                        .orderByDesc(SearchProvider::getUpdatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SearchProviderResponse create(SearchProviderRequest request) {
        if (!StringUtils.hasText(request.apiKey())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "API Key 不能为空");
        }
        SearchProvider provider = new SearchProvider();
        fill(provider, request, true);
        searchProviderMapper.insert(provider);
        return toResponse(provider);
    }

    @Transactional
    public SearchProviderResponse update(Long id, SearchProviderRequest request) {
        SearchProvider provider = getRequired(id);
        fill(provider, request, false);
        searchProviderMapper.updateById(provider);
        return toResponse(provider);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SearchProvider provider = getRequired(id);
        provider.setStatus(status);
        searchProviderMapper.updateById(provider);
    }

    private void fill(SearchProvider provider, SearchProviderRequest request, boolean create) {
        provider.setName(request.name());
        provider.setApiUrl(request.apiUrl());
        if (create || StringUtils.hasText(request.apiKey())) {
            provider.setApiKeyEncrypted(secretCryptoService.encrypt(request.apiKey()));
            provider.setKeyRotatedAt(LocalDateTime.now());
        }
        provider.setProviderType(request.providerType());
        provider.setDailyLimit(request.dailyLimit());
        provider.setPriority(request.priority());
        provider.setStatus(request.status());
    }

    private SearchProvider getRequired(Long id) {
        SearchProvider provider = searchProviderMapper.selectById(id);
        if (provider == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "搜索服务商不存在");
        }
        return provider;
    }

    private SearchProviderResponse toResponse(SearchProvider provider) {
        return new SearchProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getApiUrl(),
                secretCryptoService.mask(provider.getApiKeyEncrypted()),
                provider.getKeyRotatedAt(),
                provider.getProviderType(),
                provider.getDailyLimit(),
                provider.getPriority(),
                provider.getStatus(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }
}
