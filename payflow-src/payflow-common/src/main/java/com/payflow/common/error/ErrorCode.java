package com.payflow.common.error;

/**
 * Machine-readable error codes returned in ErrorResponse.
 */
public enum ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_REQUEST,
    NOT_FOUND,
    METHOD_NOT_ALLOWED,
    UNSUPPORTED_MEDIA_TYPE,
    UNAUTHORIZED,
    ACCOUNT_NOT_ACTIVE,
    CONFLICT, INTERNAL_ERROR
}