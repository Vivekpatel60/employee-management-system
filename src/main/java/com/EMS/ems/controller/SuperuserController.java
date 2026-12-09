
package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Role;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.service.EmployeeService;
import com.EMS.ems.service.SetupService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Provides dashboard totals and employee search routes for superusers. */
@RestController
@RequestMapping("/api/superuser")
public class SuperuserController {

    private final EmployeeRepository employeeRepository;
    private final SetupService setupService;
    private final EmployeeService employeeService;

    public SuperuserController(
            EmployeeRepository employeeRepository,
            SetupService setupService,
            EmployeeService employeeService
    ) {
        this.employeeRepository = employeeRepository;
        this.setupService = setupService;
        this.employeeService = employeeService;
    }

    /** Returns setup state and employee totals grouped by role. */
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

    /**
     * Uses the same optional Criteria API filters as the regular employee search endpoint.
     * Each supplied field filter narrows results; keyword searches across text fields.
     */
    @GetMapping("/employees")
    public ApiResponse<List<EmployeeResponse>> getAllEmployees(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword
    ) {
        List<EmployeeResponse> employees = employeeService.searchEmployees(
                id, username, firstName, lastName, email, phone, role, enabled, keyword);
        // No matches are represented as HTTP 200 with an empty data array.
        String message = employees.isEmpty()
                ? "No employees found"
                : "Employees retrieved successfully";
        return ApiResponse.success(200, message, employees);
    }
}
