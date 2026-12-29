package com.EMS.ems.service;

import com.EMS.ems.dto.LeaveApplicationResponse;
import com.EMS.ems.dto.LeaveBalanceResponse;
import com.EMS.ems.entity.*;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.LeaveApplicationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveQueryService {
    private final EmployeeRepository employeeRepository;
    private final LeaveApplicationRepository leaveRepository;
    private final LeaveBalanceService balanceService;

    public LeaveQueryService(
            EmployeeRepository employeeRepository,
            LeaveApplicationRepository leaveRepository,
            LeaveBalanceService balanceService) {
        this.employeeRepository = employeeRepository;
        this.leaveRepository = leaveRepository;
        this.balanceService = balanceService;
    }

    @Transactional(readOnly = true)
    public Page<LeaveApplicationResponse> getMyLeaves(
            String username,
            Pageable pageable
    ) {
        Employee employee = employeeRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee account not found"));

        return leaveRepository
                .findByEmployee_Id(employee.getId(), pageable)
                .map(LeaveApplicationResponse::from);
    }

    @Transactional
    public LeaveBalanceResponse getMyBalance(
            String username,
            int year
    ) {
        Employee employee = employeeRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee account not found"));

        EmployeeLeaveBalance balance = balanceService.getOrCreate(employee, year);

        return LeaveBalanceResponse.from(balance);
    }

    @Transactional(readOnly = true)
    public Page<LeaveApplicationResponse> getApplications(
            LeaveStatus status,
            Pageable pageable
    ) {
        Page<LeaveApplication> applications =
                status == null
                        ? leaveRepository.findAll(pageable)
                        : leaveRepository.findByStatus(status, pageable);

        return applications.map(LeaveApplicationResponse::from);
    }
}
