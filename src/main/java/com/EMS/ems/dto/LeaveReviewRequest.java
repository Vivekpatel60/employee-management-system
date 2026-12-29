package com.EMS.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeaveReviewRequest(

        @NotBlank(message = "Admin remark is required")
        @Size(max = 1000, message = "Remark cannot exceed 1000 characters")
        String remark
) {}