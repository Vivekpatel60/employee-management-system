
package com.EMS.ems.controller;

import com.EMS.ems.dto.SuperuserSetupRequest;
<<<<<<< HEAD
import com.EMS.ems.dto.ApiResponse;
=======
>>>>>>> origin/main
import com.EMS.ems.service.SetupService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

<<<<<<< HEAD
import org.slf4j.MDC;
=======
import java.util.Map;
>>>>>>> origin/main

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
<<<<<<< HEAD
                    .body(ApiResponse.success(HttpStatus.CREATED.value(),
                            "Superuser created successfully", null));

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {
            MDC.put("errorName", ex.getClass().getSimpleName());
            MDC.put("errorLocation", "ApiSetupController.createSuperuser");
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(),
                            "Superuser setup could not be completed."));
=======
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
>>>>>>> origin/main
        }
    }
}
