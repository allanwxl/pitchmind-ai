package com.football.platform.admin.audit;

import com.football.platform.auth.application.AdminPrincipal;
import com.football.platform.common.audit.LogContext;
import com.football.platform.common.trace.TraceContext;
import com.football.platform.system.application.OperationLogApplicationService;
import com.football.platform.system.interfaces.dto.OperationLogRecordRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class OperationAuditAspect {

    private final OperationLogApplicationService operationLogApplicationService;

    public OperationAuditAspect(OperationLogApplicationService operationLogApplicationService) {
        this.operationLogApplicationService = operationLogApplicationService;
    }

    @Around("@annotation(operationAudit)")
    public Object record(ProceedingJoinPoint joinPoint, OperationAudit operationAudit) throws Throwable {
        AdminPrincipal principal = currentPrincipal();
        if (principal != null) {
            LogContext.put(LogContext.USER_ID, principal.getId());
            LogContext.put(LogContext.ROLE, displayName(principal));
        }
        try {
            Object result = joinPoint.proceed();
            writeLog(joinPoint, operationAudit, true, null);
            return result;
        } catch (Throwable throwable) {
            writeLog(joinPoint, operationAudit, false, throwable.getMessage());
            throw throwable;
        } finally {
            LogContext.remove(LogContext.USER_ID);
            LogContext.remove(LogContext.ROLE);
        }
    }

    private void writeLog(
            ProceedingJoinPoint joinPoint,
            OperationAudit operationAudit,
            boolean success,
            String errorMessage
    ) {
        try {
            AdminPrincipal principal = currentPrincipal();
            HttpServletRequest request = currentRequest();
            operationLogApplicationService.record(new OperationLogRecordRequest(
                    principal == null ? null : principal.getId(),
                    principal == null ? null : displayName(principal),
                    operationAudit.module(),
                    operationAudit.action(),
                    operationAudit.targetType(),
                    resolveTargetId(joinPoint.getArgs()),
                    operationAudit.summary(),
                    null,
                    null,
                    request == null ? null : clientIp(request),
                    request == null ? null : request.getHeader("User-Agent"),
                    TraceContext.getTraceId(),
                    success ? 1 : 0,
                    errorMessage
            ));
        } catch (RuntimeException ignored) {
            // Audit logging must not interrupt the business operation.
        }
    }

    private AdminPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AdminPrincipal principal) {
            return principal;
        }
        return null;
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String displayName(AdminPrincipal principal) {
        if (StringUtils.hasText(principal.getNickname())) {
            return principal.getNickname();
        }
        return principal.getUsername();
    }

    private Long resolveTargetId(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Long value) {
                return value;
            }
            if (arg instanceof Integer value) {
                return value.longValue();
            }
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            int commaIndex = forwarded.indexOf(',');
            return commaIndex > 0 ? forwarded.substring(0, commaIndex).trim() : forwarded.trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp;
        }
        return request.getRemoteAddr();
    }
}
