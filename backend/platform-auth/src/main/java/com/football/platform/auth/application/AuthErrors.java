package com.football.platform.auth.application;

import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;

public class AuthErrors {

    private AuthErrors() {
    }

    public static BusinessException invalidCredentials() {
        return new BusinessException(CommonErrorCode.UNAUTHORIZED, "用户名或密码错误");
    }

    public static BusinessException userDisabled() {
        return BusinessException.of(1001, "用户已被停用");
    }

    public static BusinessException usernameTaken() {
        return BusinessException.of(1002, "用户名已被占用");
    }

    public static BusinessException emailTaken() {
        return BusinessException.of(1003, "邮箱已被占用");
    }

    public static BusinessException phoneTaken() {
        return BusinessException.of(1004, "手机号已被占用");
    }

    public static BusinessException needLogin() {
        return new BusinessException(CommonErrorCode.UNAUTHORIZED, "请先登录");
    }

    public static BusinessException userNotFound() {
        return BusinessException.of(1005, "用户不存在");
    }
}