
package com.EMS.ems.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record MonthlyCalendarRequest(
        @NotEmpty(message = "Calendar dates are required")
        List<@Valid CalendarDayRequest> days
) {}
