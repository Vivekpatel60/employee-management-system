
package com.EMS.ems.dto;

import com.EMS.ems.entity.AttendanceStatus;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

public record AttendanceMarkRequest(
        @NotNull(message = "Attendance status is required")
        AttendanceStatus status,

        @Size(max = 500, message = "Remarks cannot exceed 500 characters")
        String remarks
) {}
