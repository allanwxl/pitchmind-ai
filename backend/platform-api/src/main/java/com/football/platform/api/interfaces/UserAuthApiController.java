package com.football.platform.api.interfaces;

import com.football.platform.auth.application.UserPrincipal;
import com.football.platform.auth.application.UserService;
import com.football.platform.auth.interfaces.dto.LoginResponse;
import com.football.platform.auth.interfaces.dto.RegisterRequest;
import com.football.platform.auth.interfaces.dto.UserLoginRequest;
import com.football.platform.auth.interfaces.dto.UserProfileResponse;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class UserAuthApiController {

    private final UserService userService;

    public UserAuthApiController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<LoginResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(userService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse<UserProfileResponse>> login(@Valid @RequestBody UserLoginRequest request) {
        return ApiResponse.ok(userService.login(request.username(), request.password()));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me() {
        UserPrincipal principal = currentPrincipal();
        if (principal == null) {
            throw new BusinessException(1005, "用户未登录");
        }
        return ApiResponse.ok(userService.profile(principal.getId()));
    }

    private UserPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return principal;
        }
        return null;
    }
}