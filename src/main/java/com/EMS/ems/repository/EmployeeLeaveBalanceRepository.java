package com.EMS.ems.repository;

import com.EMS.ems.entity.EmployeeLeaveBalance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface EmployeeLeaveBalanceRepository
        extends JpaRepository<EmployeeLeaveBalance, Long> {

    Optional<EmployeeLeaveBalance> findByEmployee_IdAndLeaveYear(
            Long employeeId,
            Integer leaveYear
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT balance
        FROM EmployeeLeaveBalance balance
        WHERE balance.employee.id = :employeeId
        AND balance.leaveYear = :year
    """)
    Optional<EmployeeLeaveBalance> findByEmployeeAndYearForUpdate(
            @Param("employeeId") Long employeeId,
            @Param("year") Integer year
    );
}