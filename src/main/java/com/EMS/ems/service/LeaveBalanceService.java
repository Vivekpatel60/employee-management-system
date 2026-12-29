package com.EMS.ems.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.EmployeeLeaveBalance;
import com.EMS.ems.repository.EmployeeLeaveBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Owns annual leave balance creation and paid-day accounting. */
@Service
public class LeaveBalanceService {
    private static final int ANNUAL_PAID_LEAVE = 15;
    private final EmployeeLeaveBalanceRepository balances;

    public LeaveBalanceService(EmployeeLeaveBalanceRepository balances) {
        this.balances = balances;
    }

    @Transactional
    public EmployeeLeaveBalance getOrCreate(Employee employee, int year) {
        return balances.findByEmployee_IdAndLeaveYear(employee.getId(), year)
                .orElseGet(() -> {
                    EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
                    balance.setEmployee(employee);
                    balance.setLeaveYear(year);
                    balance.setAllocatedDays(ANNUAL_PAID_LEAVE);
                    balance.setUsedDays(0);
                    return balances.save(balance);
                });
    }

    @Transactional
    public int allocatePaidDays(Employee employee, int year, int requestedDays) {
        getOrCreate(employee, year);
        EmployeeLeaveBalance balance = balances.findByEmployeeAndYearForUpdate(employee.getId(), year)
                .orElseThrow(() -> new IllegalStateException("Leave balance not found"));
        int paidDays = Math.min(requestedDays, balance.getRemainingDays());
        balance.setUsedDays(balance.getUsedDays() + paidDays);
        balances.save(balance);
        return paidDays;
    }

    @Transactional
    public void restorePaidDays(Long employeeId, int year, int paidDays) {
        EmployeeLeaveBalance balance = balances.findByEmployeeAndYearForUpdate(employeeId, year)
                .orElseThrow(() -> new IllegalStateException("Leave balance not found"));
        if (balance.getUsedDays() < paidDays) {
            throw new IllegalStateException(
                    "Leave balance is inconsistent. Cancellation cannot be completed.");
        }
        balance.setUsedDays(balance.getUsedDays() - paidDays);
        balances.save(balance);
    }
}
