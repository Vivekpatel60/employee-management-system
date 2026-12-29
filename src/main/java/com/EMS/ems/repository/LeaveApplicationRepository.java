package com.EMS.ems.repository;

import com.EMS.ems.entity.LeaveApplication;
import com.EMS.ems.entity.LeaveStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaveApplicationRepository
        extends JpaRepository<LeaveApplication, Long> {

    Page<LeaveApplication> findByEmployee_Id(
            Long employeeId,
            Pageable pageable
    );

    Page<LeaveApplication> findByStatus(
            LeaveStatus status,
            Pageable pageable
    );
    List<LeaveApplication>
    findByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId,
            LeaveStatus status,
            LocalDate endDate,
            LocalDate startDate
    );
    Optional<LeaveApplication> findByIdAndEmployee_Id(
            Long id,
            Long employeeId
    );


    boolean existsByEmployee_IdAndStatus(
            Long employeeId,
            LeaveStatus status
    );
    boolean existsByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId,
            LeaveStatus status,
            java.time.LocalDate endDate,
            java.time.LocalDate startDate
    );
}