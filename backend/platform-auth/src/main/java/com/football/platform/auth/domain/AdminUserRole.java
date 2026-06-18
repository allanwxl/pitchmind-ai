package com.football.platform.auth.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;

@TableName("admin_user_role")
public class AdminUserRole extends BaseEntity {

    private Long userId;
    private Long roleId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }
}
