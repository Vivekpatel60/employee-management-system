package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.NotNull;
public record PayrollReadPermissionInput(@NotNull Boolean enabled) {}
