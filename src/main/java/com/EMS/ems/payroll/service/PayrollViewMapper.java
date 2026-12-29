package com.EMS.ems.payroll.service;

import com.EMS.ems.payroll.dto.*;
import com.EMS.ems.payroll.entity.*;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
class PayrollViewMapper {    List<PayrollLineView> lines(EmployeePayroll p) {
        return p.getLines().stream().map(x -> new PayrollLineView(x.getComponentCode(), x.getComponentName(), x.getCategory().name(), x.getAmount(), x.getStatutoryPolicyId(), x.getStatutoryRuleVersion(), x.getStatutoryJurisdiction(), x.getStatutoryTier(), x.getStatutoryWageBase(), x.getStatutoryRate(), x.getStatutorySourceReference())).toList();
    }

    PayrollView toPayrollView(EmployeePayroll p) {
        return new PayrollView(p.getId(), p.getEmployee().getId(), (p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName()).trim(), p.getEmployee().getUsername(), p.getPayrollRun().getYear(), p.getPayrollRun().getMonth(), p.getWorkingDays(), p.getPresentDays(), p.getPaidLeaveDays(), p.getUnpaidLeaveDays(), p.getPayableDays(), p.getGross(), p.getDeductions(), p.getEmployerContributions(), p.getNet(), p.getStatus().name(), lines(p));
    }}
