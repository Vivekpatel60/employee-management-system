package com.EMS.ems.payroll.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.*;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.*;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
class PayrollChangeService {
    private final EmployeeRepository employees; private final EmployeeIncentiveRepository incentives; private final PayrollAdjustmentRepository adjustments;
    PayrollChangeService(EmployeeRepository employees, EmployeeIncentiveRepository incentives, PayrollAdjustmentRepository adjustments) { this.employees=employees; this.incentives=incentives; this.adjustments=adjustments; }    @Transactional
    public EmployeeIncentive createIncentive(IncentiveInput i) {
        Employee e = employees.findById(i.employeeId()).orElseThrow(() -> new BusinessRuleViolationException("Employee was not found."));
        if (e.getRole() != Role.EMPLOYEE)
            throw new BusinessRuleViolationException("Incentives can only be assigned to employees.");
        EmployeeIncentive x = new EmployeeIncentive();
        x.setEmployee(e);
        x.setYear(i.year());
        x.setMonth(i.month());
        x.setRatingStars(i.ratingStars());
        x.setPercentage(i.percentage());
        x.setAmount(i.approvedAmount());
        x.setStatus(EmployeeIncentive.Status.PENDING);
        return incentives.save(x);
    }

    @Transactional
    public EmployeeIncentive approveIncentive(long id) {
        EmployeeIncentive x = incentives.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Incentive was not found."));
        if (x.getStatus() != EmployeeIncentive.Status.PENDING)
            throw new BusinessRuleViolationException("Only pending incentives can be approved.");
        x.setStatus(EmployeeIncentive.Status.APPROVED);
        return x;
    }

    @Transactional
    public PayrollAdjustment createAdjustment(AdjustmentInput i) {
        Employee e = employees.findById(i.employeeId()).orElseThrow(() -> new BusinessRuleViolationException("Employee was not found."));
        SalaryComponent.Category category;
        try {
            category = SalaryComponent.Category.valueOf(i.category().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new BusinessRuleViolationException("Unsupported adjustment category.");
        }
        if (category == SalaryComponent.Category.EMPLOYER_CONTRIBUTION)
            throw new BusinessRuleViolationException("Employer contributions cannot be entered as employee payroll adjustments.");
        PayrollAdjustment a = new PayrollAdjustment();
        a.setEmployee(e);
        a.setYear(i.year());
        a.setMonth(i.month());
        a.setComponentCode(i.componentCode().trim().toUpperCase(Locale.ROOT));
        a.setCategory(category);
        a.setAmount(i.amount());
        a.setReason(i.reason().trim());
        return adjustments.save(a);
    }

    @Transactional
    public PayrollAdjustment approveAdjustment(long id) {
        PayrollAdjustment a = adjustments.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Payroll adjustment was not found."));
        if (a.getStatus() != PayrollAdjustment.Status.PENDING)
            throw new BusinessRuleViolationException("Only pending adjustments can be approved.");
        a.setStatus(PayrollAdjustment.Status.APPROVED);
        return a;
    }

    @Transactional(readOnly = true)
    public EmployeeIncentive incentive(long id) {
        return incentives.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Incentive was not found."));
    }

    @Transactional(readOnly = true)
    public PayrollAdjustment adjustment(long id) {
        return adjustments.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Payroll adjustment was not found."));
    }
}
