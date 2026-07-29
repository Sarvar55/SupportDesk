package com.codems.supportdesk.common.exception;

import com.codems.supportdesk.adapter.in.web.BaseResponse;
import com.codems.supportdesk.common.exceptions.types.BaseException;
import com.codems.supportdesk.common.exceptions.types.CommonErrorType;
import com.codems.supportdesk.common.exceptions.types.ErrorType;
import com.codems.supportdesk.domain.exception.DomainRuleViolation;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.accept.InvalidApiVersionException;
import org.springframework.web.accept.MissingApiVersionException;
import org.springframework.web.accept.NotAcceptableApiVersionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BaseException.class)
    ResponseEntity<BaseResponse<Void>> handleBaseException(BaseException exception) {
        log.warn("Handled application exception [{}]: {}", exception.getCode(), exception.getMessage());
        return build(exception.getCode(), exception.getStatus(), exception.getMessage(),
                exception.getValidationErrors(), exception.getDetails());
    }

    @ExceptionHandler(DomainRuleViolation.class)
    ResponseEntity<BaseResponse<Void>> handleDomainRule(DomainRuleViolation exception) {
        return build(CommonErrorType.BAD_REQUEST, exception.getMessage(), null, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<BaseResponse<Void>> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return build(CommonErrorType.VALIDATION_FAILED, fieldErrors);
    }

    @ExceptionHandler({MissingApiVersionException.class, InvalidApiVersionException.class,
            NotAcceptableApiVersionException.class})
    ResponseEntity<BaseResponse<Void>> handleApiVersion(Exception exception) {
        return build(CommonErrorType.BAD_REQUEST, exception.getMessage(), null, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<BaseResponse<Void>> handleAccessDenied(AccessDeniedException exception) {
        return build(CommonErrorType.FORBIDDEN, null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<BaseResponse<Void>> handleUnexpected(Exception exception) {
        log.error("Unexpected error", exception);
        return build(CommonErrorType.INTERNAL_ERROR, null);
    }

    private static ResponseEntity<BaseResponse<Void>> build(
            ErrorType errorType, Map<String, String> fieldErrors) {
        return build(errorType, errorType.message(), fieldErrors, null);
    }

    private static ResponseEntity<BaseResponse<Void>> build(
            ErrorType errorType, String message,
            Map<String, String> fieldErrors, Map<String, Object> details) {
        return build(errorType.code(), errorType.status(), message, fieldErrors, details);
    }

    private static ResponseEntity<BaseResponse<Void>> build(
            String code, HttpStatus status, String message,
            Map<String, String> fieldErrors, Map<String, Object> details) {
        return ResponseEntity.status(status)
                .body(BaseResponse.error(code, message, status.value(), fieldErrors, details));
    }
}
