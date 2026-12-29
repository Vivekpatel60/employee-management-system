package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record IncentiveInput(@NotNull Long employeeId,@Min(1) @Max(12) int month,@Min(2000) @Max(2200) int year,@Min(1) @Max(5) int ratingStars,@NotNull @DecimalMin("0.0000") BigDecimal percentage,@NotNull @DecimalMin("0.00") BigDecimal approvedAmount) {}
