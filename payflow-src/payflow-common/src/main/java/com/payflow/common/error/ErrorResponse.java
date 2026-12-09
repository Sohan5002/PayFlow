package com.payflow.common.error;

import java.time.Instant;
import java.util.List;

/**
 * Standard error body returned by every servlet service.
 *
 * @param timestamp     when the error was produced
 * @param status        HTTP status code
 * @param code          machine-readable error code
 * @param message       safe, human-readable summary (never internal details)
 * @param correlationId value of X-Correlation-Id for this request, if present
 * @param path          request path
 * @param retryable     whether the client may safely retry the same request later
 * @param details       per-field problems, empty when not applicable
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        ErrorCode code,
        String message,
        String correlationId,
        String path,
        boolean retryable,
        List<Detail> details) {

    /** One field-level problem, for example {@code field=email, message=must not be blank}. */
    public record Detail(String field, String message) {
    }
}
