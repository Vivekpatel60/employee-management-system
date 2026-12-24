
package com.EMS.ems.service;

import com.EMS.ems.dto.LoginRequest;
import com.EMS.ems.dto.LoginResponse;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.repository.EmployeeRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(request.username().trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid username or password"
                        )
                );

        if (!employee.isEnabled()
                || !passwordEncoder.matches(
                request.password(),
                employee.getPasswordHash()
        )) {

            throw new IllegalArgumentException(
                    "Invalid username or password"
            );
        }

        String token = jwtService.generateToken(
                employee.getUsername(),
                employee.getRole().name()
        );

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                employee.getUsername(),
                List.of("ROLE_" + employee.getRole().name())
        );
    }
}
