package com.football.platform.auth.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;

@TableName("admin_role_permission")
public class AdminRolePermission extends BaseEntity {

    private Long roleId;
    private Long permissionId;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }
}
