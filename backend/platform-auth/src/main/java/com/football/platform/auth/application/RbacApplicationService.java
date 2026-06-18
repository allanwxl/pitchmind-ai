package com.football.platform.auth.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.auth.domain.AdminPermission;
import com.football.platform.auth.domain.AdminRole;
import com.football.platform.auth.domain.AdminRolePermission;
import com.football.platform.auth.domain.AdminUser;
import com.football.platform.auth.domain.AdminUserRole;
import com.football.platform.auth.infrastructure.mapper.AdminPermissionMapper;
import com.football.platform.auth.infrastructure.mapper.AdminRoleMapper;
import com.football.platform.auth.infrastructure.mapper.AdminRolePermissionMapper;
import com.football.platform.auth.infrastructure.mapper.AdminUserMapper;
import com.football.platform.auth.infrastructure.mapper.AdminUserRoleMapper;
import com.football.platform.auth.interfaces.dto.AuthMenuResponse;
import com.football.platform.auth.interfaces.dto.RbacPermissionResponse;
import com.football.platform.auth.interfaces.dto.RbacRoleRequest;
import com.football.platform.auth.interfaces.dto.RbacRoleResponse;
import com.football.platform.auth.interfaces.dto.RbacUserRequest;
import com.football.platform.auth.interfaces.dto.RbacUserResponse;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.util.AntPathMatcher;

