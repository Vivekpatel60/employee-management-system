
package com.EMS.ems.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Pattern TRACEPARENT_PATTERN = Pattern.compile(
            "^00-([0-9a-f]{32})-([0-9a-f]{16})-([0-9a-f]{2})$"
    );
    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("^[0-9a-f]{32}$");

    private static final Logger logger =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    private final AuditLogService auditLogService;

    public RequestLoggingFilter(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Preserve existing MDC values
        String previousTraceId = MDC.get("traceId");
        String previousSpanId = MDC.get("spanId");
        String previousParentSpanId = MDC.get("parentSpanId");

        // Continue a valid W3C trace when supplied; otherwise accept a valid
        // internal trace ID or start a new trace. Always create a new local span.
        TraceParent traceParent = parseTraceParent(request.getHeader("traceparent"));
        String traceId = traceParent != null
                ? traceParent.traceId()
                : validTraceId(request.getHeader("X-Trace-Id"))
                        .orElseGet(RequestLoggingFilter::newTraceId);
        String parentSpanId = traceParent == null ? null : traceParent.parentSpanId();
        String spanId = newSpanId();

        // Start measuring request processing time
        long startTime = System.nanoTime();

        // Store exception information if an exception escapes the chain
        String exceptionType = null;
        String exceptionMessage = null;

        try {

            // Add identifiers to logging context
            MDC.put("traceId", traceId);
            MDC.put("spanId", spanId);
            if (parentSpanId != null) {
                MDC.put("parentSpanId", parentSpanId);
            } else {
                MDC.remove("parentSpanId");
            }

            // Return identifiers to client
            response.setHeader("X-Trace-Id", traceId);
            response.setHeader("X-Span-Id", spanId);

            logger.info(
                    "Incoming request: {} {}",
                    request.getMethod(),
                    request.getRequestURI()
            );

            // Continue request processing
            filterChain.doFilter(request, response);

        } catch (IOException | ServletException | RuntimeException ex) {

            exceptionType = ex.getClass().getSimpleName();
            exceptionMessage = "Unhandled exception (" + exceptionType + ")";

            // Set HTTP 500 only for an unhandled server error
            if (!response.isCommitted() && response.getStatus() < 400) {
                response.setStatus(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );
            }

            logger.error(
                    "Unhandled exception | Method: {} | Endpoint: {} | Trace ID: {} | Error type: {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    traceId,
                    exceptionType
            );

            throw ex;

        } finally {

            try {

                // Calculate request processing time
                long executionTime = System.nanoTime() - startTime;

                long responseTimeMs = executionTime / 1_000_000;

                double responseTimeSeconds =
                        executionTime / 1_000_000_000.0;

                // Get authenticated user information
                Authentication authentication =
                        SecurityContextHolder.getContext().getAuthentication();

                String username = "ANONYMOUS";
                String userRole = "UNAUTHENTICATED";

                if (authentication != null
                        && authentication.isAuthenticated()
                        && authentication.getPrincipal() != null
                        && !"anonymousUser".equals(authentication.getPrincipal())) {

                    username = authentication.getName();

                    userRole = authentication.getAuthorities()
                            .stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.joining(", "));
                }

                // Get device/browser information
                String deviceInfo = request.getHeader("User-Agent");

                if (deviceInfo == null || deviceInfo.isBlank()) {
                    deviceInfo = "UNKNOWN";
                }

                // Prevent exceeding the database column length
                if (deviceInfo.length() > 500) {
                    deviceInfo = deviceInfo.substring(0, 500);
                }

                // Get client IP address
                String ipAddress = request.getRemoteAddr();

                // Get HTTP response status
                int statusCode = response.getStatus();
                RequestErrorContext.Details handledError = RequestErrorContext.get(request);

                if (exceptionType == null && handledError != null) {
                    exceptionType = handledError.errorType();
                    exceptionMessage = handledError.message();
                }

                // Determine audit action
                AuditAction action;

                if (statusCode == HttpServletResponse.SC_FORBIDDEN
                        || statusCode == HttpServletResponse.SC_UNAUTHORIZED) {

                    action = AuditAction.ACCESS_DENIED;

                } else if (statusCode >= 400) {

                    action = AuditAction.API_ERROR;

                } else {

                    action = AuditAction.API_REQUEST;
                }

                // Create audit record
                AuditLog auditLog = new AuditLog();

                auditLog.setTraceId(traceId);
                auditLog.setSpanId(spanId);
                auditLog.setParentSpanId(parentSpanId);
                auditLog.setAction(action);
                auditLog.setUsername(username);
                auditLog.setUserRole(userRole);
                auditLog.setIpAddress(ipAddress);
                auditLog.setDeviceInfo(deviceInfo);
                auditLog.setHttpMethod(request.getMethod());
                auditLog.setEndpoint(request.getRequestURI());
                auditLog.setStatusCode(statusCode);
                auditLog.setResponseTimeMs(responseTimeMs);

                // Store request result
                if (exceptionType != null) {

                    auditLog.setMessage(
                            "Request failed: " + exceptionMessage
                    );

                    auditLog.setErrorType(exceptionType);
                    auditLog.setErrorMessage(exceptionMessage);

                } else if (statusCode >= 400) {

                    auditLog.setMessage(
                            "Request completed with an error status."
                    );

                } else {

                    auditLog.setMessage(
                            "Request completed successfully."
                    );
                }

                // Save audit record
                auditLogService.saveAuditLog(auditLog);

                // Log request completion
                if (statusCode >= 400) {
                    logger.warn(
                            "Request failed | User: {} | Role: {} | Method: {} | Endpoint: {} | " +
                                    "Status: {} | Error Type: {} | Error: {} | Response Time: {} ms",
                            username,
                            userRole,
                            request.getMethod(),
                            request.getRequestURI(),
                            statusCode,
                            exceptionType == null ? "HTTP_ERROR" : exceptionType,
                            exceptionMessage == null ? "Request completed with an error status." : exceptionMessage,
                            responseTimeMs
                    );
                } else {
                    logger.info(
                            "Request completed | User: {} | Role: {} | " +
                                    "Method: {} | Endpoint: {} | Status: {} | " +
                                    "Response Time: {} ms ({} seconds)",
                            username,
                            userRole,
                            request.getMethod(),
                            request.getRequestURI(),
                            statusCode,
                            responseTimeMs,
                            String.format("%.3f", responseTimeSeconds)
                    );
                }

            } catch (RuntimeException loggingException) {

                // Logging failures must not prevent MDC cleanup
                logger.error(
                        "Failed to create request audit record. Trace ID: {}",
                        traceId,
                        loggingException
                );

            } finally {

                // Always restore previous MDC values
                if (previousTraceId == null) {
                    MDC.remove("traceId");
                } else {
                    MDC.put("traceId", previousTraceId);
                }

                if (previousSpanId == null) {
                    MDC.remove("spanId");
                } else {
                    MDC.put("spanId", previousSpanId);
                }

                if (previousParentSpanId == null) {
                    MDC.remove("parentSpanId");
                } else {
                    MDC.put("parentSpanId", previousParentSpanId);
                }
            }
        }
    }

    private static TraceParent parseTraceParent(String header) {
        if (header == null) {
            return null;
        }

        Matcher matcher = TRACEPARENT_PATTERN.matcher(header.toLowerCase(Locale.ROOT));
        if (!matcher.matches()
                || isAllZero(matcher.group(1))
                || isAllZero(matcher.group(2))) {
            return null;
        }

        return new TraceParent(matcher.group(1), matcher.group(2));
    }

    private static java.util.Optional<String> validTraceId(String value) {
        if (value == null) {
            return java.util.Optional.empty();
        }
        String normalized = value.toLowerCase(Locale.ROOT);
        return TRACE_ID_PATTERN.matcher(normalized).matches() && !isAllZero(normalized)
                ? java.util.Optional.of(normalized)
                : java.util.Optional.empty();
    }

    private static String newTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static String newSpanId() {
        String spanId;
        do {
            spanId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        } while (isAllZero(spanId));
        return spanId;
    }

    private static boolean isAllZero(String value) {
        return value.chars().allMatch(character -> character == '0');
    }

    private record TraceParent(String traceId, String parentSpanId) {}
}
