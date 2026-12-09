package com.payflow.common.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.payflow.common.correlation.CorrelationIdFilter;

/**
 * Converts every exception into the standard {@link ErrorResponse}.
 *
 * <p>Extending {@link ResponseEntityExceptionHandler} covers Spring MVC's own exceptions (405, 415,
 * unreadable body, missing parameter, unknown path, ...) in one place. Unexpected exceptions are
 * logged with their stack trace but only a generic message is sent to the client.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String VALIDATION_MESSAGE = "Request validation failed";
    private static final String MALFORMED_BODY_MESSAGE = "Request body is missing or malformed";
    private static final String UNEXPECTED_MESSAGE = "An unexpected error occurred.";

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, HttpServletRequest request) {
        if (ex.getStatus().is5xxServerError()) {
            log.error("API error code={} status={}", ex.getCode(), ex.getStatus().value(), ex);
        } else {
            log.warn("API error code={} status={} message={}", ex.getCode(), ex.getStatus().value(), ex.getMessage());
        }
        ErrorResponse body = body(ex.getStatus(), ex.getCode(), ex.getMessage(), ex.isRetryable(),
                request.getRequestURI(), List.of());
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        List<ErrorResponse.Detail> details = ex.getConstraintViolations().stream()
                .map(v -> new ErrorResponse.Detail(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        log.warn("Constraint violation count={}", details.size());
        ErrorResponse body = body(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED, VALIDATION_MESSAGE,
                false, request.getRequestURI(), details);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception path={}", request.getRequestURI(), ex);
        ErrorResponse body = body(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                UNEXPECTED_MESSAGE, false, request.getRequestURI(), List.of());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ErrorResponse.Detail> details = new ArrayList<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> details.add(new ErrorResponse.Detail(e.getField(), e.getDefaultMessage())));
        ex.getBindingResult().getGlobalErrors()
                .forEach(e -> details.add(new ErrorResponse.Detail(e.getObjectName(), e.getDefaultMessage())));
        log.warn("Request body validation failed errors={}", details.size());
        ErrorResponse body = body(status, ErrorCode.VALIDATION_FAILED, VALIDATION_MESSAGE, false,
                path(request), details);
        return new ResponseEntity<>(body, headers, status);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        log.warn("Unreadable request body: {}", ex.getClass().getSimpleName());
        ErrorResponse body = body(status, ErrorCode.MALFORMED_REQUEST, MALFORMED_BODY_MESSAGE, false,
                path(request), List.of());
        return new ResponseEntity<>(body, headers, status);
    }

    /** Fallback for all remaining Spring MVC exceptions (405, 415, 404, missing parameter, ...). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object ignoredBody, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErrorCode code = codeFor(status);
        String message;
        if (status.is5xxServerError()) {
            log.error("Server error handling request path={}", path(request), ex);
            message = UNEXPECTED_MESSAGE;
        } else {
            // Spring's 4xx problem details ("Method 'POST' is not supported.") are safe for clients.
            message = ex instanceof org.springframework.web.ErrorResponse springError
                    ? springError.getBody().getDetail()
                    : "Request could not be processed";
            log.warn("Client error status={} type={}", status.value(), ex.getClass().getSimpleName());
        }
        ErrorResponse body = body(status, code, message, false, path(request), List.of());
        return new ResponseEntity<>(body, headers, status);
    }

    private static ErrorCode codeFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> ErrorCode.NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            default -> status.is5xxServerError() ? ErrorCode.INTERNAL_ERROR : ErrorCode.MALFORMED_REQUEST;
        };
    }

    private static ErrorResponse body(HttpStatusCode status, ErrorCode code, String message, boolean retryable,
                                      String path, List<ErrorResponse.Detail> details) {
        return new ErrorResponse(Instant.now(), status.value(), code, message,
                MDC.get(CorrelationIdFilter.MDC_KEY), path, retryable, details);
    }

    private static String path(WebRequest request) {
        return request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : null;
    }
}
