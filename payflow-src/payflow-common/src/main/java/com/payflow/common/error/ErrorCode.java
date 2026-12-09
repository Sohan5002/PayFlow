package com.payflow.common.error;

/**
 * Machine-readable error codes returned in {@link ErrorResponse#code()}.
 *
 * <p>Only codes that every service needs are defined here. Domain codes (for example insufficient
 * funds) are added by the module that introduces the rule.
 */
public enum ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_REQUEST,
    NOT_FOUND,
    METHOD_NOT_ALLOWED,
    UNSUPPORTED_MEDIA_TYPE,
    INTERNAL_ERROR
}
