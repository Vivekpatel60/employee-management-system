
package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;

import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.exception.DuplicateEmployeeDataException;
import com.EMS.ems.exception.EmployeeNotFoundException;

import com.EMS.ems.repository.EmployeeRepository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public EmployeeResponse register(
            EmployeeRequest request,
            boolean superuser
    ) {

        if (employeeRepository.existsByUsernameIgnoreCase(
                request.username().trim())) {
            throw new DuplicateEmployeeDataException(
                    "Username already exists");
        }

        if (employeeRepository.existsByEmailIgnoreCase(
                request.email().trim())) {
            throw new DuplicateEmployeeDataException(
                    "Email already exists");
        }

        if (employeeRepository.existsByPhone(request.phone())) {
            throw new DuplicateEmployeeDataException(
                    "Phone number already exists");
        }

        Role role = request.role() == null
                ? Role.EMPLOYEE
                : request.role();

        if (role == Role.SUPERUSER) {
            throw new BusinessRuleViolationException(
                    "Another superuser cannot be registered");
        }

        if (role == Role.ADMIN && !superuser) {
            throw new BusinessRuleViolationException(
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

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    // ADVANCED EMPLOYEE SEARCH

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchEmployees(
            Long id,
            String username,
            String firstName,
            String lastName,
            String email,
            String phone,
            Role role,
            Boolean enabled,
            String keyword
    ) {

        if (role != null
                && id == null
                && normalize(username) == null
                && normalize(firstName) == null
                && normalize(lastName) == null
                && normalize(email) == null
                && normalize(phone) == null
                && enabled == null
                && normalize(keyword) == null) {
            return employeeRepository.findAllByRole(role)
                    .stream()
                    .map(EmployeeResponse::from)
                    .toList();
        }

        Specification<Employee> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Exact employee ID filter
            if (id != null) {
                predicates.add(
                        cb.equal(root.get("id"), id)
                );
            }

            // Partial, case-insensitive text filters
            addContainsFilter(
                    predicates, root, cb, "username", username);

            addContainsFilter(
                    predicates, root, cb, "firstName", firstName);

            addContainsFilter(
                    predicates, root, cb, "lastName", lastName);

            addContainsFilter(
                    predicates, root, cb, "email", email);

            addContainsFilter(
                    predicates, root, cb, "phone", phone);

            // Exact role filter
            if (role != null) {
                predicates.add(
                        cb.equal(root.get("role"), role)
                );
            }

            // Exact enabled/disabled filter
            // Boolean false is also a valid filter.
            if (enabled != null) {
                predicates.add(
                        cb.equal(root.get("enabled"), enabled)
                );
            }

            // Search keyword across multiple text fields
            String normalizedKeyword = normalize(keyword);

            if (normalizedKeyword != null) {

                String pattern = "%" + normalizedKeyword + "%";

                predicates.add(
                        cb.or(
                                cb.like(
                                        cb.lower(root.get("username")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(root.get("firstName")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(root.get("lastName")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(root.get("email")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(root.get("phone")),
                                        pattern
                                )
                        )
                );
            }

            // All supplied filters must match.
            // If no filters are supplied, all employees are returned.
            return cb.and(
                    predicates.toArray(new Predicate[0])
            );
        };

        return employeeRepository.findAll(specification)
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    // Adds a partial text search condition.
    private static void addContainsFilter(
            List<Predicate> predicates,
            Root<Employee> root,
            CriteriaBuilder cb,
            String field,
            String value
    ) {

        String normalized = normalize(value);

        if (normalized != null) {

            predicates.add(
                    cb.like(
                            cb.lower(root.get(field)),
                            "%" + normalized + "%"
                    )
            );
        }
    }

    // Removes unnecessary spaces and makes searches case-insensitive.
    private static String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getByUsername(String username) {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    @Override
    @Transactional
    public EmployeeResponse update(
            Long id,
            EmployeeRequest request,
            boolean superuser
    ) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        employeeRepository.findByUsernameIgnoreCase(
                request.username().trim()
        ).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateEmployeeDataException(
                        "Username already exists");
            }
        });

        employeeRepository.findByEmailIgnoreCase(
                request.email().trim()
        ).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateEmployeeDataException(
                        "Email already exists");
            }
        });

        Role role = request.role() == null
                ? employee.getRole()
                : request.role();

        if (role == Role.SUPERUSER) {
            throw new BusinessRuleViolationException(
                    "Superuser role cannot be assigned here");
        }

        if (role == Role.ADMIN && !superuser) {
            throw new BusinessRuleViolationException(
                    "Only superuser can assign administrator role");
        }

        if (!employee.getPhone().equals(request.phone())
                && employeeRepository.existsByPhone(request.phone())) {
            throw new DuplicateEmployeeDataException(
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

    @Override
    @Transactional
    public void delete(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(
                    "Employee not found");
        }

        employeeRepository.deleteById(id);
    }
}
