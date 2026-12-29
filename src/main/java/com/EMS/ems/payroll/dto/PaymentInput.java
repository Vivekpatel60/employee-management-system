package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public record PaymentInput(@NotNull @DecimalMin("0.01") BigDecimal amount,@NotNull LocalDate paymentDate,@NotNull String status,String reference) {}
