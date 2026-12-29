package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.*;
public record RunInput(@Min(2000) @Max(2200) int year,@Min(1) @Max(12) int month) {}
