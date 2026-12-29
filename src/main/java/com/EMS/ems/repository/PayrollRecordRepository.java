
package com.EMS.ems.repository;

import com.EMS.ems.entity.PayrollRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayrollRecordRepository
        extends JpaRepository<PayrollRecord, Long> {

    Optional<PayrollRecord> findByEmployee_IdAndPayrollYearAndPayrollMonth(
            Long employeeId, Integer year, Integer month
    );

    List<PayrollRecord> findByPayrollYearAndPayrollMonth(
            Integer year, Integer month
    );

    List<PayrollRecord> findByEmployee_IdOrderByPayrollYearDescPayrollMonthDesc(
            Long employeeId
    );
}
