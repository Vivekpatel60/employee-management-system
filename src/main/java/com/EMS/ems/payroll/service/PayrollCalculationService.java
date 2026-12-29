package com.EMS.ems.payroll.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.AttendanceInput;
import com.EMS.ems.payroll.dto.PayrollView;
import com.EMS.ems.payroll.dto.RunCalculationInput;
import com.EMS.ems.payroll.entity.EmployeePayroll;
import com.EMS.ems.payroll.entity.PayrollEmployeeProfile;
import com.EMS.ems.payroll.entity.PayrollRun;
import com.EMS.ems.payroll.entity.SalaryRevision;
import com.EMS.ems.payroll.repository.EmployeePayrollRepository;
import com.EMS.ems.payroll.repository.PayrollEmployeeProfileRepository;
import com.EMS.ems.payroll.repository.PayrollRunRepository;
import com.EMS.ems.payroll.repository.SalaryRevisionRepository;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
class PayrollCalculationService {
    private final EmployeeRepository employees;
    private final PayrollEmployeeProfileRepository profileRepository;
    private final SalaryRevisionRepository revisions;
    private final PayrollRunRepository runs;
    private final EmployeePayrollRepository payrolls;
    private final PayrollViewMapper viewMapper;
    private final PayrollAttendanceService attendanceService;
    private final PayrollLineCalculationService lineCalculator;

    PayrollCalculationService(
            EmployeeRepository employees,
            PayrollEmployeeProfileRepository profileRepository,
            SalaryRevisionRepository revisions,
            PayrollRunRepository runs,
            EmployeePayrollRepository payrolls,
            PayrollViewMapper viewMapper,
            PayrollAttendanceService attendanceService,
            PayrollLineCalculationService lineCalculator) {
        this.employees = employees;
        this.profileRepository = profileRepository;
        this.revisions = revisions;
        this.runs = runs;
        this.payrolls = payrolls;
        this.viewMapper = viewMapper;
        this.attendanceService = attendanceService;
        this.lineCalculator = lineCalculator;
    }

    @Transactional
    public List<PayrollView> calculate(long runId, RunCalculationInput input) {
        PayrollRun run = runs.findById(runId)
                .orElseThrow(() -> new BusinessRuleViolationException("Payroll run was not found."));
        if (run.getStatus() != PayrollRun.Status.DRAFT) {
            throw new BusinessRuleViolationException("Only a draft payroll run can be calculated.");
        }

        LocalDate start = LocalDate.of(run.getYear(), run.getMonth(), 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        int configuredWorkingDays = attendanceService.configuredWorkingDays(start, end);
        Map<Long, AttendanceInput> supplied = new HashMap<>();
        if (input != null && input.employees() != null) {
            input.employees().forEach(employee -> supplied.put(employee.employeeId(), employee.attendance()));
        }

        List<Employee> eligible = employees.findAllByRole(Role.EMPLOYEE).stream()
                .filter(Employee::isEnabled)
                .toList();
        if (eligible.isEmpty()) {
            throw new BusinessRuleViolationException("No enabled employee accounts are available.");
        }

        for (Employee employee : eligible) {
            AttendanceInput attendance = attendanceService.resolve(
                    employee, start, end, supplied.get(employee.getId()), configuredWorkingDays);
            SalaryRevision revision = revisions.findByEmployeeOrderByEffectiveFromDesc(employee).stream()
                    .filter(item -> !item.getEffectiveFrom().isAfter(end)
                            && (item.getEffectiveTo() == null || !item.getEffectiveTo().isBefore(start)))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleViolationException(
                            "No effective salary revision for employee " + employee.getUsername() + "."));

            EmployeePayroll payroll = createPayrollSnapshot(run, employee, revision, attendance);
            lineCalculator.calculate(
                    payroll, employee, revision, attendance, run,
                    payroll.getJurisdictionSnapshot(), end);
            payrolls.save(payroll);
        }

        run.setStatus(PayrollRun.Status.CALCULATED);
        return payrolls.findByPayrollRunOrderByEmployeeId(run).stream()
                .map(viewMapper::toPayrollView)
                .toList();
    }

    private EmployeePayroll createPayrollSnapshot(
            PayrollRun run, Employee employee, SalaryRevision revision, AttendanceInput attendance) {
        EmployeePayroll payroll = new EmployeePayroll();
        payroll.setPayrollRun(run);
        payroll.setEmployee(employee);
        payroll.setSalaryRevision(revision);

        PayrollEmployeeProfile profile = profileRepository.findByEmployee(employee).orElse(null);
        payroll.setJurisdictionSnapshot(profile == null ? "IN" : profile.getJurisdictionCode());
        if (profile != null) {
            payroll.setEmployeeCodeSnapshot(profile.getEmployeeCode());
            payroll.setDepartmentSnapshot(profile.getDepartment());
            payroll.setDesignationSnapshot(profile.getDesignation());
            payroll.setJoiningDateSnapshot(profile.getJoiningDate());
            payroll.setMaskedBankAccountSnapshot(
                    profile.getBankAccountLastFour() == null ? null : "****" + profile.getBankAccountLastFour());
        }

        payroll.setWorkingDays(attendance.workingDays());
        payroll.setPresentDays(attendance.presentDays());
        payroll.setPaidLeaveDays(attendance.paidLeaveDays());
        payroll.setUnpaidLeaveDays(attendance.unpaidLeaveDays());
        payroll.setPayableDays(attendance.presentDays() + attendance.paidLeaveDays());
        return payroll;
    }
}