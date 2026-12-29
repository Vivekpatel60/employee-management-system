
package com.EMS.ems.dto;

import java.math.BigDecimal;

public record SalaryResponse(
        Long employeeId,
        String username,
        BigDecimal basic,
        BigDecimal hra,
        BigDecimal conveyance,
        BigDecimal specialAllowance,
        BigDecimal pfPercentage,
        BigDecimal tdsPercentage
) {}
