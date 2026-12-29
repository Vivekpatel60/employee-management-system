package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeePatchRequest;
import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.EmployeeUpdateRequest;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.exception.EmployeeNotFoundException;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Primary
public class EmployeeCommandServiceImpl implements EmployeeCommandService {
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeIdentityValidator identityValidator;
    private final EmployeeRolePolicy rolePolicy;

    public EmployeeCommandServiceImpl(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, EmployeeIdentityValidator identityValidator, EmployeeRolePolicy rolePolicy) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.identityValidator = identityValidator;
        this.rolePolicy = rolePolicy;
    }    @Transactional
    public EmployeeResponse register(
            EmployeeRequest request,
            boolean superuser
    ) {

        String username = request.username().trim();
        String email = request.email().trim();
        identityValidator.validateNew(username, email, request.phone());
        Role role = rolePolicy.roleForRegistration(request.role(), superuser);

        Employee employee = new Employee();

        employee.setUsername(username);
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(email);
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

        Role role = rolePolicy.roleForUpdate(employee, request.role(), superuser);
        String username = request.username().trim();
        String email = request.email().trim();
        identityValidator.validateChanged(id, username, email);
        if (!employee.getPhone().equals(request.phone())) {
            identityValidator.validatePhone(request.phone());
        }

        employee.setUsername(username);
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(email);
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

    @Transactional
    public EmployeeResponse patch(
            Long id,
            EmployeePatchRequest request,
            boolean superuser
    ) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));

        rolePolicy.requireCanManage(employee, superuser, "update");

        if (request.username() != null) {
            String username = request.username().trim();
            requireNonBlank(username, "Username cannot be blank.");
            identityValidator.validateUsername(id, username);
            employee.setUsername(username);
        }

        if (request.email() != null) {
            String email = request.email().trim();
            requireNonBlank(email, "Email cannot be blank.");
            identityValidator.validateEmail(id, email);
            employee.setEmail(email);
        }

        if (request.phone() != null) {
            String phone = request.phone().trim();
            requireNonBlank(phone, "Phone cannot be blank.");
            if (!phone.equals(employee.getPhone())) {
                identityValidator.validatePhone(phone);
            }
            employee.setPhone(phone);
        }

        if (request.firstName() != null) {
            String firstName = request.firstName().trim();
            requireNonBlank(firstName, "First name cannot be blank.");
            employee.setFirstName(firstName);
        }
        if (request.lastName() != null) {
            String lastName = request.lastName().trim();
            requireNonBlank(lastName, "Last name cannot be blank.");
            employee.setLastName(lastName);
        }
        // A missing/null property means unchanged; clearing DOB is not supported here.
        if (request.dateOfBirth() != null) {
            employee.setDateOfBirth(request.dateOfBirth());
        }
        if (request.password() != null) {
            employee.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        if (request.enabled() != null) {
            employee.setEnabled(request.enabled());
        }
        if (request.role() != null) {
            rolePolicy.validateAssignableRole(request.role(), superuser);
            employee.setRole(request.role());
        }

        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse patchMyProfile(String username, EmployeePatchRequest request) {
        Employee employee = employeeRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));
        // The controller supplies only personal fields; the owner is always permitted
        // to update those fields even when their account has an elevated role.
        return patch(employee.getId(), request, true);
    }

    @Transactional
    public void delete(Long id, boolean superuser) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));
        rolePolicy.requireCanManage(employee, superuser, "remove");
        employeeRepository.delete(employee);
    }

    private static void requireNonBlank(String value, String message) { if (value.isBlank()) throw new BusinessRuleViolationException(message); }
}
