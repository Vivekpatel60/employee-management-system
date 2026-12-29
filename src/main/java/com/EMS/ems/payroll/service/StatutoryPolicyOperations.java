package com.EMS.ems.payroll.service;

import com.EMS.ems.payroll.dto.StatutoryPolicyInput;
import com.EMS.ems.payroll.entity.PayrollLineItem;
import com.EMS.ems.payroll.entity.StatutoryPolicy;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface StatutoryPolicyOperations {
    StatutoryPolicy create(StatutoryPolicyInput input, String actor);
    List<StatutoryPolicy> findAll();
    void requireReadPermission(Authentication authentication);
    List<StatutoryPolicy> effectivePolicies(String jurisdiction, LocalDate periodEnd);
    BigDecimal wageBase(StatutoryPolicy policy, BigDecimal basic, BigDecimal gross, BigDecimal ctc);
    BigDecimal calculate(BigDecimal base, BigDecimal rate, BigDecimal fixed, StatutoryPolicy.CalculationMode mode);
    void snapshot(PayrollLineItem line, StatutoryPolicy policy, BigDecimal base, BigDecimal rate);
}
