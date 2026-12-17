
package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Role;
import com.EMS.ems.logging.AuditAction;
import com.EMS.ems.logging.AuditLog;
import com.EMS.ems.logging.AuditLogService;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.service.EmployeeService;
import com.EMS.ems.service.SetupService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/superuser")
public class SuperuserController {

    private final EmployeeRepository employeeRepository;
    private final EmployeeService employeeService;
    private final AuditLogService auditLogService;
    private final SetupService setupService;

    public SuperuserController(
            EmployeeRepository employeeRepository,
            EmployeeService employeeService,
            AuditLogService auditLogService,
            SetupService setupService
    ) {
        this.employeeRepository = employeeRepository;
        this.employeeService = employeeService;
        this.auditLogService = auditLogService;
        this.setupService = setupService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {

        return ApiResponse.success(200, "Dashboard retrieved successfully", Map.of(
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
        return ApiResponse.success(200, "Employees retrieved successfully",
                employeeService.getAllEmployees());
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLog>> getAllAuditLogs() {
        return ApiResponse.success(200, "Audit logs retrieved successfully",
                auditLogService.getAllAuditLogs());
    }

    @GetMapping("/audit-logs/by-username/{username}")
    public ApiResponse<List<AuditLog>> getAuditLogsByUsername(
            @PathVariable String username
    ) {
        return ApiResponse.success(200, "Audit logs retrieved successfully",
                auditLogService.getAuditLogsByUsername(username));
    }

    @GetMapping("/audit-logs/by-action/{action}")
    public ApiResponse<List<AuditLog>> getAuditLogsByAction(
            @PathVariable AuditAction action
    ) {
        return ApiResponse.success(200, "Audit logs retrieved successfully",
                auditLogService.getAuditLogsByAction(action));
    }

    @GetMapping("/audit-logs/by-trace/{traceId}")
    public ApiResponse<List<AuditLog>> getAuditLogsByTraceId(
            @PathVariable String traceId
    ) {
        return ApiResponse.success(200, "Audit logs retrieved successfully",
                auditLogService.getAuditLogsByTraceId(traceId));
    }

    @GetMapping("/audit-logs/by-endpoint")
    public ApiResponse<List<AuditLog>> getAuditLogsByEndpoint(
            @RequestParam String endpoint
    ) {
        return ApiResponse.success(200, "Audit logs retrieved successfully",
                auditLogService.getAuditLogsByEndpoint(endpoint));
    }

    @GetMapping("/audit-logs/by-status/{statusCode}")
    public ApiResponse<List<AuditLog>> getAuditLogsByStatusCode(
            @PathVariable Integer statusCode
    ) {
        return ApiResponse.success(200, "Audit logs retrieved successfully",
                auditLogService.getAuditLogsByStatusCode(statusCode));
    }
}
