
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


/** Handles API login, current-user lookup, and stateless JWT logout guidance. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Verifies credentials and returns a JWT in the standard response envelope. */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request
    ) {

        try {

            LoginResponse response = authService.login(request);

            return ResponseEntity.ok(ApiResponse.success(200, "Login successful", response));

        } catch (IllegalArgumentException ex) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(401, "Invalid username or password"));
        }
    }

    /** Returns the authenticated principal's username and granted roles. */
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(
            Authentication authentication
    ) {

        return ResponseEntity.ok(ApiResponse.success(200, "Current user retrieved successfully",
                java.util.Map.of(
                        "username", authentication.getName(),
                        "roles", authentication.getAuthorities()
                                .stream()
                                .map(authority ->
                                        authority.getAuthority())
                                .toList()
                )));
    }

    /** JWT logout is client-side: callers discard the token because there is no server session. */
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        return ResponseEntity.ok(ApiResponse.success(200,
                "Logout successful. Discard your JWT token.", null));
    }
}
