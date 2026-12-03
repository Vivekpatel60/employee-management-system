
package com.EMS.ems.controller;

import com.EMS.ems.dto.SuperuserSetupRequest;
import com.EMS.ems.service.SetupService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/setup")
public class ApiSetupController {

    private final SetupService setupService;

    public ApiSetupController(SetupService setupService) {
        this.setupService = setupService;
    }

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
                    .body(Map.of(
                            "message",
                            "Superuser created successfully",
                            "username",
                            request.username()
                    ));

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "message",
                            ex.getMessage()
                    ));
        }
    }
}
