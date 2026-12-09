package com.payflow.common.error;

import org.springframework.http.HttpStatus;

/** Business or request error that should be returned to the client as an {@link ErrorResponse}. */
public class ApiException extends RuntimeException {

    private final ErrorCode code;
    private final HttpStatus status;
    private final boolean retryable;

    public ApiException(ErrorCode code, String message, HttpStatus status, boolean retryable) {
        super(message);
        this.code = code;
        this.status = status;
        this.retryable = retryable;
    }

    public ErrorCode getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
