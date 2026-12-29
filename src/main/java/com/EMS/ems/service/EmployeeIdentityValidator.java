package com.EMS.ems.service;

import com.EMS.ems.exception.DuplicateEmployeeDataException;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Component;

/** Enforces uniqueness of employee login and contact identifiers. */
@Component
public class EmployeeIdentityValidator {
    private final EmployeeRepository employees;

    public EmployeeIdentityValidator(EmployeeRepository employees) {
        this.employees = employees;
    }

    public void validateNew(String username, String email, String phone) {
        if (employees.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateEmployeeDataException("Username already exists");
        }
        if (employees.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmployeeDataException("Email already exists");
        }
        if (employees.existsByPhone(phone)) {
            throw new DuplicateEmployeeDataException("Phone number already exists");
        }
    }

    public void validateChanged(long employeeId, String username, String email) {
        employees.findByUsernameIgnoreCase(username).ifPresent(existing -> {
            if (!existing.getId().equals(employeeId)) {
                throw new DuplicateEmployeeDataException("Username already exists");
            }
        });
        employees.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(employeeId)) {
                throw new DuplicateEmployeeDataException("Email already exists");
            }
        });
    }

    public void validateUsername(long employeeId, String username) {
        employees.findByUsernameIgnoreCase(username).ifPresent(existing -> {
            if (!existing.getId().equals(employeeId)) {
                throw new DuplicateEmployeeDataException("Username already exists");
            }
        });
    }

    public void validateEmail(long employeeId, String email) {
        employees.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(employeeId)) {
                throw new DuplicateEmployeeDataException("Email already exists");
            }
        });
    }

    public void validatePhone(String phone) {
        if (employees.existsByPhone(phone)) {
            throw new DuplicateEmployeeDataException("Phone number already exists");
        }
    }
}
