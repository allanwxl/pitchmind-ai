package com.football.platform.ai.application.error;

public class AiCallException extends RuntimeException {

    private final boolean retriable;
    private final Integer httpStatus;

    public AiCallException(String message, boolean retriable, Integer httpStatus) {
        super(message);
        this.retriable = retriable;
        this.httpStatus = httpStatus;
    }

    public boolean isRetriable() {
        return retriable;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    public static AiCallException retriable(String message, Integer httpStatus) {
        return new AiCallException(message, true, httpStatus);
    }

    public static AiCallException notRetriable(String message, Integer httpStatus) {
        return new AiCallException(message, false, httpStatus);
    }
}
