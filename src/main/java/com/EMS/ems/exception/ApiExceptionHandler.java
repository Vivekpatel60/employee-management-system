
package com.EMS.ems.exception;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.logging.RequestErrorContext;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemException;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiExceptionHandler.class);

    // ==========================================
    // EMPLOYEE AND BUSINESS EXCEPTIONS
    // ==========================================

    // Employee not found - HTTP 404
    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEmployeeNotFound(
            EmployeeNotFoundException exception) {
        recordExceptionForAudit(exception);
        logger.warn("Employee lookup failed");

        return errorResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    // Duplicate employee data - HTTP 409
    @ExceptionHandler(DuplicateEmployeeDataException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateEmployeeData(
            DuplicateEmployeeDataException exception) {
        recordExceptionForAudit(exception);
        logger.warn("Duplicate employee data rejected");

        return errorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // Business rule violation - HTTP 400
    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessRuleViolation(
            BusinessRuleViolationException exception) {
        recordExceptionForAudit(exception);
        logger.warn("Business rule validation failed");

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    // ==========================================
    // VALIDATION EXCEPTIONS
    // ==========================================

    // Validation errors - HTTP 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<String>>> handleValidationErrors(
            MethodArgumentNotValidException exception) {
        recordExceptionForAudit(exception);
        List<String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error ->
                        error.getField() + ": " + error.getDefaultMessage()
                )
                .toList();

        logger.warn(
                "Validation failed | Trace ID: {} | Errors: {}",
                MDC.get("traceId"),
                errors
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "Validation failed",
                        errors
                ));
    }

    // Missing request parameter - HTTP 400
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(
            MissingServletRequestParameterException exception) {
        recordExceptionForAudit(exception);
        logger.warn("Required request parameter is missing");

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "A required request parameter is missing."
        );
    }

    // Invalid parameter type - HTTP 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {
        recordExceptionForAudit(exception);
        logger.warn(
                "Invalid parameter type | Trace ID: {} | Parameter: {}",
                MDC.get("traceId"),
                exception.getName()
        );

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: " + exception.getName()
        );
    }

    // Invalid JSON request body - HTTP 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidRequestBody(
            HttpMessageNotReadableException exception) {
        recordExceptionForAudit(exception);
        logger.warn(
                "Invalid request body | Trace ID: {}",
                MDC.get("traceId")
        );

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid or unreadable request body."
        );
    }

    // ==========================================
    // STORAGE AND FILE SYSTEM EXCEPTIONS
    // ==========================================

    // Disk storage / file system error
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleFileAccessDenied(
            AccessDeniedException exception) {
        recordExceptionForAudit(exception);
        logger.error("File access denied");

        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Server does not have permission to access the requested file."
        );
    }
    @ExceptionHandler(FileSystemException.class)
    public ResponseEntity<ApiResponse<Void>> handleFileSystemError(
            FileSystemException exception) {
        recordExceptionForAudit(exception);
        String reason = exception.getReason() == null
                ? ""
                : exception.getReason().toLowerCase(Locale.ROOT);

        String message = exception.getMessage() == null
                ? ""
                : exception.getMessage().toLowerCase(Locale.ROOT);

        boolean diskFull =
                reason.contains("no space")
                        || reason.contains("disk full")
                        || reason.contains("quota exceeded")
                        || message.contains("no space left")
                        || message.contains("disk full")
                        || message.contains("quota exceeded");

        if (diskFull) {

            logger.error("Disk storage exhausted");

            return errorResponse(
                    HttpStatus.INSUFFICIENT_STORAGE,
                    "Insufficient disk storage. Unable to complete operation."
            );
        }

        logger.error("File system operation failed");

        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "File system operation failed."
        );
    }

    // File permission error - HTTP 500

    // ==========================================
    // DEVICE AND I/O EXCEPTIONS
    // ==========================================

    // Network timeout - HTTP 504
    @ExceptionHandler(SocketTimeoutException.class)
    public ResponseEntity<ApiResponse<Void>> handleSocketTimeout(
            SocketTimeoutException exception) {
        recordExceptionForAudit(exception);
        logger.error("Network operation timed out");

        return errorResponse(
                HttpStatus.GATEWAY_TIMEOUT,
                "Network operation timed out."
        );
    }

    // Connection failure - HTTP 503
    @ExceptionHandler(ConnectException.class)
    public ResponseEntity<ApiResponse<Void>> handleConnectionFailure(
            ConnectException exception) {
        recordExceptionForAudit(exception);
        logger.error("External connection failed");

        return errorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to establish connection with the required service."
        );
    }
    private void recordExceptionForAudit(Exception exception) {

        String location = errorLocation(exception);
        MDC.put("errorName", exception.getClass().getSimpleName());
        MDC.put("errorLocation", location);

        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            RequestErrorContext.set(attributes.getRequest(),
                    exception.getClass().getSimpleName(),
                    "Request failed; use the traceId to correlate with server diagnostics.",
                    location);
        }
    }

    private static String errorLocation(Exception exception) {
        return java.util.Arrays.stream(exception.getStackTrace())
                .filter(frame -> frame.getClassName().startsWith("com.EMS.ems."))
                .findFirst()
                .map(frame -> frame.getClassName() + "." + frame.getMethodName()
                        + ":" + frame.getLineNumber())
                .orElse(exception.getClass().getName());
    }
    // Device and general input/output failure - HTTP 503
    @ExceptionHandler(IOException.class)
    public ResponseEntity<ApiResponse<Void>> handleIOException(
            IOException exception) {
        recordExceptionForAudit(exception);
        logger.error("Device or I/O operation failed");

        return errorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "A device or input/output operation failed."
        );
    }

    // ==========================================
    // DATABASE EXCEPTIONS
    // ==========================================

    // Database integrity violation - HTTP 409
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDatabaseIntegrity(
            DataIntegrityViolationException exception) {
        recordExceptionForAudit(exception);
        logger.error("Database integrity violation");

        return errorResponse(
                HttpStatus.CONFLICT,
                "Database constraint violation."
        );
    }

    // Database unavailable - HTTP 503
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleDatabaseUnavailable(
            DataAccessResourceFailureException exception) {
        recordExceptionForAudit(exception);
        logger.error("Database unavailable");

        return errorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Database service is currently unavailable."
        );
    }

    // Other database errors - HTTP 500
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDatabaseError(
            DataAccessException exception) {
        recordExceptionForAudit(exception);
        logger.error("Database operation failed");

        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "A database operation failed."
        );
    }

    // ==========================================
    // GLOBAL EXCEPTION HANDLER
    // ==========================================

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleRouteNotFound(
            NoResourceFoundException exception) {
        recordExceptionForAudit(exception);
        logger.warn("API route not found method={} resource={}",
                exception.getHttpMethod(), exception.getResourcePath());
        return errorResponse(HttpStatus.NOT_FOUND, "API endpoint not found.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException exception) {
        recordExceptionForAudit(exception);
        logger.warn("HTTP method not allowed method={}", exception.getMethod());
        return errorResponse(HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method is not supported for this endpoint.");
    }

    // Unexpected errors - HTTP 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(
            Exception exception) {
        recordExceptionForAudit(exception);
        logger.error("Unexpected application error");

        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred."
        );
    }

    // ==========================================
    // COMMON ERROR RESPONSE
    // ==========================================

    private ResponseEntity<ApiResponse<Void>> errorResponse(
            HttpStatus status,
            String message) {

        return ResponseEntity
                .status(status)
                .body(ApiResponse.error(
                        status.value(),
                        message
                ));
    }
}
