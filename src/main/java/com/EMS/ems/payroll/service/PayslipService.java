package com.EMS.ems.payroll.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.PayslipView;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.*;
import com.EMS.ems.payroll.service.PayrollSnapshotPdfService;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
class PayslipService {
    private final EmployeeRepository employees; private final EmployeePayrollRepository payrolls; private final PayrollPaymentRepository payments; private final PayslipRepository payslips; private final PayrollSnapshotPdfService pdf; private final PayrollViewMapper viewMapper;
    PayslipService(EmployeeRepository employees, EmployeePayrollRepository payrolls, PayrollPaymentRepository payments, PayslipRepository payslips, PayrollSnapshotPdfService pdf, PayrollViewMapper viewMapper) { this.employees=employees; this.payrolls=payrolls; this.payments=payments; this.payslips=payslips; this.pdf=pdf; this.viewMapper=viewMapper; }    @Transactional
    public Payslip generatePayslip(long payrollId) {
        EmployeePayroll p = payrolls.findById(payrollId).orElseThrow(() -> new BusinessRuleViolationException("Payroll employee row was not found."));
        if (p.getPayrollRun().getStatus() != PayrollRun.Status.APPROVED && p.getPayrollRun().getStatus() != PayrollRun.Status.PROCESSING && p.getPayrollRun().getStatus() != PayrollRun.Status.PAID && p.getPayrollRun().getStatus() != PayrollRun.Status.CLOSED)
            throw new BusinessRuleViolationException("Payslips require an approved payroll run.");
        if (payslips.findFirstByEmployeePayrollOrderByVersionDesc(p).isPresent())
            throw new BusinessRuleViolationException("A payslip already exists; use the authorized correction workflow.");
        Payslip s = new Payslip();
        s.setEmployee(p.getEmployee());
        s.setEmployeePayroll(p);
        s.setPayslipNumber("EMS-" + p.getPayrollRun().getYear() + String.format("%02d", p.getPayrollRun().getMonth()) + "-" + p.getEmployee().getId() + "-1");
        s.setSnapshot(snapshot(p));
        String status = p.getStatus().name();
        String date = payments.findByEmployeePayroll(p).stream().filter(x -> x.getStatus() == PayrollPayment.Status.SUCCESS).map(x -> x.getPaymentDate().toString()).max(String::compareTo).orElse("Not paid");
        s.setPdfData(pdf.render(s.getPayslipNumber(), p, status, date));
        return payslips.save(s);
    }

    @Transactional
    public Payslip correctPayslip(long id, String reason) {
        if (reason == null || reason.isBlank())
            throw new BusinessRuleViolationException("A correction reason is required.");
        Payslip previous = adminPayslip(id);
        EmployeePayroll p = previous.getEmployeePayroll();
        Payslip s = new Payslip();
        s.setEmployee(p.getEmployee());
        s.setEmployeePayroll(p);
        s.setSupersedes(previous);
        s.setVersion(previous.getVersion() + 1);
        s.setPayslipNumber("EMS-" + p.getPayrollRun().getYear() + String.format("%02d", p.getPayrollRun().getMonth()) + "-" + p.getEmployee().getId() + "-" + s.getVersion());
        s.setSnapshot(snapshot(p) + "\nCORRECTION: " + reason.trim());
        String date = payments.findByEmployeePayroll(p).stream().filter(x -> x.getStatus() == PayrollPayment.Status.SUCCESS).map(x -> x.getPaymentDate().toString()).max(String::compareTo).orElse("Not paid");
        s.setPdfData(pdf.render(s.getPayslipNumber(), p, p.getStatus().name(), date));
        return payslips.save(s);
    }

    @Transactional(readOnly = true)
    public List<PayslipView> myPayslips(String username, Integer year) {
        Employee employee = employees.findByUsernameIgnoreCase(username).orElseThrow(() -> new BusinessRuleViolationException("Employee account was not found."));
        return payslips.findByEmployeeOrderByGeneratedAtDesc(employee).stream().filter(s -> year == null || s.getEmployeePayroll().getPayrollRun().getYear() == year).map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public Payslip myPayslip(Long id, String username) {
        Employee e = employees.findByUsernameIgnoreCase(username).orElseThrow(() -> new BusinessRuleViolationException("Employee account was not found."));
        return payslips.findByIdAndEmployee(id, e).orElseThrow(() -> new BusinessRuleViolationException("Payslip was not found."));
    }

    @Transactional(readOnly = true)
    public List<PayslipView> allPayslips() {
        return payslips.findAll().stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public Payslip adminPayslip(long id) {
        return payslips.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Payslip was not found."));
    }

    @Transactional(readOnly = true)
    public PayslipView payslipView(Payslip slip) {
        return view(slip);
    }

    private String snapshot(EmployeePayroll p) {
        return "{\"employeeId\":" + p.getEmployee().getId() + ",\"employeeCode\":\"" + p.getEmployeeCodeSnapshot() + "\",\"department\":\"" + p.getDepartmentSnapshot() + "\",\"designation\":\"" + p.getDesignationSnapshot() + "\",\"joiningDate\":\"" + p.getJoiningDateSnapshot() + "\",\"maskedBankAccount\":\"" + p.getMaskedBankAccountSnapshot() + "\",\"year\":" + p.getPayrollRun().getYear() + ",\"month\":" + p.getPayrollRun().getMonth() + ",\"gross\":\"" + p.getGross() + "\",\"deductions\":\"" + p.getDeductions() + "\",\"net\":\"" + p.getNet() + "\"}";
    }
    private PayslipView view(Payslip s) {
        EmployeePayroll p = s.getEmployeePayroll();
        String date = payments.findByEmployeePayroll(p).stream().filter(x -> x.getStatus() == PayrollPayment.Status.SUCCESS).map(x -> x.getPaymentDate().toString()).max(String::compareTo).orElse("Not paid");
        return new PayslipView(s.getId(), s.getPayslipNumber(), s.getVersion(), p.getPayrollRun().getYear(), p.getPayrollRun().getMonth(), (p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName()).trim(), p.getEmployee().getUsername(), p.getGross(), p.getDeductions(), p.getNet(), p.getStatus().name(), date, viewMapper.lines(p));
    }
}
