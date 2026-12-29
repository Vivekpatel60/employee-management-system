
package com.EMS.ems.dto;

import jakarta.validation.constraints.*;

public record PayrollRequest(
        @NotNull @Min(2020) Integer year,
        @NotNull @Min(1) @Max(12) Integer month,
        @NotNull @Min(1) Integer workingDays,
        @NotNull @Min(0) Integer unpaidLeaveDays
) {}
