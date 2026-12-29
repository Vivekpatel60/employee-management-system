package com.EMS.ems.payroll.dto;
import java.math.BigDecimal; import java.util.List;
public record PayrollView(Long id,Long employeeId,String employeeName,String username,int year,int month,int workingDays,int presentDays,int paidLeaveDays,int unpaidLeaveDays,int payableDays,BigDecimal gross,BigDecimal deductions,BigDecimal employerContributions,BigDecimal net,String paymentStatus,List<PayrollLineView> lines) {}
