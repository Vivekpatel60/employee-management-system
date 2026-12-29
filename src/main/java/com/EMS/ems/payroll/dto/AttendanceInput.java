package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.Min;
public record AttendanceInput(@Min(0) int workingDays,@Min(0) int presentDays,@Min(0) int paidLeaveDays,@Min(0) int unpaidLeaveDays) {}
