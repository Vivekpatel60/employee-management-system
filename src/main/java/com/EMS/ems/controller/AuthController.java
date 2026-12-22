
package com.EMS.ems.controller;

import com.EMS.ems.dto.LoginRequest;
import com.EMS.ems.dto.LoginResponse;
<<<<<<< HEAD
import com.EMS.ems.dto.ApiResponse;
=======
>>>>>>> origin/main
import com.EMS.ems.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
<<<<<<< HEAD
import org.slf4j.MDC;
=======
>>>>>>> origin/main

@RestController
@RequestMapping("/api/auth")
public class AuthController {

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

<<<<<<< HEAD
            return ResponseEntity.ok(ApiResponse.success(200, "Login successful", response));

        } catch (IllegalArgumentException ex) {
            MDC.put("errorName", ex.getClass().getSimpleName());
            MDC.put("errorLocation", "AuthController.login");
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(HttpStatus.UNAUTHORIZED.value(),
                            "Invalid username or password."));
=======
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", ex.getMessage()));
>>>>>>> origin/main
        }
    }
//Fetching mate
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
<<<<<<< HEAD
                ApiResponse.success(200, "Current user fetched successfully", Map.of(
=======
                Map.of(
>>>>>>> origin/main
                        "username", authentication.getName(),
                        "roles", authentication.getAuthorities()
                                .stream()
                                .map(authority ->
                                        authority.getAuthority())
                                .toList()
<<<<<<< HEAD
                ))
=======
                )
>>>>>>> origin/main
        );
    }
//Post logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        return ResponseEntity.ok(
<<<<<<< HEAD
                ApiResponse.success(200, "Logout successful", Map.of(
                        "message",
                        "Logout successful. Discard your JWT token."
                ))
=======
                Map.of(
                        "message",
                        "Logout successful. Discard your JWT token."
                )
>>>>>>> origin/main
        );
    }
}
