
package com.EMS.ems.logging;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
<<<<<<< HEAD
import org.springframework.data.domain.Pageable;
=======
>>>>>>> origin/main

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Find all audit records of a particular user
    List<AuditLog> findByUsername(String username);

    // Find all records of a particular action
    List<AuditLog> findByAction(AuditAction action);

    // Find all records associated with a trace ID
    List<AuditLog> findByTraceId(String traceId);

    // Find all records associated with an endpoint
    List<AuditLog> findByEndpoint(String endpoint);

    // Find all records for a particular HTTP status
    List<AuditLog> findByStatusCode(Integer statusCode);
<<<<<<< HEAD

    List<AuditLog> findByStatusCodeGreaterThanEqualOrderByCreatedAtDesc(
            Integer statusCode, Pageable pageable);
=======
>>>>>>> origin/main
}
