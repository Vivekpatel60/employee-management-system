
package com.EMS.ems.controller;

import com.EMS.ems.entity.Role;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.ErrorAuditResponse;
import com.EMS.ems.dto.AuditLogResponse;
import com.EMS.ems.dto.PagedResponse;
import com.EMS.ems.logging.AuditLogService;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.service.SetupService;

import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.EMS.ems.exception.BusinessRuleViolationException;

import java.util.Map;

@RestController
@RequestMapping("/api/superuser")
public class SuperuserController {

    private final EmployeeRepository employeeRepository;
    private final SetupService setupService;
    private final AuditLogService auditLogService;

    public SuperuserController(
            EmployeeRepository employeeRepository,
            SetupService setupService,
            AuditLogService auditLogService
    ) {
        this.employeeRepository = employeeRepository;
        this.setupService = setupService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {

        return ApiResponse.success(200, "Superuser dashboard fetched successfully", Map.of(
                "message", "Welcome to Superuser Dashboard",
                "setupCompleted", setupService.isSetupCompleted(),
                "totalEmployees", employeeRepository.count(),
                "totalSuperusers",
                employeeRepository.countByRole(Role.SUPERUSER),
                "totalAdmins",
                employeeRepository.countByRole(Role.ADMIN),
                "totalRegularEmployees",
                employeeRepository.countByRole(Role.EMPLOYEE)
        ));
    }

    @GetMapping("/employees")
    public ApiResponse<PagedResponse<EmployeeResponse>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        validatePage(page, size);
        var employees = employeeRepository.findAll(PageRequest.of(page, size,
                        Sort.by(Sort.Direction.ASC, "id")))
                .map(EmployeeResponse::from);
        return ApiResponse.success(200, "Employees fetched successfully",
                PagedResponse.from(employees));
    }

    @GetMapping("/errors")
    public ApiResponse<PagedResponse<ErrorAuditResponse>> getRecentErrors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        validatePage(page, size);
        return ApiResponse.success(200, "Recent request diagnostics fetched successfully",
                PagedResponse.from(auditLogService.getRecentErrors(page, size)));
    }

    @GetMapping("/audit-logs")
    public ApiResponse<PagedResponse<AuditLogResponse>> getRecentAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        validatePage(page, size);
        return ApiResponse.success(200, "Recent audit records fetched successfully",
                PagedResponse.from(auditLogService.getRecentAuditLogs(page, size)));
    }

    private static void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessRuleViolationException(
                    "Page must be zero or greater and size must be between 1 and 100.");
        }
    }
}
