
package com.EMS.ems.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PayrollResponse(
        Long id,
        Long employeeId,
        String username,
        String employeeName,
        Integer payrollYear,
        Integer payrollMonth,
        Integer workingDays,
        Integer unpaidLeaveDays,
        BigDecimal basic,
        BigDecimal hra,
        BigDecimal conveyance,
        BigDecimal specialAllowance,
        BigDecimal gross,
        BigDecimal pfPercentage,
        BigDecimal tdsPercentage,
        BigDecimal pfDeduction,
        BigDecimal tdsDeduction,
        BigDecimal unpaidLeaveDeduction,
        BigDecimal netSalary,
        LocalDateTime generatedAt
) {}
