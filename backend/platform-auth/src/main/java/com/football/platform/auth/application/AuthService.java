package com.football.platform.auth.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.auth.domain.AdminUser;
import com.football.platform.auth.domain.AuthErrorCode;
import com.football.platform.auth.infrastructure.mapper.AdminUserMapper;
import com.football.platform.auth.interfaces.dto.AdminProfileResponse;
import com.football.platform.auth.interfaces.dto.LoginRequest;
import com.football.platform.auth.interfaces.dto.LoginResponse;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.trace.TraceContext;
import com.football.platform.system.application.OperationLogApplicationService;
import com.football.platform.system.interfaces.dto.OperationLogRecordRequest;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuthService {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final OperationLogApplicationService operationLogApplicationService;

    public AuthService(
            AdminUserMapper adminUserMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            OperationLogApplicationService operationLogApplicationService
    ) {
        this.adminUserMapper = adminUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.operationLogApplicationService = operationLogApplicationService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        AdminUser adminUser = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, request.username())
                .last("LIMIT 1"));
        if (adminUser == null || !passwordEncoder.matches(request.password(), adminUser.getPasswordHash())) {
            safeRecordLogin(null, request.username(), false, "用户名或密码错误");
            throw new BusinessException(AuthErrorCode.INVALID_CREDENTIALS);
        }
        if (!adminUser.isEnabled()) {
            safeRecordLogin(adminUser.getId(), adminUser.getUsername(), false, "管理员已停用");
            throw new BusinessException(AuthErrorCode.ADMIN_DISABLED);
        }

        adminUser.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(adminUser);

        AdminPrincipal principal = toPrincipal(adminUser);
        String token = jwtTokenService.generateAdminToken(principal);
        safeRecordLogin(principal.getId(), principal.getUsername(), true, null);
        return new LoginResponse(
                token,
                "Bearer",
                jwtTokenService.getExpirationSeconds(),
                toProfile(principal)
        );
    }

    public AdminProfileResponse getProfile(AdminPrincipal principal) {
        return toProfile(principal);
    }

    private AdminPrincipal toPrincipal(AdminUser adminUser) {
        return new AdminPrincipal(
                adminUser.getId(),
                adminUser.getUsername(),
                adminUser.getNickname(),
                adminUser.isEnabled()
        );
    }

    private AdminProfileResponse toProfile(AdminPrincipal principal) {
        return new AdminProfileResponse(principal.getId(), principal.getUsername(), principal.getNickname());
    }

    private void safeRecordLogin(Long operatorId, String operatorName, boolean success, String errorMessage) {
        try {
            HttpServletRequest request = currentRequest();
            operationLogApplicationService.record(new OperationLogRecordRequest(
                    operatorId,
                    operatorName,
                    "auth",
                    success ? "login_success" : "login_failed",
                    "admin_user",
                    operatorId,
                    success ? "管理员登录成功" : "管理员登录失败",
                    null,
                    null,
                    request == null ? null : clientIp(request),
                    request == null ? null : request.getHeader("User-Agent"),
                    TraceContext.getTraceId(),
                    success ? 1 : 0,
                    errorMessage
            ));
        } catch (RuntimeException ignored) {
            // Audit logging must not interrupt login.
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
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
