package com.EMS.ems.payroll.service;

import com.EMS.ems.payroll.dto.*;
import com.EMS.ems.payroll.entity.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Compatibility facade for the payroll API; use-case logic lives in focused services. */
@Service
public class PayrollService {
    private final PayrollCompensationOperations compensation; private final StatutoryPolicyOperations statutoryPolicies; private final PayrollCalculationService calculation; private final PayrollRunService runs; private final PayrollPaymentService payments; private final PayrollChangeService changes; private final PayslipService payslips; private final PayrollViewMapper views;
    public PayrollService(PayrollCompensationOperations compensation, StatutoryPolicyOperations statutoryPolicies, PayrollCalculationService calculation, PayrollRunService runs, PayrollPaymentService payments, PayrollChangeService changes, PayslipService payslips, PayrollViewMapper views) { this.compensation=compensation; this.statutoryPolicies=statutoryPolicies; this.calculation=calculation; this.runs=runs; this.payments=payments; this.changes=changes; this.payslips=payslips; this.views=views; }
    public SalaryStructure createStructure(StructureInput input) { return compensation.createStructure(input); }
    public EmployeeIncentive createIncentive(IncentiveInput input) { return changes.createIncentive(input); }
    public EmployeeIncentive approveIncentive(long id) { return changes.approveIncentive(id); }
    public PayrollAdjustment createAdjustment(AdjustmentInput input) { return changes.createAdjustment(input); }
    public PayrollAdjustment approveAdjustment(long id) { return changes.approveAdjustment(id); }
    public List<SalaryStructure> structures() { return compensation.structures(); }
    public PayrollEmployeeProfile saveProfile(long id, PayrollProfileInput input) { return compensation.saveProfile(id, input); }
    public Optional<PayrollEmployeeProfile> profile(long id) { return compensation.profile(id); }
    public StatutoryPolicy createPolicy(StatutoryPolicyInput input, String actor) { return statutoryPolicies.create(input, actor); }
    public List<StatutoryPolicy> statutoryPolicies() { return statutoryPolicies.findAll(); }
    public void requirePayrollReadPermission(Authentication authentication) { statutoryPolicies.requireReadPermission(authentication); }
    public PayrollRun getRun(long id) { return runs.getRun(id); }
    public PayrollView payrollEmployee(long id) { return runs.payrollEmployee(id); }
    public SalaryStructure updateStructure(long id, StructureInput input) { return compensation.updateStructure(id, input); }
    public SalaryRevision assignRevision(RevisionInput input) { return compensation.assignRevision(input); }
    public List<SalaryRevision> revisions(long id) { return compensation.revisions(id); }
    public Map<String,Object> mySalary(String username) { return compensation.mySalary(username); }
    public PayrollRun createRun(RunInput input, String actor) { return runs.createRun(input, actor); }
    public List<PayrollView> calculate(long id, RunCalculationInput input) { return calculation.calculate(id, input); }
    public PayrollRun approve(long id, String actor) { return runs.approve(id, actor); }
    public PayrollView recordPayment(long id, PaymentInput input, String actor) { return payments.recordPayment(id, input, actor); }
    public PayrollRun close(long id, String actor) { return runs.close(id, actor); }
    public Payslip generatePayslip(long id) { return payslips.generatePayslip(id); }
    public Payslip correctPayslip(long id, String reason) { return payslips.correctPayslip(id, reason); }
    public List<PayslipView> myPayslips(String username, Integer year) { return payslips.myPayslips(username, year); }
    public Payslip myPayslip(Long id, String username) { return payslips.myPayslip(id, username); }
    public List<PayslipView> allPayslips() { return payslips.allPayslips(); }
    public Payslip adminPayslip(long id) { return payslips.adminPayslip(id); }
    public PayslipView payslipView(Payslip slip) { return payslips.payslipView(slip); }
    public List<PayrollView> runEmployees(long id) { return runs.runEmployees(id); }
    public List<PaymentView> paymentViews(long id) { return payments.paymentViews(id); }
    public EmployeeIncentive incentive(long id) { return changes.incentive(id); }
    public PayrollAdjustment adjustment(long id) { return changes.adjustment(id); }
    public List<PayrollRun> allRuns() { return runs.allRuns(); }
    public List<PayrollLineView> lines(EmployeePayroll payroll) { return views.lines(payroll); }
}