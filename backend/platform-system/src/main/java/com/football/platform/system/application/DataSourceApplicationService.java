package com.football.platform.system.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.system.domain.ExternalDataSource;
import com.football.platform.system.infrastructure.mapper.ExternalDataSourceMapper;
import com.football.platform.system.interfaces.dto.DataSourceRequest;
import com.football.platform.system.interfaces.dto.DataSourceResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DataSourceApplicationService {

    private final ExternalDataSourceMapper externalDataSourceMapper;
    private final SecretCryptoService secretCryptoService;

    public DataSourceApplicationService(
            ExternalDataSourceMapper externalDataSourceMapper,
            SecretCryptoService secretCryptoService
    ) {
        this.externalDataSourceMapper = externalDataSourceMapper;
        this.secretCryptoService = secretCryptoService;
    }

    public List<DataSourceResponse> list() {
        return externalDataSourceMapper.selectList(new LambdaQueryWrapper<ExternalDataSource>()
                        .orderByAsc(ExternalDataSource::getPriority)
                        .orderByDesc(ExternalDataSource::getUpdatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DataSourceResponse create(DataSourceRequest request) {
        validateSecret(request, true);
        ExternalDataSource dataSource = new ExternalDataSource();
        fill(dataSource, request, true);
        externalDataSourceMapper.insert(dataSource);
        return toResponse(dataSource);
    }

    @Transactional
    public DataSourceResponse update(Long id, DataSourceRequest request) {
        ExternalDataSource dataSource = getRequired(id);
        validateSecret(request, false);
        fill(dataSource, request, false);
        externalDataSourceMapper.updateById(dataSource);
        return toResponse(dataSource);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        ExternalDataSource dataSource = getRequired(id);
        dataSource.setStatus(status);
        externalDataSourceMapper.updateById(dataSource);
    }

    private void fill(ExternalDataSource dataSource, DataSourceRequest request, boolean create) {
        dataSource.setName(request.name());
        dataSource.setSourceType(request.sourceType());
        dataSource.setApiUrl(request.apiUrl());
        if (create || StringUtils.hasText(request.apiKey())) {
            dataSource.setApiKeyEncrypted(secretCryptoService.encrypt(request.apiKey()));
            dataSource.setKeyRotatedAt(LocalDateTime.now());
        }
        dataSource.setAuthType(request.authType());
        dataSource.setRequestMethod(request.requestMethod());
        dataSource.setHeadersJson(request.headersJson());
        dataSource.setParamsJson(request.paramsJson());
        dataSource.setRateLimitPerMinute(request.rateLimitPerMinute());
        dataSource.setPriority(request.priority());
        dataSource.setStatus(request.status());
        dataSource.setRemark(request.remark());
    }

    private void validateSecret(DataSourceRequest request, boolean create) {
        if (!"none".equalsIgnoreCase(request.authType()) && create && !StringUtils.hasText(request.apiKey())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "非免认证数据源 API Key 不能为空");
        }
    }

    private ExternalDataSource getRequired(Long id) {
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(id);
        if (dataSource == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "数据源不存在");
        }
        return dataSource;
    }

    private DataSourceResponse toResponse(ExternalDataSource dataSource) {
        return new DataSourceResponse(
                dataSource.getId(),
                dataSource.getName(),
                dataSource.getSourceType(),
                dataSource.getApiUrl(),
                secretCryptoService.mask(dataSource.getApiKeyEncrypted()),
                dataSource.getKeyRotatedAt(),
                dataSource.getAuthType(),
                dataSource.getRequestMethod(),
                dataSource.getHeadersJson(),
                dataSource.getParamsJson(),
                dataSource.getRateLimitPerMinute(),
                dataSource.getPriority(),
                dataSource.getStatus(),
                dataSource.getRemark(),
                dataSource.getCreatedAt(),
                dataSource.getUpdatedAt()
        );
    }
}
