
package com.EMS.ems.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CalendarDayRequest(
        @NotNull(message = "Calendar date is required")
        LocalDate date,

        boolean workingDay,

        @Size(max = 255, message = "Description cannot exceed 255 characters")
        String description
) {}
