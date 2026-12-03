
package com.EMS.ems.controller;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
                    .body(employee);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping
    public List<EmployeeResponse> getAllEmployees() {

        return employeeService.getAllEmployees();
    }

    @GetMapping("/{id}")
    public EmployeeResponse getEmployee(@PathVariable Long id) {

        return employeeService.getEmployee(id);
    }

    @GetMapping("/me")
    public EmployeeResponse myProfile(
            Authentication authentication
    ) {

        return employeeService.getByUsername(
                authentication.getName()
        );
    }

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

            return ResponseEntity.ok(updated);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(
            @PathVariable Long id
    ) {

        try {

            employeeService.delete(id);

            return ResponseEntity.ok(
                    Map.of("message", "Employee deleted successfully")
            );

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }
}
