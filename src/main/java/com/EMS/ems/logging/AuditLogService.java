
package com.EMS.ems.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
<<<<<<< HEAD
import org.springframework.data.domain.PageRequest;
import com.EMS.ems.dto.ErrorAuditResponse;
=======
>>>>>>> origin/main

@Service
public class AuditLogService {

    private static final Logger logger =
            LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Save a new audit record
    public void saveAuditLog(AuditLog auditLog) {

        try {

            auditLogRepository.save(auditLog);

            logger.debug(
<<<<<<< HEAD
                    "Audit record saved. Action: {}, Trace ID: {}",
                    auditLog.getAction(),
=======
                    "Audit record saved. Action: {}, User: {}, Trace ID: {}",
                    auditLog.getAction(),
                    auditLog.getUsername(),
>>>>>>> origin/main
                    auditLog.getTraceId()
            );

        } catch (DataAccessException ex) {

            logger.error(
                    "Database error while saving audit record. " +
<<<<<<< HEAD
                            "Action: {}, Trace ID: {}",
                    auditLog.getAction(),
                    auditLog.getTraceId(),
                    ex.getClass().getSimpleName()
=======
                            "Action: {}, User: {}, Trace ID: {}",
                    auditLog.getAction(),
                    auditLog.getUsername(),
                    auditLog.getTraceId(),
                    ex
>>>>>>> origin/main
            );

        } catch (RuntimeException ex) {

            logger.error(
<<<<<<< HEAD
                    "Unexpected error while saving audit record. Trace ID: {} ErrorName: {}",
                    auditLog.getTraceId(),
                    ex.getClass().getSimpleName()
=======
                    "Unexpected error while saving audit record. Trace ID: {}",
                    auditLog.getTraceId(),
                    ex
>>>>>>> origin/main
            );
        }
    }

    // Retrieve all audit records
    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    // Retrieve audit records by username
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByUsername(String username) {
        return auditLogRepository.findByUsername(username);
    }

    // Retrieve audit records by action
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByAction(AuditAction action) {
        return auditLogRepository.findByAction(action);
    }

    // Retrieve audit records by trace ID
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByTraceId(String traceId) {
        return auditLogRepository.findByTraceId(traceId);
    }

    // Retrieve audit records by endpoint
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByEndpoint(String endpoint) {
        return auditLogRepository.findByEndpoint(endpoint);
    }

    // Retrieve audit records by HTTP status
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByStatusCode(Integer statusCode) {
        return auditLogRepository.findByStatusCode(statusCode);
    }
<<<<<<< HEAD

    @Transactional(readOnly = true)
    public List<ErrorAuditResponse> getRecentErrors(int requestedLimit) {
        int limit = Math.clamp(requestedLimit, 1, 200);
        return auditLogRepository
                .findByStatusCodeGreaterThanEqualOrderByCreatedAtDesc(
                        400, PageRequest.of(0, limit))
                .stream()
                .map(ErrorAuditResponse::from)
                .toList();
    }
=======
>>>>>>> origin/main
}
