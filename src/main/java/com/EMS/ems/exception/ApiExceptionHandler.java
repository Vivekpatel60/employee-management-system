
package com.EMS.ems.exception;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.logging.RequestErrorContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiExceptionHandler.class);

    // Employee not found - HTTP 404
    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEmployeeNotFound(
            EmployeeNotFoundException exception
    ) {
        logger.warn(
                "Employee not found | Trace ID: {} | Reason: {}",
                MDC.get("traceId"),
                exception.getMessage()
        );

        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
    }

    // Duplicate employee data - HTTP 409
    @ExceptionHandler(DuplicateEmployeeDataException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateEmployeeData(
            DuplicateEmployeeDataException exception
    ) {
        logger.warn(
                "Duplicate employee data | Trace ID: {} | Reason: {}",
                MDC.get("traceId"),
                exception.getMessage()
        );

        return errorResponse(HttpStatus.CONFLICT, exception.getMessage(), exception);
    }

    // Business rule violation - HTTP 400
    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessRuleViolation(
            BusinessRuleViolationException exception
    ) {
        logger.warn(
                "Business rule violation | Trace ID: {} | Reason: {}",
                MDC.get("traceId"),
                exception.getMessage()
        );

        return errorResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
    }

    // Validation errors - HTTP 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<String>>> handleValidationErrors(
            MethodArgumentNotValidException exception
    ) {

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

        recordRequestError(exception.getClass().getSimpleName(), String.join("; ", errors));

        return ResponseEntity.badRequest().body(
                ApiResponse.error(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<List<String>>> handleConstraintViolations(
            ConstraintViolationException exception
    ) {
        List<String> errors = exception.getConstraintViolations()
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .toList();
        recordRequestError(exception.getClass().getSimpleName(), String.join("; ", errors));
        return ResponseEntity.badRequest().body(
                ApiResponse.error(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors));
    }

    // Missing request parameter - HTTP 400
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(
            MissingServletRequestParameterException exception
    ) {
        logger.warn(
                "Missing request parameter | Trace ID: {} | Reason: {}",
                MDC.get("traceId"),
                exception.getMessage()
        );

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(Exception exception) {
        String message = exception instanceof HttpMessageNotReadableException
                ? "Request body is missing or malformed"
                : exception.getMessage();
        return errorResponse(HttpStatus.BAD_REQUEST, message, exception);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalState(IllegalStateException exception) {
        return errorResponse(HttpStatus.CONFLICT, exception.getMessage(), exception);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception
    ) {
        logger.warn("Data integrity violation | Trace ID: {} | Error type: {}",
                MDC.get("traceId"), exception.getClass().getSimpleName());
        return errorResponse(HttpStatus.CONFLICT, "The request conflicts with existing data", exception);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatusException(
            ResponseStatusException exception
    ) {
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        String message = exception.getReason() == null
                ? status.getReasonPhrase()
                : exception.getReason();
        return errorResponse(status, message, exception);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleParameterTypeMismatch(
            MethodArgumentTypeMismatchException exception
    ) {
        return errorResponse(HttpStatus.BAD_REQUEST,
                "Invalid value for parameter '" + exception.getName() + "'", exception);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException exception
    ) {
        return errorResponse(HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method is not supported for this endpoint", exception);
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiResponse<Void>> handleNotFound(Exception exception) {
        return errorResponse(HttpStatus.NOT_FOUND, "API endpoint not found", exception);
    }

    // Unexpected errors - HTTP 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(
            Exception exception
    ) {
        logger.error(
                "Unexpected application error | Trace ID: {} | Error type: {}",
                MDC.get("traceId"),
                exception.getClass().getSimpleName()
        );

        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                exception
        );
    }

    // Common error response structure
    private ResponseEntity<ApiResponse<Void>> errorResponse(
            HttpStatus status,
            String message
    ) {
        recordRequestError(status.name(), message);
        return ResponseEntity
                .status(status)
                .body(ApiResponse.error(status.value(), message));
    }

    private ResponseEntity<ApiResponse<Void>> errorResponse(
            HttpStatus status,
            String message,
            Exception exception
    ) {
        // Keep the client-safe message in access/audit logs; never persist raw
        // framework or database exception messages, which can contain secrets.
        recordRequestError(exception.getClass().getSimpleName(), message);
        return ResponseEntity.status(status)
                .body(ApiResponse.error(status.value(), message));
    }

    private void recordRequestError(String errorType, String message) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            RequestErrorContext.set(attributes.getRequest(), errorType, message);
        }
    }
}
