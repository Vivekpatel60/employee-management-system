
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
<<<<<<< HEAD
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.List;
import java.util.Map;
=======
import java.util.List;
>>>>>>> origin/main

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
<<<<<<< HEAD
            @RequestParam Map<String, String> query
    ) {
        // Query parameter names are matched without regard to case. This also
        // makes `firstname` equivalent to the documented `firstName` spelling.
        Long id = parse(query, "id", Long::valueOf);
        String username = value(query, "username");
        String firstName = value(query, "firstname");
        String lastName = value(query, "lastname");
        String email = value(query, "email");
        String phone = value(query, "phone");
        String role = value(query, "role");
        Boolean enabled = parse(query, "enabled", EmployeeController::parseBoolean);
        String keyword = value(query, "keyword");
        LocalDate dateOfBirth = parse(query, "dateofbirth", LocalDate::parse);
        Integer birthYear = parse(query, "birthyear", Integer::valueOf);
        LocalDate dobFrom = parse(query, "dobfrom", LocalDate::parse);
        LocalDate dobTo = parse(query, "dobto", LocalDate::parse);

        Role parsedRole = null;
        if (role != null && !role.isBlank()) {
            try {
                parsedRole = Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new com.EMS.ems.exception.BusinessRuleViolationException(
                        "Unsupported role filter.");
            }
        }
=======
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
>>>>>>> origin/main

        List<EmployeeResponse> employees =
                employeeService.searchEmployees(
                        id,
                        username,
                        firstName,
                        lastName,
                        email,
                        phone,
<<<<<<< HEAD
                        parsedRole,
=======
                        role,
>>>>>>> origin/main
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

<<<<<<< HEAD
    private static String value(Map<String, String> query, String name) {
        return query.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private static <T> T parse(
            Map<String, String> query,
            String name,
            java.util.function.Function<String, T> parser
    ) {
        String raw = value(query, name);
        if (raw == null || raw.isBlank()) return null;
        try {
            return parser.apply(raw.trim());
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            throw new com.EMS.ems.exception.BusinessRuleViolationException(
                    "Invalid value for filter '" + name + "'.");
        }
    }

    private static Boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        throw new IllegalArgumentException("Expected true or false");
    }

=======
>>>>>>> origin/main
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
