
package com.EMS.ems.repository;

import com.EMS.ems.entity.AttendanceRecord;
import com.EMS.ems.entity.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public interface AttendanceRecordRepository
        extends JpaRepository<AttendanceRecord, Long> {

    Optional<AttendanceRecord> findByEmployee_IdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate
    );
    

    List<AttendanceRecord> findByEmployee_IdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate
    );
    List<AttendanceRecord> findByAttendanceDateBetweenOrderByAttendanceDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );
    Page<AttendanceRecord> findByAttendanceDateBetween(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    long countByEmployee_IdAndAttendanceDateBetweenAndStatus(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate,
            AttendanceStatus status
    );

    long countByEmployee_IdAndAttendanceDateBetween(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByEmployee_IdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate
    );
}
