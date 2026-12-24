
package com.EMS.ems.controller;

import com.EMS.ems.dto.LoginRequest;
import com.EMS.ems.dto.LoginResponse;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.EMS.ems.logging.RequestErrorContext;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
//POST Method thi login
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request
    ) {

        try {

            LoginResponse response = authService.login(request);

            return ResponseEntity.ok(ApiResponse.success(200, "Login successful", response));

        } catch (IllegalArgumentException ex) {
            MDC.put("errorName", ex.getClass().getSimpleName());
            MDC.put("errorLocation", RequestErrorContext.applicationLocation(
                    ex, "AuthController.login"));
            logger.warn("Login rejected: username or password was invalid");
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(HttpStatus.UNAUTHORIZED.value(),
                            "Invalid username or password."));
        }
    }
//Fetching mate
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                ApiResponse.success(200, "Current user fetched successfully", Map.of(
                        "username", authentication.getName(),
                        "roles", authentication.getAuthorities()
                                .stream()
                                .map(authority ->
                                        authority.getAuthority())
                                .toList()
                ))
        );
    }
//Post logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        return ResponseEntity.ok(
                ApiResponse.success(200, "Logout successful", Map.of(
                        "message",
                        "Logout successful. Discard your JWT token."
                ))
        );
    }
}
