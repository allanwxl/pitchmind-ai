package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.auth.application.RbacApplicationService;
import com.football.platform.auth.interfaces.dto.RbacPermissionResponse;
import com.football.platform.auth.interfaces.dto.RbacRoleRequest;
import com.football.platform.auth.interfaces.dto.RbacRoleResponse;
import com.football.platform.auth.interfaces.dto.RbacUserRequest;
import com.football.platform.auth.interfaces.dto.RbacUserResponse;
import com.football.platform.common.web.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/rbac")
public class RbacAdminController {

    private final RbacApplicationService rbacApplicationService;

    public RbacAdminController(RbacApplicationService rbacApplicationService) {
        this.rbacApplicationService = rbacApplicationService;
    }

    @GetMapping("/users")
    public ApiResponse<List<RbacUserResponse>> users() {
        return ApiResponse.ok(rbacApplicationService.users());
    }

    @PostMapping("/users")
    @OperationAudit(module = "rbac", action = "create_user", targetType = "admin_user", summary = "新增管理员")
    public ApiResponse<RbacUserResponse> createUser(@Valid @RequestBody RbacUserRequest request) {
        return ApiResponse.ok(rbacApplicationService.createUser(request));
    }

    @PutMapping("/users/{id}")
    @OperationAudit(module = "rbac", action = "update_user", targetType = "admin_user", summary = "修改管理员")
    public ApiResponse<RbacUserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody RbacUserRequest request) {
        return ApiResponse.ok(rbacApplicationService.updateUser(id, request));
    }

    @GetMapping("/roles")
    public ApiResponse<List<RbacRoleResponse>> roles() {
        return ApiResponse.ok(rbacApplicationService.roles());
    }

    @PostMapping("/roles")
    @OperationAudit(module = "rbac", action = "create_role", targetType = "admin_role", summary = "新增角色")
    public ApiResponse<RbacRoleResponse> createRole(@Valid @RequestBody RbacRoleRequest request) {
        return ApiResponse.ok(rbacApplicationService.createRole(request));
    }

    @PutMapping("/roles/{id}")
    @OperationAudit(module = "rbac", action = "update_role", targetType = "admin_role", summary = "修改角色和权限")
    public ApiResponse<RbacRoleResponse> updateRole(@PathVariable Long id, @Valid @RequestBody RbacRoleRequest request) {
        return ApiResponse.ok(rbacApplicationService.updateRole(id, request));
    }

    @GetMapping("/permissions")
    public ApiResponse<List<RbacPermissionResponse>> permissions() {
        return ApiResponse.ok(rbacApplicationService.permissions());
    }
}
