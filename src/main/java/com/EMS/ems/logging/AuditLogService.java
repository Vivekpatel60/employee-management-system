
package com.EMS.ems.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import org.springframework.data.domain.PageRequest;
import com.EMS.ems.dto.ErrorAuditResponse;
import com.EMS.ems.dto.AuditLogResponse;
import org.springframework.data.domain.Page;
import java.util.List;
import org.springframework.data.domain.Sort;

@Service
public class AuditLogService {

    private static final Logger logger =
            LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Save a new audit record
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAuditLog(AuditLog auditLog) {

        try {

            auditLogRepository.save(auditLog);

            logger.debug(
                    "Audit record saved. Action: {}, Trace ID: {}",
                    auditLog.getAction(),
                    auditLog.getTraceId()
            );

        } catch (DataAccessException ex) {

            logger.error(
                    "Database error while saving audit record. " +
                            "Action: {}, Trace ID: {}",
                    auditLog.getAction(),
                    auditLog.getTraceId(),
                    ex.getClass().getSimpleName()
            );

        } catch (RuntimeException ex) {

            logger.error(
                    "Unexpected error while saving audit record. Trace ID: {} ErrorName: {}",
                    auditLog.getTraceId(),
                    ex.getClass().getSimpleName()
            );
        }
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByUsername(String username) {
        return auditLogRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByAction(AuditAction action) {
        return auditLogRepository.findByAction(action);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByTraceId(String traceId) {
        return auditLogRepository.findByTraceId(traceId);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByEndpoint(String endpoint) {
        return auditLogRepository.findByEndpoint(endpoint);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByStatusCode(Integer statusCode) {
        return auditLogRepository.findByStatusCode(statusCode);
    }

    @Transactional(readOnly = true)
    public Page<ErrorAuditResponse> getRecentErrors(int page, int size) {
        return auditLogRepository
                .findByStatusCodeGreaterThanEqualOrderByCreatedAtDesc(
                        400, PageRequest.of(page, size,
                                Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(ErrorAuditResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getRecentAuditLogs(int page, int size) {
        return auditLogRepository.findAll(PageRequest.of(page, size,
                        Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(AuditLogResponse::from);
    }
}
