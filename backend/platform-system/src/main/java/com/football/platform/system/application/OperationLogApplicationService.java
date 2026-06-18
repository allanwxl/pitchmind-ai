package com.football.platform.system.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.web.PageResult;
import com.football.platform.system.domain.OperationLog;
import com.football.platform.system.infrastructure.mapper.OperationLogMapper;
import com.football.platform.system.interfaces.dto.OperationLogRecordRequest;
import com.football.platform.system.interfaces.dto.OperationLogResponse;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class OperationLogApplicationService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogApplicationService(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    public PageResult<OperationLogResponse> page(
            long page,
            long pageSize,
            String module,
            String action,
            Long operatorId,
            Integer success,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        Page<OperationLog> result = operationLogMapper.selectPage(
                Page.of(Math.max(page, 1), Math.min(Math.max(pageSize, 1), 100)),
                buildQuery(module, action, operatorId, success, startTime, endTime)
        );
        return PageResult.of(
                result.getRecords().stream().map(this::toResponse).toList(),
                result.getCurrent(),
                result.getSize(),
                result.getTotal()
        );
    }

    public OperationLogResponse get(Long id) {
        OperationLog log = operationLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "操作日志不存在");
        }
        return toResponse(log);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(OperationLogRecordRequest request) {
        OperationLog log = new OperationLog();
        log.setOperatorId(request.operatorId());
        log.setOperatorName(limit(request.operatorName(), 64));
        log.setModule(limit(request.module(), 64));
        log.setAction(limit(request.action(), 64));
        log.setTargetType(limit(request.targetType(), 64));
        log.setTargetId(request.targetId());
        log.setSummary(limit(request.summary(), 255));
        log.setBeforeJson(request.beforeJson());
        log.setAfterJson(request.afterJson());
        log.setIpAddress(limit(request.ipAddress(), 64));
        log.setUserAgent(limit(request.userAgent(), 255));
        log.setTraceId(limit(request.traceId(), 128));
        log.setSuccess(request.success() == null ? 1 : request.success());
        log.setErrorMessage(request.errorMessage());
        operationLogMapper.insert(log);
    }

    private LambdaQueryWrapper<OperationLog> buildQuery(
            String module,
            String action,
            Long operatorId,
            Integer success,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.eq(OperationLog::getModule, module);
        }
        if (StringUtils.hasText(action)) {
            wrapper.eq(OperationLog::getAction, action);
        }
        if (operatorId != null) {
            wrapper.eq(OperationLog::getOperatorId, operatorId);
        }
        if (success != null) {
            wrapper.eq(OperationLog::getSuccess, success);
        }
        if (startTime != null) {
            wrapper.ge(OperationLog::getCreatedAt, startTime);
        }
        if (endTime != null) {
            wrapper.le(OperationLog::getCreatedAt, endTime);
        }
        return wrapper.orderByDesc(OperationLog::getCreatedAt);
    }

    private OperationLogResponse toResponse(OperationLog log) {
        return new OperationLogResponse(
                log.getId(),
                log.getOperatorId(),
                log.getOperatorName(),
                log.getModule(),
                log.getAction(),
                log.getTargetType(),
                log.getTargetId(),
                log.getSummary(),
                log.getBeforeJson(),
                log.getAfterJson(),
                log.getIpAddress(),
                log.getUserAgent(),
                log.getTraceId(),
                log.getSuccess(),
                log.getErrorMessage(),
                log.getCreatedAt()
        );
    }

    private String limit(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
