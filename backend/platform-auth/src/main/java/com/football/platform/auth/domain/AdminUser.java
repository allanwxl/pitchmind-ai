package com.football.platform.auth.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;
import java.time.LocalDateTime;

@TableName("admin_user")
public class AdminUser extends BaseEntity {

    private String username;

    private String passwordHash;

    private String nickname;

    private Integer status;

    private LocalDateTime lastLoginAt;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public boolean isEnabled() {
        return Integer.valueOf(1).equals(status);
    }
}

