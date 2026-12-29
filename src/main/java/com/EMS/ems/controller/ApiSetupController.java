
package com.EMS.ems.controller;

import com.EMS.ems.dto.SuperuserSetupRequest;
import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.service.SetupService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.EMS.ems.logging.RequestErrorContext;

@RestController
@RequestMapping("/api/setup")
public class ApiSetupController {

    private static final Logger logger = LoggerFactory.getLogger(ApiSetupController.class);

    private final SetupService setupService;

    public ApiSetupController(SetupService setupService) {
        this.setupService = setupService;
    }

    @GetMapping("/status")
    public ResponseEntity<?> setupStatus() {
        boolean setupCompleted = setupService.isSetupCompleted();
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(),
                "Setup status fetched successfully",
                java.util.Map.of("setupCompleted", setupCompleted)));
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
                    .body(ApiResponse.success(HttpStatus.CREATED.value(),
                            "Superuser created successfully", null));

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {
            MDC.put("errorName", ex.getClass().getSimpleName());
            MDC.put("errorLocation", RequestErrorContext.applicationLocation(
                    ex, "ApiSetupController.createSuperuser"));
            logger.warn("Initial superuser setup request was rejected");
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(),
                            "Superuser setup could not be completed."));
        }
    }
}
