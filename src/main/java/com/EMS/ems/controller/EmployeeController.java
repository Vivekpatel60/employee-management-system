
package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeUpdateRequest;
import com.EMS.ems.dto.EmployeePatchRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.PagedResponse;
import com.EMS.ems.entity.Role;
import com.EMS.ems.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "username", "firstName", "lastName", "email", "phone",
            "role", "enabled", "dateOfBirth", "createdAt", "updatedAt");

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
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeResponse>>> getAllEmployees(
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

        Integer requestedPage = parse(query, "page", Integer::valueOf);
        Integer requestedSize = parse(query, "size", Integer::valueOf);
        int page = requestedPage == null ? 0 : requestedPage;
        int size = requestedSize == null ? 20 : requestedSize;
        String sortBy = value(query, "sortby");
        if (sortBy == null || sortBy.isBlank()) sortBy = "id";
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new com.EMS.ems.exception.BusinessRuleViolationException(
                    "Unsupported sort field.");
        }
        String directionValue = value(query, "sortdirection");
        if (directionValue == null || directionValue.isBlank()) directionValue = "asc";
        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(directionValue.trim());
        } catch (IllegalArgumentException exception) {
            throw new com.EMS.ems.exception.BusinessRuleViolationException(
                    "Sort direction must be 'asc' or 'desc'.");
        }
        if (page < 0 || size < 1 || size > 100) {
            throw new com.EMS.ems.exception.BusinessRuleViolationException(
                    "Page must be zero or greater and size must be between 1 and 100.");
        }
        var pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Role parsedRole = null;
        if (role != null && !role.isBlank()) {
            try {
                parsedRole = Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new com.EMS.ems.exception.BusinessRuleViolationException(
                        "Unsupported role filter.");
            }
        }

        var employees =
                employeeService.searchEmployees(
                        id,
                        username,
                        firstName,
                        lastName,
                        email,
                        phone,
                        parsedRole,
                        enabled,
                        keyword,
                        dateOfBirth,
                        birthYear,
                        dobFrom,
                        dobTo,
                        pageable
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Employees fetched successfully",
                        PagedResponse.from(employees)
                )
        );
    }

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

    // An employee may update personal fields on their own profile only.
    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateMyProfile(
            @Valid @RequestBody EmployeePatchRequest request,
            Authentication authentication
    ) {
        EmployeePatchRequest personalFields = new EmployeePatchRequest(
                null, request.firstName(), request.lastName(), request.email(),
                request.phone(), null, null, null, request.dateOfBirth());
        EmployeeResponse updated = employeeService.patchMyProfile(
                authentication.getName(), personalFields);
        return ResponseEntity.ok(ApiResponse.success(
                HttpStatus.OK.value(), "Profile updated successfully", updated));
    }

    // Update employee
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateRequest request,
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

    // Partially update only the supplied employee fields
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> patchEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeePatchRequest request,
            Authentication authentication
    ) {

        EmployeeResponse updated = employeeService.patch(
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
            @PathVariable Long id,
            Authentication authentication
    ) {

        employeeService.delete(id, isSuperuser(authentication));

        return ResponseEntity.ok(
                ApiResponse.success(
                        HttpStatus.OK.value(),
                        "Employee deleted successfully",
                        null
                )
        );
    }
}
