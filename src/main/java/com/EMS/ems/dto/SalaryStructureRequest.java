
package com.EMS.ems.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SalaryStructureRequest(
        @NotNull @DecimalMin("0.00") BigDecimal basic,
        @NotNull @DecimalMin("0.00") BigDecimal hra,
        @NotNull @DecimalMin("0.00") BigDecimal conveyance,
        @NotNull @DecimalMin("0.00") BigDecimal specialAllowance,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal pfPercentage,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal tdsPercentage
) {}
