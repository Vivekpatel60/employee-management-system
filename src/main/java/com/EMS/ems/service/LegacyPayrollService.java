package com.EMS.ems.service;
import com.EMS.ems.dto.PayrollRequest;
import com.EMS.ems.dto.PayrollResponse;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class LegacyPayrollService implements LegacyPayrollOperations {
 private final LegacyPayrollCalculationService calculation; private final LegacyPayrollHistoryService history;
 public LegacyPayrollService(LegacyPayrollCalculationService calculation,LegacyPayrollHistoryService history){this.calculation=calculation;this.history=history;}
 @Override public PayrollResponse generatePayroll(Long employeeId,PayrollRequest request){return calculation.generatePayroll(employeeId,request);}
 @Override public List<PayrollResponse> getEmployeePayroll(Long employeeId){return history.getEmployeePayroll(employeeId);}
 @Override public List<PayrollResponse> getMonthlyPayroll(Integer year,Integer month){return history.getMonthlyPayroll(year,month);}
 @Override public List<PayrollResponse> getEmployeePayrollByUsername(String username){return history.getEmployeePayrollByUsername(username);}
}