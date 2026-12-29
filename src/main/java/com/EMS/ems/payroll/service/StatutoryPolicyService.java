package com.EMS.ems.payroll.service;
import com.EMS.ems.payroll.dto.StatutoryPolicyInput;
import com.EMS.ems.payroll.entity.PayrollLineItem;
import com.EMS.ems.payroll.entity.StatutoryPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Service
public class StatutoryPolicyService implements StatutoryPolicyOperations {
 private final StatutoryPolicyManagementService management; private final PayrollReadAuthorizationService authorization; private final StatutoryContributionCalculator calculator;
 public StatutoryPolicyService(StatutoryPolicyManagementService management, PayrollReadAuthorizationService authorization, StatutoryContributionCalculator calculator){this.management=management;this.authorization=authorization;this.calculator=calculator;}
 @Override public StatutoryPolicy create(StatutoryPolicyInput input,String actor){return management.create(input,actor);}
 @Override public List<StatutoryPolicy> findAll(){return management.findAll();}
 @Override public void requireReadPermission(Authentication authentication){authorization.requireReadPermission(authentication);}
 @Override public List<StatutoryPolicy> effectivePolicies(String jurisdiction,LocalDate periodEnd){return management.effectivePolicies(jurisdiction,periodEnd);}
 @Override public BigDecimal wageBase(StatutoryPolicy policy,BigDecimal basic,BigDecimal gross,BigDecimal ctc){return calculator.wageBase(policy,basic,gross,ctc);}
 @Override public BigDecimal calculate(BigDecimal base,BigDecimal rate,BigDecimal fixed,StatutoryPolicy.CalculationMode mode){return calculator.calculate(base,rate,fixed,mode);}
 @Override public void snapshot(PayrollLineItem line,StatutoryPolicy policy,BigDecimal base,BigDecimal rate){calculator.snapshot(line,policy,base,rate);}
}