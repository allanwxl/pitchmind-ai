package com.football.platform.auth.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.auth.domain.AppMembership;
import com.football.platform.auth.domain.AppUser;
import com.football.platform.auth.domain.AppUserFavorite;
import com.football.platform.auth.infrastructure.mapper.AppMembershipMapper;
import com.football.platform.auth.infrastructure.mapper.AppUserFavoriteMapper;
import com.football.platform.auth.infrastructure.mapper.AppUserMapper;
import com.football.platform.auth.interfaces.dto.LoginResponse;
import com.football.platform.auth.interfaces.dto.RegisterRequest;
import com.football.platform.auth.interfaces.dto.UserProfileResponse;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.trace.TraceContext;
import com.football.platform.system.application.OperationLogApplicationService;
import com.football.platform.system.interfaces.dto.OperationLogRecordRequest;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class UserService {

    private final AppUserMapper appUserMapper;
    private final AppMembershipMapper appMembershipMapper;
    private final AppUserFavoriteMapper appUserFavoriteMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final OperationLogApplicationService operationLogApplicationService;

    public UserService(
            AppUserMapper appUserMapper,
            AppMembershipMapper appMembershipMapper,
            AppUserFavoriteMapper appUserFavoriteMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            OperationLogApplicationService operationLogApplicationService
    ) {
        this.appUserMapper = appUserMapper;
        this.appMembershipMapper = appMembershipMapper;
        this.appUserFavoriteMapper = appUserFavoriteMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.operationLogApplicationService = operationLogApplicationService;
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        validateRegistration(request);
        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setNickname(request.nickname() == null || request.nickname().isBlank()
                ? (request.username() != null ? request.username() : request.phone())
                : request.nickname());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(1);
        appUserMapper.insert(user);
        grantDefaultMembership(user.getId());
        return doLogin(user, true);
    }

    public LoginResponse login(String username, String password) {
        AppUser user = findByIdentifier(username);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            safeRecordLogin(null, username, false, "用户名或密码错误");
            throw AuthErrors.invalidCredentials();
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            safeRecordLogin(user.getId(), user.getUsername(), false, "用户已停用");
            throw AuthErrors.userDisabled();
        }
        return doLogin(user, false);
    }

    public UserProfileResponse profile(Long userId) {
        AppUser user = getRequired(userId);
        return toProfile(user);
    }

    @Transactional
    public void favorite(Long userId, Long matchId) {
        if (matchId == null) {
            throw new BusinessException(1006, "比赛 ID 不能为空");
        }
        AppUserFavorite existing = appUserFavoriteMapper.selectOne(new LambdaQueryWrapper<AppUserFavorite>()
                .eq(AppUserFavorite::getUserId, userId)
                .eq(AppUserFavorite::getMatchId, matchId));
        if (existing != null) {
            return;
        }
        AppUserFavorite favorite = new AppUserFavorite();
        favorite.setUserId(userId);
        favorite.setMatchId(matchId);
        appUserFavoriteMapper.insert(favorite);
    }

    @Transactional
    public void unfavorite(Long userId, Long matchId) {
        appUserFavoriteMapper.delete(new LambdaQueryWrapper<AppUserFavorite>()
                .eq(AppUserFavorite::getUserId, userId)
                .eq(AppUserFavorite::getMatchId, matchId));
    }

    public List<AppUserFavorite> listFavorites(Long userId) {
        return appUserFavoriteMapper.selectList(new LambdaQueryWrapper<AppUserFavorite>()
                .eq(AppUserFavorite::getUserId, userId)
                .orderByDesc(AppUserFavorite::getCreatedAt));
    }

    public boolean isFavorited(Long userId, Long matchId) {
        if (userId == null || matchId == null) {
            return false;
        }
        Long count = appUserFavoriteMapper.selectCount(new LambdaQueryWrapper<AppUserFavorite>()
                .eq(AppUserFavorite::getUserId, userId)
                .eq(AppUserFavorite::getMatchId, matchId));
        return count != null && count > 0;
    }

    public String currentLevel(Long userId) {
        if (userId == null) {
            return MembershipLevel.FREE;
        }
        AppMembership latest = appMembershipMapper.selectOne(new LambdaQueryWrapper<AppMembership>()
                .eq(AppMembership::getUserId, userId)
                .orderByDesc(AppMembership::getStartAt)
                .last("LIMIT 1"));
        if (latest == null) {
            return MembershipLevel.FREE;
        }
        if (latest.getExpireAt() != null && latest.getExpireAt().isBefore(LocalDateTime.now())) {
            return MembershipLevel.FREE;
        }
        return latest.getLevel() == null ? MembershipLevel.FREE : latest.getLevel();
    }

    public boolean hasAccess(Long userId, String requiredLevel) {
        return MembershipLevel.rank(currentLevel(userId)) >= MembershipLevel.rank(requiredLevel);
    }

    @Transactional
    public void grantDefaultMembership(Long userId) {
        AppMembership membership = new AppMembership();
        membership.setUserId(userId);
        membership.setLevel(MembershipLevel.FREE);
        membership.setStartAt(LocalDateTime.now());
        membership.setSource("manual");
        membership.setRemark("默认会员等级");
        appMembershipMapper.insert(membership);
    }

    private void validateRegistration(RegisterRequest request) {
        if (!StringUtils.hasText(request.password()) || request.password().length() < 6) {
            throw new BusinessException(1007, "密码长度至少 6 位");
        }
        boolean hasIdentifier = StringUtils.hasText(request.username())
                || StringUtils.hasText(request.email())
                || StringUtils.hasText(request.phone());
        if (!hasIdentifier) {
            throw new BusinessException(1008, "用户名、邮箱、手机号至少填写一项");
        }
        if (StringUtils.hasText(request.username())) {
            Long exists = appUserMapper.selectCount(new LambdaQueryWrapper<AppUser>()
                    .eq(AppUser::getUsername, request.username()));
            if (exists != null && exists > 0) {
                throw AuthErrors.usernameTaken();
            }
        }
        if (StringUtils.hasText(request.email())) {
            Long exists = appUserMapper.selectCount(new LambdaQueryWrapper<AppUser>()
                    .eq(AppUser::getEmail, request.email()));
            if (exists != null && exists > 0) {
                throw AuthErrors.emailTaken();
            }
        }
        if (StringUtils.hasText(request.phone())) {
            Long exists = appUserMapper.selectCount(new LambdaQueryWrapper<AppUser>()
                    .eq(AppUser::getPhone, request.phone()));
            if (exists != null && exists > 0) {
                throw AuthErrors.phoneTaken();
            }
        }
    }

    private AppUser findByIdentifier(String identifier) {
        if (!StringUtils.hasText(identifier)) {
            return null;
        }
        return appUserMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .nested(w -> w.eq(AppUser::getUsername, identifier)
                        .or().eq(AppUser::getEmail, identifier)
                        .or().eq(AppUser::getPhone, identifier))
                .last("LIMIT 1"));
    }

    private AppUser getRequired(Long id) {
        AppUser user = appUserMapper.selectById(id);
        if (user == null) {
            throw AuthErrors.userNotFound();
        }
        return user;
    }

    private LoginResponse doLogin(AppUser user, boolean registered) {
        user.setLastLoginAt(LocalDateTime.now());
        user.setLastLoginIp(clientIp(currentRequest()));
        appUserMapper.updateById(user);
        String token = jwtTokenService.generateUserToken(user.getId(), user.getUsername(), user.getNickname());
        safeRecordLogin(user.getId(), user.getUsername(), true, registered ? "注册并登录" : "登录成功");
        return new LoginResponse(token, "Bearer", jwtTokenService.getExpirationSeconds(), toProfile(user));
    }

    private UserProfileResponse toProfile(AppUser user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getNickname(),
                user.getAvatarUrl(),
                currentLevel(user.getId()),
                user.getLastLoginAt()
        );
    }

    private void safeRecordLogin(Long userId, String username, boolean success, String message) {
        try {
            HttpServletRequest request = currentRequest();
            operationLogApplicationService.record(new OperationLogRecordRequest(
                    userId,
                    username,
                    "auth",
                    success ? "user_login_success" : "user_login_failed",
                    "app_user",
                    userId,
                    message,
                    null,
                    null,
                    request == null ? null : clientIp(request),
                    request == null ? null : request.getHeader("User-Agent"),
                    TraceContext.getTraceId(),
                    success ? 1 : 0,
                    success ? null : message
            ));
        } catch (RuntimeException ignored) {
            // ignore
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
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