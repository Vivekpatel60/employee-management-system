
package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.exception.DuplicateEmployeeDataException;
import com.EMS.ems.exception.EmployeeNotFoundException;

import com.EMS.ems.repository.EmployeeRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
/** Applies employee business rules and converts database rows to public DTOs. */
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

    /** Checks uniqueness and role permissions before saving a new employee. */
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

        // Never store the submitted password directly; save only its BCrypt hash.
        employee.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        employee.setRole(role);
        employee.setEnabled(true);

        return EmployeeResponse.from(
                employeeRepository.save(employee)
        );
    }

    /** Returns all employees as safe response DTOs. */
    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    /**
     * Searches employees with any combination of optional filters. Different
     * filters are combined with AND; the keyword itself matches any text field.
     */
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
        // Build Criteria API predicates only for filters that the caller supplied.
        Specification<Employee> specification = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            // Exact match filters narrow the result alongside any text filters.
            if (id != null) predicates.add(cb.equal(root.get("id"), id));
            addContainsFilter(predicates, root, cb, "username", username);
            addContainsFilter(predicates, root, cb, "firstName", firstName);
            addContainsFilter(predicates, root, cb, "lastName", lastName);
            addContainsFilter(predicates, root, cb, "email", email);
            addContainsFilter(predicates, root, cb, "phone", phone);

            // Role and enabled are exact matches; false is a valid enabled filter.
            if (role != null) predicates.add(cb.equal(root.get("role"), role));
            if (enabled != null) predicates.add(cb.equal(root.get("enabled"), enabled));

            // A keyword may match any of the employee's existing text fields.
            String normalizedKeyword = normalize(keyword);
            if (normalizedKeyword != null) {
                String pattern = "%" + normalizedKeyword + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("username")), pattern),
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(cb.lower(root.get("phone")), pattern)
                ));
            }

            // AND means every supplied filter must match; no filters matches all rows.
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };

        // Convert entities to response DTOs so database-only fields stay private.
        return employeeRepository.findAll(specification).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    /** Adds a case-insensitive partial match when this optional text filter is present. */
    private static void addContainsFilter(
            List<jakarta.persistence.criteria.Predicate> predicates,
            jakarta.persistence.criteria.Root<Employee> root,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            String field,
            String value
    ) {
        String normalized = normalize(value);
        if (normalized != null) {
            predicates.add(cb.like(cb.lower(root.get(field)), "%" + normalized + "%"));
        }
    }

    /** Treats missing or whitespace-only query parameters as filters that were not supplied. */
    private static String normalize(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim().toLowerCase(java.util.Locale.ROOT);
    }

    /** Finds one employee by ID or raises the application's not-found exception. */
    public EmployeeResponse getEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    /** Finds the employee associated with an authenticated username. */
    public EmployeeResponse getByUsername(String username) {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    /** Updates allowed employee fields while enforcing uniqueness and role rules. */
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
        // Re-encode the new password instead of persisting the request value.
        employee.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        employee.setRole(role);

        return EmployeeResponse.from(
                employeeRepository.save(employee)
        );
    }

    /** Deletes an employee only after confirming the requested ID exists. */
    public void delete(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(
                    "Employee not found");
        }

        employeeRepository.deleteById(id);
    }
}
