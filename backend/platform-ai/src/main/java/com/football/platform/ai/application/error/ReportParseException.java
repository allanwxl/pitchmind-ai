package com.football.platform.ai.application.error;

public class ReportParseException extends RuntimeException {

    private final boolean retriable;

    public ReportParseException(String message, boolean retriable) {
        super(message);
        this.retriable = retriable;
    }

    public ReportParseException(String message, Throwable cause, boolean retriable) {
        super(message, cause);
        this.retriable = retriable;
    }

    public boolean isRetriable() {
        return retriable;
    }
}
