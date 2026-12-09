
package com.EMS.ems.controller;

import com.EMS.ems.dto.SuperuserSetupRequest;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.service.SetupService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;


/** Exposes the initial superuser setup operation as a JSON API. */
@RestController
@RequestMapping("/api/setup")
public class ApiSetupController {

    private final SetupService setupService;

    public ApiSetupController(SetupService setupService) {
        this.setupService = setupService;
    }

    /** Validates and creates the first superuser, returning only safe public data. */
    @PostMapping("/superuser")
    public ResponseEntity<?> createSuperuser(
            @Valid @RequestBody SuperuserSetupRequest request
    ) {

        try {

            setupService.createSuperuser(
                    request.username(),
                    request.password()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(201, "Superuser created successfully",
                            java.util.Map.of("username", request.username())));

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(400, ex.getMessage()));
        }
    }
}
