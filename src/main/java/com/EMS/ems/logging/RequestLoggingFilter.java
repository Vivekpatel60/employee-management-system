    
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
<<<<<<< HEAD
import java.util.regex.Matcher;
import java.util.regex.Pattern;
=======
>>>>>>> origin/main
    import java.util.UUID;
    import java.util.stream.Collectors;
    
    @Component
    public class RequestLoggingFilter extends OncePerRequestFilter {
<<<<<<< HEAD

        private static final Pattern TRACEPARENT = Pattern.compile(
                "^00-(?!00000000000000000000000000000000)([0-9a-fA-F]{32})-"
                        + "(?!0000000000000000)([0-9a-fA-F]{16})-[0-9a-fA-F]{2}$");
=======
>>>>>>> origin/main
    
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
<<<<<<< HEAD
            String previousErrorName = MDC.get("errorName");
            String previousErrorLocation = MDC.get("errorLocation");
    
            // Continue a valid W3C trace context; otherwise start a new trace.
            Matcher parent = TRACEPARENT.matcher(
                    request.getHeader("traceparent") == null
                            ? "" : request.getHeader("traceparent").trim());
            String traceId = parent.matches()
                    ? parent.group(1).toLowerCase(java.util.Locale.ROOT)
                    : UUID.randomUUID().toString().replace("-", "");
=======
    
            // Generate Trace ID and Span ID
            String traceId = UUID.randomUUID()
                    .toString()
                    .replace("-", "");
>>>>>>> origin/main
    
            String spanId = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 16);
    
            // Start measuring request processing time
            long startTime = System.nanoTime();
    
            // Store exception information if an exception escapes the chain
            String exceptionType = null;
            String exceptionMessage = null;
    
            try {
    
                // Add identifiers to logging context
                MDC.put("traceId", traceId);
                MDC.put("spanId", spanId);
<<<<<<< HEAD
                MDC.remove("errorName");
                MDC.remove("errorLocation");
=======
>>>>>>> origin/main
    
                // Return identifiers to client
                response.setHeader("X-Trace-Id", traceId);
                response.setHeader("X-Span-Id", spanId);
<<<<<<< HEAD
                response.setHeader("traceparent", "00-" + traceId + "-" + spanId + "-01");
=======
>>>>>>> origin/main
    
                logger.info(
                        "Incoming request: {} {}",
                        request.getMethod(),
                        request.getRequestURI()
                );
    
                // Continue request processing
                filterChain.doFilter(request, response);
    
            } catch (IOException | ServletException | RuntimeException ex) {
    
                exceptionType = ex.getClass().getSimpleName();
<<<<<<< HEAD
                exceptionMessage = "Request failed; use the traceId to correlate with server diagnostics.";
                MDC.put("errorName", exceptionType);
                String location = java.util.Arrays.stream(ex.getStackTrace())
                        .filter(frame -> frame.getClassName().startsWith("com.EMS.ems."))
                        .findFirst()
                        .map(frame -> frame.getClassName() + "." + frame.getMethodName()
                                + ":" + frame.getLineNumber())
                        .orElse(ex.getClass().getName());
                MDC.put("errorLocation", location);
=======
                exceptionMessage = ex.getMessage();
>>>>>>> origin/main
    
                // Set HTTP 500 only for an unhandled server error
                if (!response.isCommitted() && response.getStatus() < 400) {
                    response.setStatus(
                            HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                    );
                }
    
<<<<<<< HEAD
                logger.error("Unhandled request failure");
=======
                logger.error(
                        "Unhandled exception | Method: {} | Endpoint: {} | Trace ID: {}",
                        request.getMethod(),
                        request.getRequestURI(),
                        traceId,
                        ex
                );
>>>>>>> origin/main
    
                throw ex;
    
            } finally {
    
                try {
    
                    // Calculate request processing time
                    long executionTime = System.nanoTime() - startTime;
    
                    long responseTimeMs = executionTime / 1_000_000;
    
<<<<<<< HEAD
=======
                    double responseTimeSeconds =
                            executionTime / 1_000_000_000.0;
    
>>>>>>> origin/main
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
                    // Retrieve exception details handled by ApiExceptionHandler
<<<<<<< HEAD
                    RequestErrorContext.Details handledError = RequestErrorContext.get(request);
                    if (handledError != null) {
                        exceptionType = handledError.errorType();
                        exceptionMessage = handledError.message();
                        MDC.put("errorLocation", handledError.location());
                    } else if (statusCode >= 400 && exceptionType == null) {
                        exceptionType = MDC.get("errorName");
=======
                    String handledErrorType =
                            (String) request.getAttribute("auditErrorType");

                    String handledErrorMessage =
                            (String) request.getAttribute("auditErrorMessage");

// Prefer the exception handled by Spring MVC
                    if (handledErrorType != null) {
                        exceptionType = handledErrorType;
                        exceptionMessage = handledErrorMessage;
>>>>>>> origin/main
                    }
                    // Create audit record
                    AuditLog auditLog = new AuditLog();
    
                    auditLog.setTraceId(traceId);
                    auditLog.setSpanId(spanId);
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
                                "Request failed due to an unhandled exception."
                        );
    
                        auditLog.setErrorType(exceptionType);
<<<<<<< HEAD
                    auditLog.setErrorLocation(MDC.get("errorLocation"));
                        auditLog.setErrorMessage(exceptionMessage);
    
                    } else if (statusCode >= 400) {

                        auditLog.setErrorType(exceptionType == null
                                ? "HTTP_" + statusCode : exceptionType);
                        auditLog.setErrorLocation(MDC.get("errorLocation"));
                        auditLog.setErrorMessage(exceptionMessage);
=======
                        auditLog.setErrorMessage(exceptionMessage);
    
                    } else if (statusCode >= 400) {
>>>>>>> origin/main
    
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
                    logger.info(
<<<<<<< HEAD
                            "Request completed method={} endpoint={} status={} durationMs={} errorName={} errorLocation={}",
=======
                            "Request completed | User: {} | Role: {} | " +
                                    "Method: {} | Endpoint: {} | Status: {} | " +
                                    "Response Time: {} ms ({} seconds)",
                            username,
                            userRole,
>>>>>>> origin/main
                            request.getMethod(),
                            request.getRequestURI(),
                            statusCode,
                            responseTimeMs,
<<<<<<< HEAD
                            exceptionType == null ? "none" : exceptionType,
                            MDC.get("errorLocation") == null ? "none" : MDC.get("errorLocation")
=======
                            String.format("%.3f", responseTimeSeconds)
>>>>>>> origin/main
                    );
    
                } catch (RuntimeException loggingException) {
    
                    // Logging failures must not prevent MDC cleanup
                    logger.error(
<<<<<<< HEAD
                            "Failed to create request audit record. Trace ID: {} ErrorName: {}",
                            traceId,
                            loggingException.getClass().getSimpleName()
=======
                            "Failed to create request audit record. Trace ID: {}",
                            traceId,
                            loggingException
>>>>>>> origin/main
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
<<<<<<< HEAD
                    if (previousErrorName == null) {
                        MDC.remove("errorName");
                    } else {
                        MDC.put("errorName", previousErrorName);
                    }
                    if (previousErrorLocation == null) {
                        MDC.remove("errorLocation");
                    } else {
                        MDC.put("errorLocation", previousErrorLocation);
                    }
=======
>>>>>>> origin/main
                }
            }
        }
    }
