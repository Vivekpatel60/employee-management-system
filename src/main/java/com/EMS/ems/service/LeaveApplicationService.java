package com.EMS.ems.service;

import com.EMS.ems.dto.LeaveApplicationRequest;
import com.EMS.ems.dto.LeaveApplicationResponse;
import com.EMS.ems.entity.*;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.LeaveApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class LeaveApplicationService {
    private static final int REQUIRED_ADVANCE_DAYS = 7;
    private final EmployeeRepository employeeRepository;
    private final LeaveApplicationRepository leaveRepository;
    private final LeaveCalendarPolicy calendarPolicy;

    public LeaveApplicationService(
            EmployeeRepository employeeRepository,
            LeaveApplicationRepository leaveRepository,
            LeaveCalendarPolicy calendarPolicy) {
        this.employeeRepository = employeeRepository;
        this.leaveRepository = leaveRepository;
        this.calendarPolicy = calendarPolicy;
    }

    @Transactional
    public LeaveApplicationResponse applyLeave(
            String username,
            LeaveApplicationRequest request
    ) {
        Employee employee = employeeRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee account not found"));

        LocalDate today = LocalDate.now();

        if (request.startDate().isBefore(today)) {
            throw new IllegalArgumentException(
                    "Leave cannot be applied for a past date");
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "Leave end date cannot be before start date");
        }

        if (request.startDate().getYear() != request.endDate().getYear()) {
            throw new IllegalArgumentException(
                    "Please submit separate leave applications for different calendar years");
        }

        int requestedDays = calendarPolicy.countWorkingDays(
                request.startDate(),
                request.endDate()
        );

        if (requestedDays == 0) {
            throw new IllegalArgumentException(
                    "The selected dates do not contain any working days");
        }

        boolean overlapping = leaveRepository
                .existsByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employee.getId(),
                        LeaveStatus.PENDING,
                        request.endDate(),
                        request.startDate()
                )
                || leaveRepository
                .existsByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employee.getId(),
                        LeaveStatus.APPROVED,
                        request.endDate(),
                        request.startDate()
                );

        if (overlapping) {
            throw new IllegalArgumentException(
                    "You already have a pending or approved leave application for these dates");
        }

        int advanceNoticeDays = (int) ChronoUnit.DAYS.between(
                today,
                request.startDate()
        );

        boolean paidEligible =
                advanceNoticeDays >= REQUIRED_ADVANCE_DAYS;

        LeaveApplication leave = new LeaveApplication();

        leave.setEmployee(employee);
        leave.setStartDate(request.startDate());
        leave.setEndDate(request.endDate());
        leave.setReason(request.reason().trim());
        leave.setRequestedDays(requestedDays);
        leave.setAdvanceNoticeDays(advanceNoticeDays);
        leave.setPaidLeaveEligible(paidEligible);
        leave.setStatus(LeaveStatus.PENDING);
        leave.setPaidLeaveDays(0);
        leave.setUnpaidLeaveDays(0);

        return LeaveApplicationResponse.from(
                leaveRepository.save(leave)
        );
    }
}
