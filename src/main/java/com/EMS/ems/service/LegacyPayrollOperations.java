package com.EMS.ems.service;

import com.EMS.ems.dto.PayrollRequest;
import com.EMS.ems.dto.PayrollResponse;

import java.util.List;

public interface LegacyPayrollOperations {
    PayrollResponse generatePayroll(Long employeeId, PayrollRequest request);
    List<PayrollResponse> getEmployeePayroll(Long employeeId);
    List<PayrollResponse> getMonthlyPayroll(Integer year, Integer month);
    List<PayrollResponse> getEmployeePayrollByUsername(String username);
}
