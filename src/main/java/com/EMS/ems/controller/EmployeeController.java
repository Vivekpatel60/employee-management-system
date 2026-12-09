
package com.EMS.ems.controller;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Provides employee create, search, read, update, and delete API routes. */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /** Checks whether the current caller may assign administrator privileges. */
    private boolean isSuperuser(Authentication authentication) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_SUPERUSER"));
    }

    /** Creates an employee and delegates uniqueness and role checks to the service. */
    @PostMapping
    public ResponseEntity<?> register(
            @Valid @RequestBody EmployeeRequest request,
            Authentication authentication
    ) {

        try {

            EmployeeResponse employee = employeeService.register(
                    request,
                    isSuperuser(authentication)
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(201, "Employee created successfully", employee));

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, ex.getMessage()));
        }
    }

    /**
     * Lists employees, optionally filtering by any combination of existing fields.
     * Text values use partial matching; role and enabled use exact matching.
     * Example: /api/employees?role=ADMIN&enabled=true&keyword=lee
     * @param id exact employee ID filter
     * @param username partial, case-insensitive username filter
     * @param firstName partial, case-insensitive first-name filter
     * @param lastName partial, case-insensitive last-name filter
     * @param email partial, case-insensitive email filter
     * @param phone partial, case-insensitive phone filter
     * @param role exact role filter such as ADMIN
     * @param enabled exact active-state filter, including false
     * @param keyword partial search across username, names, email, and phone
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) com.EMS.ems.entity.Role role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword
    ) {
        List<EmployeeResponse> employees = employeeService.searchEmployees(
                id, username, firstName, lastName, email, phone, role, enabled, keyword);
        // An empty search is still a successful search; return an empty array instead of 404.
        String message = employees.isEmpty()
                ? "No employees found"
                : "Employees retrieved successfully";
        return ResponseEntity.ok(ApiResponse.success(200, message, employees));
    }

    /** Finds an employee by ID and returns only fields included in the response DTO. */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Employee retrieved successfully", employeeService.getEmployee(id)));
    }

    /** Looks up the current employee using the authenticated username. */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeResponse>> myProfile(
            Authentication authentication
    ) {

        return ResponseEntity.ok(ApiResponse.success(200, "Profile retrieved successfully", employeeService.getByUsername(authentication.getName())));
    }

    /** Updates an employee after service-level uniqueness and role checks. */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request,
            Authentication authentication
    ) {

        try {

            EmployeeResponse updated = employeeService.update(
                    id,
                    request,
                    isSuperuser(authentication)
            );

            return ResponseEntity.ok(ApiResponse.success(200, "Employee updated successfully", updated));

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, ex.getMessage()));
        }
    }

    /** Deletes an employee by ID and reports not found when the row is absent. */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(
            @PathVariable Long id
    ) {

        try {

            employeeService.delete(id);

            return ResponseEntity.ok(ApiResponse.success(200, "Employee deleted successfully", null));

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, ex.getMessage()));
        }
    }
}
