package org.users.exception;

public abstract class BaseException extends RuntimeException {
    private final String errorCode;

    protected BaseException(String message) {
        this(message, null, null);
    }

    protected BaseException(String message, String errorCode) {
        this(message, errorCode, null);
    }

    protected BaseException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode != null ? errorCode : "GENERAL_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
