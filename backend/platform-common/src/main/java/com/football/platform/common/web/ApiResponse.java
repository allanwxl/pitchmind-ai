package com.football.platform.common.web;

import com.football.platform.common.exception.ErrorCode;
import com.football.platform.common.trace.TraceContext;

public record ApiResponse<T>(
        int code,
        String message,
        T data,
        String traceId
) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(0, "ok", data, TraceContext.getTraceId());
    }

    public static ApiResponse<Void> ok() {
        return ok(null);
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode) {
        return new ApiResponse<>(errorCode.code(), errorCode.message(), null, TraceContext.getTraceId());
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message) {
        return new ApiResponse<>(errorCode.code(), message, null, TraceContext.getTraceId());
    }
}

