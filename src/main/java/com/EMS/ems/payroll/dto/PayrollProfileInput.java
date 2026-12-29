package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.*; import java.time.LocalDate;
public record PayrollProfileInput(@NotBlank @Size(max=50) String employeeCode,@Size(max=120) String department,@Size(max=120) String designation,LocalDate joiningDate,@Pattern(regexp="[0-9]{4}") String bankAccountLastFour,@NotBlank @Size(max=20) String jurisdictionCode) {}
