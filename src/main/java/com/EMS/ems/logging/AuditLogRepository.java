
package com.EMS.ems.logging;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUsername(String username);

    List<AuditLog> findByAction(AuditAction action);

    List<AuditLog> findByTraceId(String traceId);

    List<AuditLog> findByEndpoint(String endpoint);

    List<AuditLog> findByStatusCode(Integer statusCode);
}
