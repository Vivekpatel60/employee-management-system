
package com.EMS.ems.controller;

import com.EMS.ems.entity.Role;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.ErrorAuditResponse;
import com.EMS.ems.dto.AuditLogResponse;
import com.EMS.ems.logging.AuditLogService;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.service.SetupService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    public ApiResponse<List<EmployeeResponse>> getAllEmployees() {

        List<EmployeeResponse> employees = employeeRepository.findAll().stream()
                .map(EmployeeResponse::from).toList();
        return ApiResponse.success(200, "Employees fetched successfully", employees);
    }

    @GetMapping("/errors")
    public ApiResponse<List<ErrorAuditResponse>> getRecentErrors(
            @RequestParam(defaultValue = "50") int limit) {
        return ApiResponse.success(200, "Recent request diagnostics fetched successfully",
                auditLogService.getRecentErrors(limit));
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLogResponse>> getRecentAuditLogs(
            @RequestParam(defaultValue = "50") int limit) {
        return ApiResponse.success(200, "Recent audit records fetched successfully",
                auditLogService.getRecentAuditLogs(limit));
    }
}
