package org.users.exception;

public class ExternalServiceException extends BaseException {
    private final int statusCode;

    public ExternalServiceException(String message, int statusCode) {
        super(message, "EXTERNAL_SERVICE_ERROR");
        this.statusCode = statusCode;
    }

    public ExternalServiceException(String message, int statusCode, Throwable cause) {
        super(message, "EXTERNAL_SERVICE_ERROR", cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
