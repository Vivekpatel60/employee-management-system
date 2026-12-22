package com.EMS.ems.dto;

import org.slf4j.MDC;

/**
 * Consistent envelope returned by every REST API endpoint.
 */
public record ApiResponse<T>(boolean success, int status, String message, T data, String traceId) {

    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data, MDC.get("traceId"));
    }

    public static ApiResponse<Void> error(int status, String message) {
        return new ApiResponse<>(false, status, message, null, MDC.get("traceId"));
    }

    public static <T> ApiResponse<T> error(int status, String message, T data) {
        return new ApiResponse<>(false, status, message, data, MDC.get("traceId"));
    }
}
