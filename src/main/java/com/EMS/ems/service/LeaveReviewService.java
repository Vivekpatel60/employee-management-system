package com.EMS.ems.service;

import com.EMS.ems.dto.LeaveApplicationResponse;
import com.EMS.ems.dto.LeaveReviewRequest;
import com.EMS.ems.entity.*;
import com.EMS.ems.repository.AttendanceRecordRepository;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.LeaveApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaveReviewService {
    private final EmployeeRepository employeeRepository;
    private final LeaveApplicationRepository leaveRepository;
    private final LeaveBalanceService balanceService;
    private final LeaveCalendarPolicy calendarPolicy;
    private final AttendanceRecordRepository attendanceRepository;

    public LeaveReviewService(
            EmployeeRepository employeeRepository,
            LeaveApplicationRepository leaveRepository,
            LeaveBalanceService balanceService,
            LeaveCalendarPolicy calendarPolicy,
            AttendanceRecordRepository attendanceRepository) {
        this.employeeRepository = employeeRepository;
        this.leaveRepository = leaveRepository;
        this.balanceService = balanceService;
        this.calendarPolicy = calendarPolicy;
        this.attendanceRepository = attendanceRepository;
    }

    @Transactional
    public LeaveApplicationResponse approveLeave(
            Long leaveId,
            String adminUsername,
            LeaveReviewRequest request
    ) {
        Employee admin = employeeRepository.findByUsernameIgnoreCase(adminUsername)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin account not found"));

        LeaveApplication leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leave application not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending leave applications can be approved");
        }

        if (leave.getEmployee().getId().equals(admin.getId())) {
            throw new IllegalArgumentException(
                    "You cannot approve your own leave application");
        }

        List<CompanyCalendarDay> calendarDays = calendarPolicy.getConfiguredCalendar(
                leave.getStartDate(),
                leave.getEndDate()
        );

        int actualWorkingDays = (int) calendarDays.stream()
                .filter(CompanyCalendarDay::isWorkingDay)
                .count();

        if (actualWorkingDays != leave.getRequestedDays()) {
            throw new IllegalStateException(
                    "The company calendar has changed since this leave was applied. " +
                            "Please review the application again.");
        }

        /*
         * Do not overwrite existing attendance records.
         * Admin must resolve existing attendance before approving leave.
         */
        for (CompanyCalendarDay calendarDay : calendarDays) {
            if (!calendarDay.isWorkingDay()) {
                continue;
            }

            boolean attendanceExists = attendanceRepository
                    .existsByEmployee_IdAndAttendanceDate(
                            leave.getEmployee().getId(),
                            calendarDay.getCalendarDate()
                    );

            if (attendanceExists) {
                throw new IllegalStateException(
                        "Attendance already exists for " +
                                calendarDay.getCalendarDate() +
                                ". Resolve that attendance record before approving this leave."
                );
            }
        }

        int paidDays = Boolean.TRUE.equals(leave.getPaidLeaveEligible())
                ? balanceService.allocatePaidDays(
                        leave.getEmployee(), leave.getStartDate().getYear(), leave.getRequestedDays())
                : 0;

        int unpaidDays = leave.getRequestedDays() - paidDays;

        /*
         * Create system-managed ON_LEAVE attendance records.
         */
        List<AttendanceRecord> recordsToSave = new ArrayList<>();

        for (CompanyCalendarDay calendarDay : calendarDays) {
            if (!calendarDay.isWorkingDay()) {
                continue;
            }

            AttendanceRecord record = new AttendanceRecord();

            record.setEmployee(leave.getEmployee());
            record.setAttendanceDate(calendarDay.getCalendarDate());
            record.setStatus(AttendanceStatus.ON_LEAVE);
            record.setRemarks("Approved leave application #" + leaveId);
            record.setMarkedBy(admin);

            recordsToSave.add(record);
        }

        attendanceRepository.saveAll(recordsToSave);

        leave.setPaidLeaveDays(paidDays);
        leave.setUnpaidLeaveDays(unpaidDays);
        leave.setStatus(LeaveStatus.APPROVED);
        leave.setAdminRemark(request.remark().trim());
        leave.setReviewedBy(admin);
        leave.setReviewedAt(java.time.Instant.now());

        return LeaveApplicationResponse.from(
                leaveRepository.save(leave)
        );
    }

    @Transactional
    public LeaveApplicationResponse rejectLeave(
            Long leaveId,
            String adminUsername,
            LeaveReviewRequest request
    ) {
        Employee admin = employeeRepository.findByUsernameIgnoreCase(adminUsername)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin account not found"));

        LeaveApplication leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leave application not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending leave applications can be rejected");
        }

        if (leave.getEmployee().getId().equals(admin.getId())) {
            throw new IllegalArgumentException(
                    "You cannot review your own leave application");
        }

        leave.setStatus(LeaveStatus.REJECTED);
        leave.setAdminRemark(request.remark().trim());
        leave.setReviewedBy(admin);
        leave.setReviewedAt(java.time.Instant.now());

        return LeaveApplicationResponse.from(
                leaveRepository.save(leave)
        );
    }
}
