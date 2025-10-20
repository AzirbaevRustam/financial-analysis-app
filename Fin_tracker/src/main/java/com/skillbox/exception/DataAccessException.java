package com.skillbox.exception;

public class DataAccessException extends BusinessException {
    public DataAccessException(String message) {
        super(message, "DATA_ACCESS_ERROR");
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause, "DATA_ACCESS_ERROR");
    }
}