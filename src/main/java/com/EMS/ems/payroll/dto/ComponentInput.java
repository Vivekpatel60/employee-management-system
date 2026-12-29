package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record ComponentInput(@NotBlank String code,@NotBlank String name,@NotNull String category,@NotNull @DecimalMin("0.00") BigDecimal amount,@DecimalMin("0.0000") BigDecimal percentage) {}
