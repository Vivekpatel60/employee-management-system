package com.EMS.ems.payroll.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.AttendanceInput;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.EmployeeIncentiveRepository;
import com.EMS.ems.payroll.repository.PayrollAdjustmentRepository;
import org.springframework.stereotype.Service;
import java.math.*;
import java.time.LocalDate;
import java.util.*;

@Service
class PayrollLineCalculationService {
    private final StatutoryPolicyOperations statutoryPolicies;
    private final PayrollAdjustmentRepository adjustments;
    private final EmployeeIncentiveRepository incentives;

    PayrollLineCalculationService(StatutoryPolicyOperations statutoryPolicies, PayrollAdjustmentRepository adjustments, EmployeeIncentiveRepository incentives) {
        this.statutoryPolicies = statutoryPolicies;
        this.adjustments = adjustments;
        this.incentives = incentives;
    }

    void calculate(EmployeePayroll p, Employee employee, SalaryRevision revision, AttendanceInput a, PayrollRun run, String jurisdiction, LocalDate end) {        BigDecimal gross = BigDecimal.ZERO, deduct = BigDecimal.ZERO, employer = BigDecimal.ZERO;
        List<StatutoryPolicy> applicablePolicies=policiesFor(jurisdiction,end);
        Set<String> policyCodes=applicablePolicies.stream().map(StatutoryPolicy::getPolicyCode).collect(java.util.stream.Collectors.toSet());
        for (SalaryStructureItem item : revision.getSalaryStructure().getItems()) {
            if(policyCodes.contains(item.getComponent().getCode().toUpperCase(Locale.ROOT)))continue;
            BigDecimal amount = (item.getPercentage() == null ? item.getMonthlyAmount() : revision.getMonthlyCtc().multiply(item.getPercentage()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)).setScale(2, RoundingMode.HALF_UP);
            PayrollLineItem line = line(p, item.getComponent().getCode(), item.getComponent().getName(), item.getComponent().getCategory(), amount);
            p.getLines().add(line);
            switch (item.getComponent().getCategory()) {
                case EARNING -> gross = gross.add(amount);
                case EMPLOYEE_DEDUCTION -> deduct = deduct.add(amount);
                case EMPLOYER_CONTRIBUTION -> employer = employer.add(amount);
            }
        }
        BigDecimal unpaid = revision.getMonthlyCtc().multiply(BigDecimal.valueOf(a.unpaidLeaveDays())).divide(BigDecimal.valueOf(a.workingDays()), 2, RoundingMode.HALF_UP);
        if (unpaid.signum() > 0) {
            p.getLines().add(line(p, "UNPAID_LEAVE", "Unpaid Leave Deduction", SalaryComponent.Category.EMPLOYEE_DEDUCTION, unpaid));
            deduct = deduct.add(unpaid);
        }
        for (EmployeeIncentive incentive : incentives.findByEmployeeAndYearAndMonthAndStatus(employee, run.getYear(), run.getMonth(), EmployeeIncentive.Status.APPROVED)) {
            BigDecimal amt = incentive.getAmount();
            p.getLines().add(line(p, "PERFORMANCE_INCENTIVE", "Performance Incentive", SalaryComponent.Category.EARNING, amt));
            gross = gross.add(amt);
            incentive.setStatus(EmployeeIncentive.Status.CONSUMED);
        }
        for (PayrollAdjustment adjustment : adjustments.findByEmployeeAndYearAndMonthAndStatus(employee, run.getYear(), run.getMonth(), PayrollAdjustment.Status.APPROVED)) {
            BigDecimal amt = adjustment.getAmount();
            p.getLines().add(line(p, adjustment.getComponentCode(), adjustment.getReason(), adjustment.getCategory(), amt));
            if (adjustment.getCategory() == SalaryComponent.Category.EARNING) gross = gross.add(amt);
            else deduct = deduct.add(amt);
            adjustment.setEmployeePayroll(p);
            adjustment.setStatus(PayrollAdjustment.Status.APPLIED);
        }
        BigDecimal basicWage=revision.getSalaryStructure().getItems().stream().filter(i->i.getComponent().getCode().equalsIgnoreCase("BASIC")&&i.getComponent().getCategory()==SalaryComponent.Category.EARNING).map(i->i.getPercentage()==null?i.getMonthlyAmount():revision.getMonthlyCtc().multiply(i.getPercentage()).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP)).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal policyGross=gross;
        Map<String,List<StatutoryPolicy>> policyGroups=applicablePolicies.stream().collect(java.util.stream.Collectors.groupingBy(StatutoryPolicy::getPolicyCode));
        for(Map.Entry<String,List<StatutoryPolicy>> entry:policyGroups.entrySet()){
            List<StatutoryPolicy> matching=entry.getValue().stream().filter(StatutoryPolicy::isActive).filter(policy->{BigDecimal base=wageBase(policy,basicWage,policyGross,revision.getMonthlyCtc());return (policy.getEligibilityWageFloor()==null||base.compareTo(policy.getEligibilityWageFloor())>=0)&&(policy.getEligibilityWageCeiling()==null||base.compareTo(policy.getEligibilityWageCeiling())<=0);}).toList();
            if(matching.size()>1)throw new BusinessRuleViolationException("Overlapping statutory policy tiers for "+entry.getKey()+" in jurisdiction "+jurisdiction+".");
            if(matching.isEmpty())continue;
            StatutoryPolicy policy=matching.getFirst();BigDecimal base=wageBase(policy,basicWage,gross,revision.getMonthlyCtc());if(policy.getContributionWageCap()!=null)base=base.min(policy.getContributionWageCap());
            BigDecimal employeeAmount=policyAmount(base,policy.getEmployeeRate(),policy.getEmployeeFixed(),policy.getCalculationMode());
            BigDecimal employerAmount=policyAmount(base,policy.getEmployerRate(),policy.getEmployerFixed(),policy.getCalculationMode());
            if(employeeAmount.signum()>0){PayrollLineItem line=line(p,policy.getPolicyCode(),policy.getComponentName(),SalaryComponent.Category.EMPLOYEE_DEDUCTION,employeeAmount);applyPolicySnapshot(line,policy,base,policy.getEmployeeRate());p.getLines().add(line);deduct=deduct.add(employeeAmount);}
            if(employerAmount.signum()>0){PayrollLineItem line=line(p,policy.getPolicyCode(),policy.getComponentName()+" (Employer)",SalaryComponent.Category.EMPLOYER_CONTRIBUTION,employerAmount);applyPolicySnapshot(line,policy,base,policy.getEmployerRate());p.getLines().add(line);employer=employer.add(employerAmount);}
        }
        p.setGross(gross.setScale(2, RoundingMode.HALF_UP));
        p.setDeductions(deduct.setScale(2, RoundingMode.HALF_UP));
        p.setEmployerContributions(employer.setScale(2, RoundingMode.HALF_UP));
        p.setNet(p.getGross().subtract(p.getDeductions()).setScale(2, RoundingMode.HALF_UP));
        if (p.getNet().signum() < 0)
            throw new BusinessRuleViolationException("Deductions exceed gross earnings for employee " + employee.getUsername() + ".");

    }

    private PayrollLineItem line(EmployeePayroll p, String code, String name, SalaryComponent.Category category, BigDecimal amount) {
        PayrollLineItem x = new PayrollLineItem();
        x.setEmployeePayroll(p);
        x.setComponentCode(code);
        x.setComponentName(name);
        x.setCategory(category);
        x.setAmount(amount);
        return x;
    }

    private List<StatutoryPolicy> policiesFor(String jurisdiction,LocalDate periodEnd){
        return statutoryPolicies.effectivePolicies(jurisdiction, periodEnd);
    }

    private BigDecimal wageBase(StatutoryPolicy policy,BigDecimal basic,BigDecimal gross,BigDecimal ctc){
        return statutoryPolicies.wageBase(policy, basic, gross, ctc);
    }

    private BigDecimal policyAmount(BigDecimal base,BigDecimal rate,BigDecimal fixed,StatutoryPolicy.CalculationMode mode){
        return statutoryPolicies.calculate(base, rate, fixed, mode);
    }

    private void applyPolicySnapshot(PayrollLineItem line,StatutoryPolicy policy,BigDecimal base,BigDecimal rate){
        statutoryPolicies.snapshot(line, policy, base, rate);
    }
}
