package com.EMS.ems.dto;

/** Standard JSON API envelope containing outcome, HTTP status, message, and response data. */
public record ApiResponse<T>(boolean success, int status, String message, T data) {

    /** Builds a successful response while preserving the HTTP status in the body. */
    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data);
    }

    /** Builds an error response with no result data. */
    public static ApiResponse<Void> error(int status, String message) {
        return new ApiResponse<>(false, status, message, null);
    }
}
