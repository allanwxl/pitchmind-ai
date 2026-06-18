package com.football.platform.auth.domain;

import com.football.platform.common.exception.ErrorCode;

public enum AuthErrorCode implements ErrorCode {

    INVALID_CREDENTIALS(10001, "用户名或密码错误"),
    ADMIN_DISABLED(10002, "管理员账号已停用"),
    TOKEN_INVALID(10003, "登录状态无效或已过期");

    private final int code;
    private final String message;

    AuthErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}

