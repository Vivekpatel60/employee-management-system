package com.EMS.ems.dto;

import com.EMS.ems.logging.AuditLog;

import java.time.Instant;

/** Safe diagnostic view for the system owner; excludes user and client metadata. */
public record ErrorAuditResponse(
        String traceId,
        String spanId,
        String method,
        String endpoint,
        int status,
        long durationMs,
        String errorName,
        String errorLocation,
        Instant occurredAt
) {
    public static ErrorAuditResponse from(AuditLog log) {
        return new ErrorAuditResponse(log.getTraceId(), log.getSpanId(),
                log.getHttpMethod(), log.getEndpoint(), log.getStatusCode(),
                log.getResponseTimeMs(), log.getErrorType(), log.getErrorLocation(),
                log.getCreatedAt());
    }
}
