package com.EMS.ems.payroll.dto;
import java.math.BigDecimal; import java.util.List;
public record PayslipView(Long id,String payslipNumber,int version,int year,int month,String employeeName,String employeeId,BigDecimal gross,BigDecimal deductions,BigDecimal net,String paymentStatus,String paymentDate,List<PayrollLineView> lines) {}
