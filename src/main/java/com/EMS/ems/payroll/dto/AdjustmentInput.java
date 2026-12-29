package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record AdjustmentInput(@NotNull Long employeeId,@Min(1) @Max(12) int month,@Min(2000) @Max(2200) int year,@NotBlank String componentCode,@NotNull String category,@NotNull @DecimalMin("0.00") BigDecimal amount,@NotBlank @Size(max=250) String reason) {}
