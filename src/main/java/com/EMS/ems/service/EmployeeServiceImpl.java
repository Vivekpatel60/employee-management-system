
package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeUpdateRequest;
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

import java.time.LocalDate;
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
        employee.setDateOfBirth(request.dateOfBirth());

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
    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    // ADVANCED EMPLOYEE SEARCH

    @Override
    public List<EmployeeResponse> searchEmployees(
            Long id,
            String username,
            String firstName,
            String lastName,
            String email,
            String phone,
            Role role,
            Boolean enabled,
            String keyword,
            LocalDate dateOfBirth,
            Integer birthYear,
            LocalDate dobFrom,
            LocalDate dobTo
    ) {

        // Validate DOB range.
        if (dobFrom != null && dobTo != null
                && dobFrom.isAfter(dobTo)) {
            throw new BusinessRuleViolationException(
                    "DOB start date cannot be after DOB end date");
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
            if (enabled != null) {
                predicates.add(
                        cb.equal(root.get("enabled"), enabled)
                );
            }

            // Exact date of birth filter
            if (dateOfBirth != null) {
                predicates.add(
                        cb.equal(root.get("dateOfBirth"), dateOfBirth)
                );
            }

            // Birth year filter
            if (birthYear != null) {

                LocalDate yearStart = LocalDate.of(birthYear, 1, 1);
                LocalDate nextYearStart = yearStart.plusYears(1);

                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("dateOfBirth"), yearStart)
                );

                predicates.add(
                        cb.lessThan(
                                root.get("dateOfBirth"), nextYearStart)
                );
            }

            // DOB starting date filter
            if (dobFrom != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("dateOfBirth"), dobFrom)
                );
            }

            // DOB ending date filter
            if (dobTo != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("dateOfBirth"), dobTo)
                );
            }

            // Search keyword across multiple text fields
            String normalizedKeyword = normalize(keyword);

            if (normalizedKeyword != null) {

                String pattern = "%" + escapeLike(normalizedKeyword) + "%";

                predicates.add(
                        cb.or(
                                cb.like(
                                        cb.lower(root.get("username")),
                                        pattern, '\\'
                                ),
                                cb.like(
                                        cb.lower(root.get("firstName")),
                                        pattern, '\\'
                                ),
                                cb.like(
                                        cb.lower(root.get("lastName")),
                                        pattern, '\\'
                                ),
                                cb.like(
                                        cb.lower(root.get("email")),
                                        pattern, '\\'
                                ),
                                cb.like(
                                        cb.lower(root.get("phone")),
                                        pattern, '\\'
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
                            "%" + escapeLike(normalized) + "%",
                            '\\'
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

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    @Override
    public EmployeeResponse getEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    @Override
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
            EmployeeUpdateRequest request,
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

        if (!employee.getPhone().equals(request.phone())
                && employeeRepository.existsByPhone(request.phone())) {
            throw new DuplicateEmployeeDataException(
                    "Phone number already exists");
        }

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

        employee.setUsername(request.username().trim());
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim());
        employee.setPhone(request.phone());
        employee.setDateOfBirth(request.dateOfBirth());

        if (request.password() != null) {
            employee.setPasswordHash(passwordEncoder.encode(request.password()));
        }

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
