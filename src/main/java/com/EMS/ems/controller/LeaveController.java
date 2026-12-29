
package com.EMS.ems.controller;

import com.EMS.ems.dto.*;
import com.EMS.ems.entity.LeaveStatus;
import com.EMS.ems.service.LeaveManagementService;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveManagementService leaveService;

    public LeaveController(LeaveManagementService leaveService) {
        this.leaveService = leaveService;
    }

    // Employee: submit leave application
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LeaveApplicationResponse> applyLeave(
            Authentication authentication,
            @Valid @RequestBody LeaveApplicationRequest request
    ) {
        return ApiResponse.success(
                201,
                "Leave application submitted successfully",
                leaveService.applyLeave(authentication.getName(), request)
        );
    }

    // Employee: view own leave applications
    @GetMapping("/me")
    public ApiResponse<?> myLeaves(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        validatePage(page, size);

        return ApiResponse.success(
                200,
                "Your leave applications fetched successfully",
                leaveService.getMyLeaves(
                        authentication.getName(),
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.DESC, "appliedAt")
                        )
                )
        );
    }

    // Employee: view own yearly leave balance
    @GetMapping("/me/balance")
    public ApiResponse<LeaveBalanceResponse> myBalance(
            Authentication authentication,
            @RequestParam(defaultValue = "2026") int year
    ) {
        return ApiResponse.success(
                200,
                "Leave balance fetched successfully",
                leaveService.getMyBalance(authentication.getName(), year)
        );
    }

    // Admin/Superuser: view leave applications
    @GetMapping("/admin")
    public ApiResponse<?> allApplications(
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        validatePage(page, size);

        return ApiResponse.success(
                200,
                "Leave applications fetched successfully",
                leaveService.getApplications(
                        status,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.DESC, "appliedAt")
                        )
                )
        );
    }

    // Admin/Superuser: approve leave
    @PatchMapping("/admin/{id}/approve")
    public ApiResponse<LeaveApplicationResponse> approve(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody LeaveReviewRequest request
    ) {
        return ApiResponse.success(
                200,
                "Leave application approved successfully",
                leaveService.approveLeave(
                        id,
                        authentication.getName(),
                        request
                )
        );
    }

    // Admin/Superuser: reject leave
    @PatchMapping("/admin/{id}/reject")
    public ApiResponse<LeaveApplicationResponse> reject(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody LeaveReviewRequest request
    ) {
        return ApiResponse.success(
                200,
                "Leave application rejected successfully",
                leaveService.rejectLeave(
                        id,
                        authentication.getName(),
                        request
                )
        );
    }

    // Employee: cancel own pending or future approved leave
    @PatchMapping("/me/{leaveId}/cancel")
    public ApiResponse<LeaveApplicationResponse> cancelLeave(
            @PathVariable Long leaveId,
            Authentication authentication
    ) {
        return ApiResponse.success(
                200,
                "Leave application cancelled successfully",
                leaveService.cancelLeave(
                        leaveId,
                        authentication.getName()
                )
        );
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be zero or greater and size must be between 1 and 100"
            );
        }
    }
}
