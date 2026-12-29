package com.EMS.ems.payroll.dto;
import jakarta.validation.Valid; import java.util.List;
public record RunCalculationInput(List<@Valid EmployeeAttendance> employees) { public record EmployeeAttendance(Long employeeId,AttendanceInput attendance){} }
