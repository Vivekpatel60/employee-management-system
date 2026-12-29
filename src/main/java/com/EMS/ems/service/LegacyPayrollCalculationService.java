package com.EMS.ems.service;
import com.EMS.ems.dto.PayrollRequest;
import com.EMS.ems.dto.PayrollResponse;
import com.EMS.ems.entity.*;
import com.EMS.ems.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.List;
@Service
class LegacyPayrollCalculationService {
 private final EmployeeRepository employees; private final SalaryStructureRepository salaries; private final PayrollRecordRepository payrolls; private final LeaveApplicationRepository leaves; private final CompanyCalendarDayRepository calendar; private final LegacyPayrollResponseMapper mapper;
 LegacyPayrollCalculationService(EmployeeRepository employees,SalaryStructureRepository salaries,PayrollRecordRepository payrolls,LeaveApplicationRepository leaves,CompanyCalendarDayRepository calendar,LegacyPayrollResponseMapper mapper){this.employees=employees;this.salaries=salaries;this.payrolls=payrolls;this.leaves=leaves;this.calendar=calendar;this.mapper=mapper; }

    @Transactional
    public PayrollResponse generatePayroll(Long employeeId, PayrollRequest request) {
        Employee employee = employees.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        if (request.month() < 1 || request.month() > 12)
            throw new IllegalArgumentException("Invalid payroll month");
        if (request.year() < 2000)
            throw new IllegalArgumentException("Invalid payroll year");
        if (request.workingDays() == null || request.workingDays() <= 0)
            throw new IllegalArgumentException("Working days must be greater than zero");
        if (payrolls.findByEmployee_IdAndPayrollYearAndPayrollMonth(
                employeeId, request.year(), request.month()).isPresent())
            throw new IllegalArgumentException("Payroll already generated for this employee and month");

        SalaryStructure salary = salaries.findByEmployee_Id(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Salary structure not found"));
        int unpaidLeaveDays = calculateUnpaidLeaveDays(employeeId, request.year(), request.month());
        if (unpaidLeaveDays > request.workingDays())
            throw new IllegalArgumentException("Calculated unpaid leave days exceed monthly working days");

        BigDecimal gross = salary.getBasic().add(salary.getHra())
                .add(salary.getConveyance()).add(salary.getSpecialAllowance());
        BigDecimal pf = percentage(salary.getBasic(), salary.getPfPercentage());
        BigDecimal tds = percentage(gross, salary.getTdsPercentage());
        BigDecimal unpaidDeduction = gross.multiply(BigDecimal.valueOf(unpaidLeaveDays))
                .divide(BigDecimal.valueOf(request.workingDays()), 2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(pf).subtract(tds).subtract(unpaidDeduction);

        PayrollRecord record = new PayrollRecord();
        record.setEmployee(employee);
        record.setPayrollYear(request.year());
        record.setPayrollMonth(request.month());
        record.setWorkingDays(request.workingDays());
        record.setUnpaidLeaveDays(unpaidLeaveDays);
        record.setBasic(salary.getBasic());
        record.setHra(salary.getHra());
        record.setConveyance(salary.getConveyance());
        record.setSpecialAllowance(salary.getSpecialAllowance());
        record.setGross(gross);
        record.setPfPercentage(salary.getPfPercentage());
        record.setTdsPercentage(salary.getTdsPercentage());
        record.setPfDeduction(pf);
        record.setTdsDeduction(tds);
        record.setUnpaidLeaveDeduction(unpaidDeduction);
        record.setNetSalary(net);
        return mapper.toResponse(payrolls.save(record));
    }

    private int calculateUnpaidLeaveDays(Long employeeId, int year, int month) {
        YearMonth payrollMonth = YearMonth.of(year, month);
        LocalDate monthStart = payrollMonth.atDay(1);
        LocalDate monthEnd = payrollMonth.atEndOfMonth();
        List<LeaveApplication> approved = leaves
                .findByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employeeId, LeaveStatus.APPROVED, monthEnd, monthStart);
        int totalUnpaidDays = 0;
        for (LeaveApplication leave : approved) {
            List<CompanyCalendarDay> days = calendar
                    .findByCalendarDateBetweenOrderByCalendarDateAsc(
                            leave.getStartDate(), leave.getEndDate());
            int paidDaysRemaining = leave.getPaidLeaveDays();
            for (CompanyCalendarDay day : days) {
                if (!day.isWorkingDay()) continue;
                boolean insidePayrollMonth = !day.getCalendarDate().isBefore(monthStart)
                        && !day.getCalendarDate().isAfter(monthEnd);
                if (paidDaysRemaining > 0) {
                    paidDaysRemaining--;
                } else if (insidePayrollMonth) {
                    totalUnpaidDays++;
                }
            }
        }
        return totalUnpaidDays;
    }

    private BigDecimal percentage(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
