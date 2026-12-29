package com.EMS.ems.payroll.service;

import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.PayrollView;
import com.EMS.ems.payroll.dto.RunInput;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
class PayrollRunService {
    private final PayrollRunRepository runs; private final EmployeePayrollRepository payrolls; private final PayrollApprovalHistoryRepository history; private final PayrollViewMapper viewMapper;
    PayrollRunService(PayrollRunRepository runs, EmployeePayrollRepository payrolls, PayrollApprovalHistoryRepository history, PayrollViewMapper viewMapper) { this.runs=runs; this.payrolls=payrolls; this.history=history; this.viewMapper=viewMapper; }    @Transactional(readOnly = true)
    public PayrollRun getRun(long id) {
        return run(id);
    }

    @Transactional(readOnly = true)
    public PayrollView payrollEmployee(long id) {
        EmployeePayroll payroll = payrolls.findById(id)
                .orElseThrow(() -> new BusinessRuleViolationException("Payroll employee row was not found."));
        return viewMapper.toPayrollView(payroll);
    }

    @Transactional
    public PayrollRun createRun(RunInput input, String actor) {
        if (runs.findByYearAndMonth(input.year(), input.month()).isPresent())
            throw new BusinessRuleViolationException("A payroll run already exists for that month.");
        PayrollRun r = new PayrollRun();
        r.setYear(input.year());
        r.setMonth(input.month());
        r.setCreatedBy(actor);
        PayrollRun saved = runs.save(r);
        log(saved, actor, "CREATED", null, saved.getStatus().name(), null);
        return saved;
    }

    @Transactional
    public PayrollRun approve(long id, String actor) {
        PayrollRun r = run(id);
        if (r.getStatus() != PayrollRun.Status.CALCULATED)
            throw new BusinessRuleViolationException("Only a calculated run can be approved.");
        r.setStatus(PayrollRun.Status.APPROVED);
        r.setApprovedBy(actor);
        r.setApprovedAt(LocalDateTime.now());
        log(r, actor, "APPROVED", "CALCULATED", "APPROVED", null);
        return r;
    }

    @Transactional
    public PayrollRun close(long id, String actor) {
        PayrollRun r = run(id);
        List<EmployeePayroll> rows = payrolls.findByPayrollRunOrderByEmployeeId(r);
        if (r.getStatus() != PayrollRun.Status.PROCESSING || rows.stream().anyMatch(p -> p.getStatus() != EmployeePayroll.Status.PAID))
            throw new BusinessRuleViolationException("All employee payments must be completed before closing payroll.");
        r.setStatus(PayrollRun.Status.CLOSED);
        r.setClosedAt(LocalDateTime.now());
        log(r, actor, "CLOSED", "PROCESSING", "CLOSED", null);
        return r;
    }

    @Transactional(readOnly = true)
    public List<PayrollView> runEmployees(long runId) {
        return payrolls.findByPayrollRunOrderByEmployeeId(run(runId)).stream().map(viewMapper::toPayrollView).toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollRun> allRuns() {
        return runs.findAll();
    }

    private PayrollRun run(long id) {
        return runs.findById(id).orElseThrow(() -> new BusinessRuleViolationException("Payroll run was not found."));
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
