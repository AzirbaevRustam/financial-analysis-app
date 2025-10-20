package com.skillbox.exception;

public class AnalyticsException extends BusinessException {
    public AnalyticsException(String message) {
        super(message, "ANALYTICS_ERROR");
    }

    public AnalyticsException(String message, Throwable cause) {
        super(message, cause, "ANALYTICS_ERROR");
    }
}