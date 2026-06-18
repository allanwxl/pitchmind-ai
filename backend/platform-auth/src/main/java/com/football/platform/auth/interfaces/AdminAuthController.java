package com.football.platform.auth.interfaces;

import com.football.platform.auth.application.AdminPrincipal;
import com.football.platform.auth.application.AuthService;
import com.football.platform.auth.application.RbacApplicationService;
import com.football.platform.auth.interfaces.dto.AdminProfileResponse;
import com.football.platform.auth.interfaces.dto.AuthMenuResponse;
import com.football.platform.auth.interfaces.dto.LoginRequest;
import com.football.platform.auth.interfaces.dto.LoginResponse;
import com.football.platform.common.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {

    private final AuthService authService;
    private final RbacApplicationService rbacApplicationService;

    public AdminAuthController(AuthService authService, RbacApplicationService rbacApplicationService) {
        this.authService = authService;
        this.rbacApplicationService = rbacApplicationService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/profile")
    public ApiResponse<AdminProfileResponse> profile(@AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.ok(authService.getProfile(principal));
    }

    @GetMapping("/menus")
    public ApiResponse<AuthMenuResponse> menus(@AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.ok(rbacApplicationService.menus(principal.getId()));
    }
}
