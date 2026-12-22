package com.EMS.ems.dto;

import com.EMS.ems.logging.AuditAction;
import com.EMS.ems.logging.AuditLog;

import java.time.Instant;

/** Full audit record view returned only by the superuser audit endpoint. */
public record AuditLogResponse(
        String traceId,
        String spanId,
        AuditAction action,
        String username,
        String userRole,
        String ipAddress,
        String deviceInfo,
        String method,
        String endpoint,
        Integer status,
        Long durationMs,
        String message,
        String errorName,
        String errorLocation,
        String errorMessage,
        Instant occurredAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getTraceId(), log.getSpanId(), log.getAction(),
                log.getUsername(), log.getUserRole(), log.getIpAddress(), log.getDeviceInfo(),
                log.getHttpMethod(), log.getEndpoint(), log.getStatusCode(),
                log.getResponseTimeMs(), log.getMessage(), log.getErrorType(),
                log.getErrorLocation(), log.getErrorMessage(), log.getCreatedAt());
    }
}
