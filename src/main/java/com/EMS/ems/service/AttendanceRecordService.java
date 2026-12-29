package com.EMS.ems.service;

import com.EMS.ems.dto.AttendanceMarkRequest;
import com.EMS.ems.dto.AttendanceResponse;
import com.EMS.ems.entity.*;
import com.EMS.ems.repository.AttendanceRecordRepository;
import com.EMS.ems.repository.CompanyCalendarDayRepository;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.LeaveApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Owns employee attendance recording and attendance reads. */
@Service
public class AttendanceRecordService {
    private final CompanyCalendarDayRepository calendarRepository;
    private final AttendanceRecordRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveApplicationRepository leaveApplicationRepository;

    public AttendanceRecordService(
            CompanyCalendarDayRepository calendarRepository,
            AttendanceRecordRepository attendanceRepository,
            EmployeeRepository employeeRepository,
            LeaveApplicationRepository leaveApplicationRepository) {
        this.calendarRepository = calendarRepository;
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.leaveApplicationRepository = leaveApplicationRepository;
    }

    @Transactional
    public AttendanceResponse markAttendance(
            Long employeeId, LocalDate date, String adminUsername, AttendanceMarkRequest request) {
        if (request == null || request.status() == null) {
            throw new IllegalArgumentException("Attendance status is required.");
        }
        CompanyCalendarDay calendarDay = calendarRepository.findByCalendarDate(date)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The company calendar has not been configured for " + date));
        if (!calendarDay.isWorkingDay()) {
            throw new IllegalArgumentException("Attendance cannot be marked on a non-working day.");
        }
        if (request.status() == AttendanceStatus.ON_LEAVE) {
            throw new IllegalArgumentException(
                    "ON_LEAVE attendance is managed through approved leave applications.");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));
        boolean hasApprovedLeave = leaveApplicationRepository
                .existsByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employeeId, LeaveStatus.APPROVED, date, date);
        if (hasApprovedLeave) {
            throw new IllegalArgumentException(
                    "Attendance cannot be changed because this employee has an approved leave for " + date);
        }
        Employee admin = employeeRepository.findByUsernameIgnoreCase(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Admin account not found."));

        AttendanceRecord record = attendanceRepository
                .findByEmployee_IdAndAttendanceDate(employeeId, date)
                .orElseGet(AttendanceRecord::new);
        if (record.getStatus() == AttendanceStatus.ON_LEAVE) {
            throw new IllegalArgumentException(
                    "This attendance record is managed by the leave management system.");
        }
        record.setEmployee(employee);
        record.setAttendanceDate(date);
        record.setStatus(request.status());
        record.setRemarks(request.remarks());
        record.setMarkedBy(admin);
        return AttendanceResponse.from(attendanceRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMonthlyAttendance(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return attendanceRepository.findByAttendanceDateBetweenOrderByAttendanceDateAsc(
                        yearMonth.atDay(1), yearMonth.atEndOfMonth())
                .stream().map(AttendanceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyMonthlyAttendance(String username, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        Employee employee = employeeRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("Employee account not found."));
        return attendanceRepository.findByEmployee_IdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
                        employee.getId(), yearMonth.atDay(1), yearMonth.atEndOfMonth())
                .stream().map(AttendanceResponse::from).toList();
    }
}
