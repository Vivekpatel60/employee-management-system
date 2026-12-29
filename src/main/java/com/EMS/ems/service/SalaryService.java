package com.EMS.ems.service;

import com.EMS.ems.dto.PayrollRequest;
import com.EMS.ems.dto.PayrollResponse;
import com.EMS.ems.dto.SalaryResponse;
import com.EMS.ems.dto.SalaryStructureRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/** Application facade that composes salary setup and legacy payroll use cases. */
@Service
public class SalaryService implements SalaryOperations {
    private final SalaryStructureOperations salaryStructures;
    private final LegacyPayrollOperations payroll;

    public SalaryService(SalaryStructureOperations salaryStructures,
                         LegacyPayrollOperations payroll) {
        this.salaryStructures = salaryStructures;
        this.payroll = payroll;
    }

    @Override
    public SalaryResponse saveSalary(Long employeeId, SalaryStructureRequest request) {
        return salaryStructures.saveSalary(employeeId, request);
    }

    @Override
    public SalaryResponse getSalary(Long employeeId) {
        return salaryStructures.getSalary(employeeId);
    }

    @Override
    public SalaryResponse getSalaryByUsername(String username) {
        return salaryStructures.getSalaryByUsername(username);
    }

    @Override
    public PayrollResponse generatePayroll(Long employeeId, PayrollRequest request) {
        return payroll.generatePayroll(employeeId, request);
    }

    @Override
    public List<PayrollResponse> getEmployeePayroll(Long employeeId) {
        return payroll.getEmployeePayroll(employeeId);
    }

    @Override
    public List<PayrollResponse> getMonthlyPayroll(Integer year, Integer month) {
        return payroll.getMonthlyPayroll(year, month);
    }

    @Override
    public List<PayrollResponse> getEmployeePayrollByUsername(String username) {
        return payroll.getEmployeePayrollByUsername(username);
    }
}
