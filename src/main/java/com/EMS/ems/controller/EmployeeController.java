
package com.EMS.ems.controller;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.entity.Role;
import com.EMS.ems.service.EmployeeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    private boolean isSuperuser(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_SUPERUSER"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> register(
            @Valid @RequestBody EmployeeRequest request,
            Authentication authentication
    ) {

        EmployeeResponse employee = employeeService.register(
                request,
                isSuperuser(authentication)
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED.value(), "Employee registered successfully", employee));
    }

    // GET ALL EMPLOYEES + ADVANCED SEARCH

    @GetMapping
    public ApiResponse<List<EmployeeResponse>> getAllEmployees(
            @RequestParam(required = false) @Positive(message = "Employee ID must be positive") Long id,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword
    ) {

        boolean noFilters = id == null
                && isBlank(username)
                && isBlank(firstName)
                && isBlank(lastName)
                && isBlank(email)
                && isBlank(phone)
                && role == null
                && enabled == null
                && isBlank(keyword);

        if (noFilters) {
            return ApiResponse.success(200, "Employees retrieved successfully",
                    employeeService.getAllEmployees());
        }

        List<EmployeeResponse> employees = employeeService.searchEmployees(
                id,
                username,
                firstName,
                lastName,
                email,
                phone,
                role,
                enabled,
                keyword
        );
        return ApiResponse.success(200, "Employees retrieved successfully", employees);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @GetMapping("/{id}")
    public ApiResponse<EmployeeResponse> getEmployee(
            @PathVariable @Positive(message = "Employee ID must be positive") Long id
    ) {

        return ApiResponse.success(200, "Employee retrieved successfully", employeeService.getEmployee(id));
    }

    @GetMapping("/me")
    public ApiResponse<EmployeeResponse> myProfile(
            Authentication authentication
    ) {

        return ApiResponse.success(200, "Profile retrieved successfully",
                employeeService.getByUsername(authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable @Positive(message = "Employee ID must be positive") Long id,
            @Valid @RequestBody EmployeeRequest request,
            Authentication authentication
    ) {

        EmployeeResponse updated = employeeService.update(
                id,
                request,
                isSuperuser(authentication)
        );

        return ResponseEntity.ok(ApiResponse.success(200, "Employee updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable @Positive(message = "Employee ID must be positive") Long id
    ) {

        employeeService.delete(id);

        return ResponseEntity.ok(ApiResponse.success(200, "Employee deleted successfully", null));
    }
}
