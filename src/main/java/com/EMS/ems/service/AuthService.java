
package com.EMS.ems.service;

import com.EMS.ems.dto.LoginRequest;
import com.EMS.ems.dto.LoginResponse;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.repository.EmployeeRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
/** Validates login credentials and issues signed JWTs for enabled employees. */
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

    /** Uses one generic failure message so login does not reveal which credential was wrong. */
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

        // The token carries the username and role, and expires according to JWT configuration.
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