@Service
public class RbacApplicationService implements AdminPermissionChecker {

    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;
    private final AdminPermissionMapper adminPermissionMapper;
    private final AdminUserRoleMapper adminUserRoleMapper;
    private final AdminRolePermissionMapper adminRolePermissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    public RbacApplicationService(
            AdminUserMapper adminUserMapper,
            AdminRoleMapper adminRoleMapper,
            AdminPermissionMapper adminPermissionMapper,
            AdminUserRoleMapper adminUserRoleMapper,
            AdminRolePermissionMapper adminRolePermissionMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.adminUserMapper = adminUserMapper;
        this.adminRoleMapper = adminRoleMapper;
        this.adminPermissionMapper = adminPermissionMapper;
        this.adminUserRoleMapper = adminUserRoleMapper;
        this.adminRolePermissionMapper = adminRolePermissionMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<RbacUserResponse> users() {
        List<AdminUser> users = adminUserMapper.selectList(new LambdaQueryWrapper<AdminUser>().orderByDesc(AdminUser::getCreatedAt));
        Map<Long, AdminRole> roleMap = adminRoleMapper.selectList(new LambdaQueryWrapper<AdminRole>())
                .stream()
                .collect(Collectors.toMap(AdminRole::getId, Function.identity()));
        return users.stream().map(user -> toUserResponse(user, roleMap)).toList();
    }

    @Transactional
    public RbacUserResponse createUser(RbacUserRequest request) {
        ensureUsernameAvailable(null, request.username());
        if (!StringUtils.hasText(request.password())) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "新增管理员密码不能为空");
        }
        AdminUser user = new AdminUser();
        fillUser(user, request, true);
        adminUserMapper.insert(user);
        assignUserRoles(user.getId(), request.roleIds());
        return toUserResponse(user, roleMap());
    }

    @Transactional
    public RbacUserResponse updateUser(Long id, RbacUserRequest request) {
        AdminUser user = getRequiredUser(id);
        ensureUsernameAvailable(id, request.username());
        fillUser(user, request, false);
        adminUserMapper.updateById(user);
        assignUserRoles(id, request.roleIds());
        return toUserResponse(user, roleMap());
    }

    public List<RbacRoleResponse> roles() {
        return adminRoleMapper.selectList(new LambdaQueryWrapper<AdminRole>().orderByAsc(AdminRole::getId))
                .stream()
                .map(this::toRoleResponse)
                .toList();
    }

    @Transactional
    public RbacRoleResponse createRole(RbacRoleRequest request) {
        ensureRoleCodeAvailable(null, request.roleCode());
        AdminRole role = new AdminRole();
        fillRole(role, request);
        adminRoleMapper.insert(role);
        assignRolePermissions(role.getId(), request.permissionIds());
        return toRoleResponse(role);
    }

    @Transactional
    public RbacRoleResponse updateRole(Long id, RbacRoleRequest request) {
        AdminRole role = getRequiredRole(id);
        ensureRoleCodeAvailable(id, request.roleCode());
        fillRole(role, request);
        adminRoleMapper.updateById(role);
        assignRolePermissions(id, request.permissionIds());
        return toRoleResponse(role);
    }

    public List<RbacPermissionResponse> permissions() {
        return adminPermissionMapper.selectList(new LambdaQueryWrapper<AdminPermission>()
                        .orderByAsc(AdminPermission::getSortOrder)
                        .orderByAsc(AdminPermission::getId))
                .stream()
                .map(this::toPermissionResponse)
                .toList();
    }

    public AuthMenuResponse menus(Long userId) {
        List<AdminPermission> permissions = permissionsByUserId(userId);
        return new AuthMenuResponse(
                permissions.stream().map(AdminPermission::getPermissionCode).toList(),
                permissions.stream()
                        .filter(permission -> "menu".equals(permission.getPermissionType()))
                        .map(this::toPermissionResponse)
                        .toList()
        );
    }

    public boolean hasAccess(Long userId, String path) {
        if (!StringUtils.hasText(path)) {
            return false;
        }
        if (path.startsWith("/admin/auth/profile") || path.startsWith("/admin/auth/menus")) {
            return true;
        }
        List<AdminPermission> permissions = permissionsByUserId(userId);
        return permissions.stream()
                .filter(permission -> StringUtils.hasText(permission.getApiPattern()))
                .anyMatch(permission -> antPathMatcher.match(permission.getApiPattern(), path));
    }

    private void fillUser(AdminUser user, RbacUserRequest request, boolean create) {
        user.setUsername(request.username());
        user.setNickname(request.nickname());
        user.setStatus(request.status());
        if (create || StringUtils.hasText(request.password())) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
    }

    private void fillRole(AdminRole role, RbacRoleRequest request) {
        role.setRoleCode(request.roleCode());
        role.setRoleName(request.roleName());
        role.setDescription(request.description());
        role.setStatus(request.status());
    }

    private void assignUserRoles(Long userId, List<Long> roleIds) {
        adminUserRoleMapper.delete(new LambdaQueryWrapper<AdminUserRole>().eq(AdminUserRole::getUserId, userId));
        for (Long roleId : safeIds(roleIds)) {
            if (adminRoleMapper.selectById(roleId) == null) {
                throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "角色不存在：" + roleId);
            }
            AdminUserRole relation = new AdminUserRole();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            adminUserRoleMapper.insert(relation);
        }
    }

    private void assignRolePermissions(Long roleId, List<Long> permissionIds) {
        adminRolePermissionMapper.delete(new LambdaQueryWrapper<AdminRolePermission>().eq(AdminRolePermission::getRoleId, roleId));
        for (Long permissionId : safeIds(permissionIds)) {
            if (adminPermissionMapper.selectById(permissionId) == null) {
                throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "权限不存在：" + permissionId);
            }
            AdminRolePermission relation = new AdminRolePermission();
            relation.setRoleId(roleId);
            relation.setPermissionId(permissionId);
            adminRolePermissionMapper.insert(relation);
        }
    }

    private List<Long> safeIds(List<Long> ids) {
        return ids == null ? List.of() : ids.stream().distinct().toList();
    }

    private RbacUserResponse toUserResponse(AdminUser user, Map<Long, AdminRole> roleMap) {
        List<Long> roleIds = adminUserRoleMapper.selectList(new LambdaQueryWrapper<AdminUserRole>().eq(AdminUserRole::getUserId, user.getId()))
                .stream()
                .map(AdminUserRole::getRoleId)
                .toList();
        return new RbacUserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getStatus(),
                user.getLastLoginAt(),
                roleIds,
                roleIds.stream().map(roleMap::get).filter(role -> role != null).map(AdminRole::getRoleName).toList(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private RbacRoleResponse toRoleResponse(AdminRole role) {
        List<Long> permissionIds = adminRolePermissionMapper.selectList(new LambdaQueryWrapper<AdminRolePermission>()
                        .eq(AdminRolePermission::getRoleId, role.getId()))
                .stream()
                .map(AdminRolePermission::getPermissionId)
                .toList();
        return new RbacRoleResponse(
                role.getId(),
                role.getRoleCode(),
                role.getRoleName(),
                role.getDescription(),
                role.getStatus(),
                permissionIds,
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    private RbacPermissionResponse toPermissionResponse(AdminPermission permission) {
        return new RbacPermissionResponse(
                permission.getId(),
                permission.getPermissionCode(),
                permission.getPermissionName(),
                permission.getPermissionType(),
                permission.getParentId(),
                permission.getRoutePath(),
                permission.getApiPattern(),
                permission.getSortOrder(),
                permission.getStatus()
        );
    }

    private List<AdminPermission> permissionsByUserId(Long userId) {
        List<Long> roleIds = adminUserRoleMapper.selectList(new LambdaQueryWrapper<AdminUserRole>().eq(AdminUserRole::getUserId, userId))
                .stream()
                .map(AdminUserRole::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permissionIds = adminRolePermissionMapper.selectList(new LambdaQueryWrapper<AdminRolePermission>().in(AdminRolePermission::getRoleId, roleIds))
                .stream()
                .map(AdminRolePermission::getPermissionId)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        return adminPermissionMapper.selectBatchIds(permissionIds).stream()
                .filter(permission -> Integer.valueOf(1).equals(permission.getStatus()))
                .sorted((left, right) -> Integer.compare(value(left.getSortOrder()), value(right.getSortOrder())))
                .toList();
    }

    private Map<Long, AdminRole> roleMap() {
        return adminRoleMapper.selectList(new LambdaQueryWrapper<AdminRole>())
                .stream()
                .collect(Collectors.toMap(AdminRole::getId, Function.identity()));
    }

    private void ensureUsernameAvailable(Long id, String username) {
        AdminUser existing = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, username)
                .last("LIMIT 1"));
        if (existing != null && !existing.getId().equals(id)) {
            throw new BusinessException(CommonErrorCode.CONFLICT, "用户名已存在");
        }
    }

    private void ensureRoleCodeAvailable(Long id, String roleCode) {
        AdminRole existing = adminRoleMapper.selectOne(new LambdaQueryWrapper<AdminRole>()
                .eq(AdminRole::getRoleCode, roleCode)
                .last("LIMIT 1"));
        if (existing != null && !existing.getId().equals(id)) {
            throw new BusinessException(CommonErrorCode.CONFLICT, "角色编码已存在");
        }
    }

    private AdminUser getRequiredUser(Long id) {
        AdminUser user = adminUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "管理员不存在");
        }
        return user;
    }

    private AdminRole getRequiredRole(Long id) {
        AdminRole role = adminRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "角色不存在");
        }
        return role;
    }

    private int value(Integer value) {
        return value == null ? 0 : value;
    }
}
