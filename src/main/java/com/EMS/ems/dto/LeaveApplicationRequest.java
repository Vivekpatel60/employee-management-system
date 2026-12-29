package com.EMS.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LeaveApplicationRequest(

        @NotNull(message = "Leave start date is required")
        LocalDate startDate,

        @NotNull(message = "Leave end date is required")
        LocalDate endDate,

        @NotBlank(message = "Please provide a reason for leave")
        @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
        String reason
) {}