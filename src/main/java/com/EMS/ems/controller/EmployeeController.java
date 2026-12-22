
package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Role;
import com.EMS.ems.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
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

    // Register employee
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
                .body(ApiResponse.success(
                        HttpStatus.CREATED.value(),
                        "Employee registered successfully",
                        employee
                ));
    }

    // Get all employees + advanced search
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) LocalDate dateOfBirth,
            @RequestParam(required = false) Integer birthYear,
            @RequestParam(required = false) LocalDate dobFrom,
            @RequestParam(required = false) LocalDate dobTo
    ) {

        List<EmployeeResponse> employees =
                employeeService.searchEmployees(
                        id,
                        username,
                        firstName,
                        lastName,
                        email,
                        phone,
                        role,
                        enabled,
                        keyword,
                        dateOfBirth,
                        birthYear,
                        dobFrom,
                        dobTo
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Employees fetched successfully",
                        employees
                )
        );
    }

    // Get employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployee(
            @PathVariable Long id
    ) {

        EmployeeResponse employee = employeeService.getEmployee(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Employee fetched successfully",
                        employee
                )
        );
    }

    // Get logged-in employee profile
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeResponse>> myProfile(
            Authentication authentication
    ) {

        EmployeeResponse employee = employeeService.getByUsername(
                authentication.getName()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Profile fetched successfully",
                        employee
                )
        );
    }

    // Update employee
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request,
            Authentication authentication
    ) {

        EmployeeResponse updated = employeeService.update(
                id,
                request,
                isSuperuser(authentication)
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Employee updated successfully",
                        updated
                )
        );
    }

    // Delete employee
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable Long id
    ) {

        employeeService.delete(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Employee deleted successfully",
                        null
                )
        );
    }
}
