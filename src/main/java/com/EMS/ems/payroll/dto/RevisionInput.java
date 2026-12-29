package com.EMS.ems.payroll.dto;
import jakarta.validation.constraints.NotNull; import java.time.LocalDate;
public record RevisionInput(@NotNull Long employeeId,@NotNull Long salaryStructureId,@NotNull LocalDate effectiveFrom,String reason) {}
