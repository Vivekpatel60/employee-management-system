package com.EMS.ems.dto;

import org.slf4j.MDC;

/**
 * Consistent envelope returned by every REST API endpoint.
 */
<<<<<<< HEAD
public record ApiResponse<T>(boolean success, int status, String message, T data,
                             String traceId, String spanId, String errorName) {

    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data,
                MDC.get("traceId"), MDC.get("spanId"), null);
    }

    public static ApiResponse<Void> error(int status, String message) {
        return new ApiResponse<>(false, status, message, null,
                MDC.get("traceId"), MDC.get("spanId"), publicErrorName(status));
    }

    public static <T> ApiResponse<T> error(int status, String message, T data) {
        return new ApiResponse<>(false, status, message, data,
                MDC.get("traceId"), MDC.get("spanId"), publicErrorName(status));
    }

    private static String publicErrorName(int status) {
        return switch (status) {
            case 400 -> "INVALID_REQUEST";
            case 401 -> "UNAUTHENTICATED";
            case 403 -> "ACCESS_DENIED";
            case 404 -> "NOT_FOUND";
            case 405 -> "METHOD_NOT_ALLOWED";
            case 409 -> "CONFLICT";
            case 415 -> "UNSUPPORTED_MEDIA_TYPE";
            case 429 -> "RATE_LIMITED";
            default -> status >= 500 ? "SERVER_ERROR" : "REQUEST_ERROR";
        };
=======
public record ApiResponse<T>(boolean success, int status, String message, T data, String traceId) {

    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data, MDC.get("traceId"));
    }

    public static ApiResponse<Void> error(int status, String message) {
        return new ApiResponse<>(false, status, message, null, MDC.get("traceId"));
    }

    public static <T> ApiResponse<T> error(int status, String message, T data) {
        return new ApiResponse<>(false, status, message, data, MDC.get("traceId"));
>>>>>>> origin/main
    }
}
