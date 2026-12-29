package com.EMS.ems.payroll.service;

import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.*;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
class PayrollPaymentService {
    private final EmployeePayrollRepository payrolls; private final PayrollPaymentRepository payments; private final PayrollApprovalHistoryRepository history; private final PayrollViewMapper viewMapper;
    PayrollPaymentService(EmployeePayrollRepository payrolls, PayrollPaymentRepository payments, PayrollApprovalHistoryRepository history, PayrollViewMapper viewMapper) { this.payrolls=payrolls; this.payments=payments; this.history=history; this.viewMapper=viewMapper; }    @Transactional
    public PayrollView recordPayment(long payrollId, PaymentInput i, String actor) {
        EmployeePayroll p = payrolls.findById(payrollId).orElseThrow(() -> new BusinessRuleViolationException("Payroll employee row was not found."));
        if (p.getPayrollRun().getStatus() != PayrollRun.Status.APPROVED && p.getPayrollRun().getStatus() != PayrollRun.Status.PROCESSING)
            throw new BusinessRuleViolationException("Payments can only be recorded on an approved run.");
        PayrollPayment.Status paymentStatus;
        try {
            paymentStatus = PayrollPayment.Status.valueOf(i.status().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new BusinessRuleViolationException("Payment status must be SUCCESS or FAILED.");
        }
        BigDecimal previouslyPaid = payments.findByEmployeePayroll(p).stream().filter(x -> x.getStatus() == PayrollPayment.Status.SUCCESS).map(PayrollPayment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paymentStatus == PayrollPayment.Status.SUCCESS && previouslyPaid.add(i.amount()).compareTo(p.getNet()) > 0)
            throw new BusinessRuleViolationException("Recorded payments cannot exceed the employee net salary.");
        PayrollPayment payment = new PayrollPayment();
        payment.setEmployeePayroll(p);
        payment.setAmount(i.amount());
        payment.setPaymentDate(i.paymentDate());
        payment.setStatus(paymentStatus);
        payment.setReference(i.reference());
        payment.setRecordedBy(actor);
        payments.save(payment);
        if (payment.getStatus() == PayrollPayment.Status.FAILED) p.setStatus(EmployeePayroll.Status.PAYMENT_FAILED);
        else
            p.setStatus(previouslyPaid.add(i.amount()).compareTo(p.getNet()) >= 0 ? EmployeePayroll.Status.PAID : EmployeePayroll.Status.PARTIALLY_PAID);
        p.getPayrollRun().setStatus(PayrollRun.Status.PROCESSING);
        log(p.getPayrollRun(), actor, "PAYMENT_RECORDED", null, p.getStatus().name(), "Employee payroll " + p.getId());
        return viewMapper.toPayrollView(p);
    }

    @Transactional(readOnly = true)
    public List<PaymentView> paymentViews(long payrollId) {
        EmployeePayroll p = payrolls.findById(payrollId).orElseThrow(() -> new BusinessRuleViolationException("Payroll employee row was not found."));
        return payments.findByEmployeePayroll(p).stream().map(x -> new PaymentView(x.getId(), p.getId(), x.getAmount(), x.getPaymentDate(), x.getStatus().name(), x.getReference(), x.getRecordedBy())).toList();
    }

    private void log(PayrollRun r, String actor, String action, String previous, String next, String comment) {
        PayrollApprovalHistory h = new PayrollApprovalHistory();
        h.setPayrollRun(r);
        h.setActor(actor);
        h.setAction(action);
        h.setPreviousStatus(previous);
        h.setNewStatus(next);
        h.setComment(comment);
        history.save(h);
    }
}
