
package com.EMS.ems.logging;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUsername(String username);
    List<AuditLog> findByAction(AuditAction action);
    List<AuditLog> findByTraceId(String traceId);
    List<AuditLog> findByEndpoint(String endpoint);
    List<AuditLog> findByStatusCode(Integer statusCode);

    Page<AuditLog> findByStatusCodeGreaterThanEqualOrderByCreatedAtDesc(
            Integer statusCode, Pageable pageable);
}
