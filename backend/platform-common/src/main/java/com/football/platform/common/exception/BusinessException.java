package com.football.platform.common.exception;

public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.errorCode = new SimpleErrorCode(code, message);
    }

    public static BusinessException of(int code, String message) {
        return new BusinessException(code, message);
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    private record SimpleErrorCode(int code, String message) implements ErrorCode {
    }
}

