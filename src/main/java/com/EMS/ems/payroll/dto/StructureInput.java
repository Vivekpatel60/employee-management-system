package com.EMS.ems.payroll.dto;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.util.List;
public record StructureInput(@NotBlank String name,@NotNull @DecimalMin("0.00") BigDecimal annualCtc,@NotNull @DecimalMin("0.00") BigDecimal monthlyCtc,@NotEmpty List<@Valid ComponentInput> components) {}
