
package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;

import com.EMS.ems.repository.EmployeeRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public EmployeeResponse register(
            EmployeeRequest request,
            boolean superuser
    ) {

        if (employeeRepository.existsByUsernameIgnoreCase(
                request.username().trim())) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (employeeRepository.existsByEmailIgnoreCase(
                request.email().trim())) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        if (employeeRepository.existsByPhone(request.phone())) {
            throw new IllegalArgumentException(
                    "Phone number already exists");
        }

        Role role = request.role() == null
                ? Role.EMPLOYEE
                : request.role();

        if (role == Role.SUPERUSER) {
            throw new IllegalArgumentException(
                    "Another superuser cannot be registered");
        }

        if (role == Role.ADMIN && !superuser) {
            throw new IllegalArgumentException(
                    "Only superuser can create administrators");
        }

        Employee employee = new Employee();

        employee.setUsername(request.username().trim());
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim());
        employee.setPhone(request.phone());

        employee.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        employee.setRole(role);
        employee.setEnabled(true);

        return EmployeeResponse.from(
                employeeRepository.save(employee)
        );
    }

    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    public EmployeeResponse getEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    public EmployeeResponse getByUsername(String username) {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    @Transactional
    public EmployeeResponse update(
            Long id,
            EmployeeRequest request,
            boolean superuser
    ) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee not found"));

        employeeRepository.findByUsernameIgnoreCase(
                request.username().trim()
        ).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "Username already exists");
            }
        });

        employeeRepository.findByEmailIgnoreCase(
                request.email().trim()
        ).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "Email already exists");
            }
        });

        Role role = request.role() == null
                ? employee.getRole()
                : request.role();

        if (role == Role.SUPERUSER) {
            throw new IllegalArgumentException(
                    "Superuser role cannot be assigned here");
        }

        if (role == Role.ADMIN && !superuser) {
            throw new IllegalArgumentException(
                    "Only superuser can assign administrator role");
        }

        if (!employee.getPhone().equals(request.phone())
                && employeeRepository.existsByPhone(request.phone())) {
            throw new IllegalArgumentException(
                    "Phone number already exists");
        }

        employee.setUsername(request.username().trim());
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim());
        employee.setPhone(request.phone());
        employee.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        employee.setRole(role);

        return EmployeeResponse.from(
                employeeRepository.save(employee)
        );
    }

    public void delete(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Employee not found");
        }

        employeeRepository.deleteById(id);
    }
}
