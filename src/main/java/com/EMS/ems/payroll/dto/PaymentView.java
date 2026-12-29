package com.EMS.ems.payroll.dto;
import java.math.BigDecimal; import java.time.LocalDate;
public record PaymentView(Long id,Long employeePayrollId,BigDecimal amount,LocalDate paymentDate,String status,String reference,String recordedBy) {}
