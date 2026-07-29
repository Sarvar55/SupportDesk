package com.codems.supportdesk.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BaseResponse<T>(
        boolean success,
        T data,
        String message,
        ErrorData error,
        Instant timestamp,
        int status
) {

    public static <T> BaseResponse<T> success(T data, int status) {
        return new BaseResponse<>(true, data, null, null, Instant.now(), status);
    }

    public static BaseResponse<Void> error(String code, String message, int status) {
        return error(code, message, status, null, null);
    }

    public static BaseResponse<Void> error(String code, String message, HttpStatus status) {
        return error(code, message, status.value(), null, null);
    }

    public static BaseResponse<Void> error(String code, String message, int status,
                                           Map<String, String> fieldErrors, Map<String, Object> details) {
        return new BaseResponse<>(false, null, null,
                new ErrorData(code, message, fieldErrors, details), Instant.now(), status);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ErrorData(String code, String message, Map<String, String> fieldErrors,
                            Map<String, Object> details) {
    }
}
