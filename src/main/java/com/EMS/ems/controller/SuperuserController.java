
package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Role;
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

    public SuperuserController(
            EmployeeRepository employeeRepository,
            SetupService setupService
    ) {
        this.employeeRepository = employeeRepository;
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
        List<EmployeeResponse> employees = employeeRepository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();

        return ApiResponse.success(200, "Employees retrieved successfully", employees);
    }
}
