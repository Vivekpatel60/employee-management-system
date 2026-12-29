package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.entity.Role;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final EmployeeRepository employeeRepository;

    public AdminController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Long>> dashboard() {
        return ApiResponse.success(200, "Admin dashboard fetched successfully", Map.of(
                "totalAccounts", employeeRepository.count(),
                "admins", employeeRepository.countByRole(Role.ADMIN),
                "employees", employeeRepository.countByRole(Role.EMPLOYEE)
        ));
    }
}
