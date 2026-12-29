package com.EMS.ems.payroll.dto;
import java.math.BigDecimal;
public record PayrollLineView(String code,String name,String category,BigDecimal amount,Long statutoryPolicyId,String statutoryRuleVersion,String statutoryJurisdiction,String statutoryTier,BigDecimal statutoryWageBase,BigDecimal statutoryRate,String statutorySourceReference) {}
