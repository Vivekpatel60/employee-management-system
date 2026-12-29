package com.EMS.ems.service;
import com.EMS.ems.dto.PayrollResponse;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.PayrollRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
class LegacyPayrollHistoryService {
 private final EmployeeRepository employees; private final PayrollRecordRepository payrolls; private final LegacyPayrollResponseMapper mapper;
 LegacyPayrollHistoryService(EmployeeRepository employees,PayrollRecordRepository payrolls,LegacyPayrollResponseMapper mapper){this.employees=employees;this.payrolls=payrolls;this.mapper=mapper; }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getEmployeePayroll(Long employeeId) {
        return payrolls.findByEmployee_IdOrderByPayrollYearDescPayrollMonthDesc(employeeId)
                .stream().map(mapper::toResponse).toList(); }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getMonthlyPayroll(Integer year, Integer month) {
        return payrolls.findByPayrollYearAndPayrollMonth(year, month)
                .stream().map(mapper::toResponse).toList(); }

    @Transactional(readOnly = true)
    public List<PayrollResponse> getEmployeePayrollByUsername(String username) {
        Employee employee = employees.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        return getEmployeePayroll(employee.getId());
    }
}
