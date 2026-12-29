package com.EMS.ems.payroll.service;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.PayrollProfileInput;
import com.EMS.ems.payroll.entity.PayrollEmployeeProfile;
import com.EMS.ems.payroll.repository.PayrollEmployeeProfileRepository;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.Locale;
@Service
class PayrollProfileService {
 private final EmployeeRepository employees; private final PayrollEmployeeProfileRepository profiles;
 PayrollProfileService(EmployeeRepository employees, PayrollEmployeeProfileRepository profiles) { this.employees=employees; this.profiles=profiles; }

    @Transactional
    public PayrollEmployeeProfile saveProfile(long employeeId, PayrollProfileInput input) {
        Employee employee = findEmployee(employeeId);
        if (employee.getRole() != Role.EMPLOYEE)
            throw new BusinessRuleViolationException("Payroll profile can only be assigned to an employee account.");
        PayrollEmployeeProfile profile = profiles.findByEmployee(employee)
                .orElseGet(PayrollEmployeeProfile::new);
        profile.setEmployee(employee);
        profile.setEmployeeCode(input.employeeCode().trim());
        profile.setDepartment(input.department());
        profile.setDesignation(input.designation());
        profile.setJoiningDate(input.joiningDate());
        profile.setBankAccountLastFour(input.bankAccountLastFour());
        profile.setJurisdictionCode(input.jurisdictionCode().trim().toUpperCase(Locale.ROOT));
        return profiles.save(profile); }

    @Transactional(readOnly = true)
    public Optional<PayrollEmployeeProfile> profile(long employeeId) {
        return profiles.findByEmployee(findEmployee(employeeId));
    }

    private Employee findEmployee(long employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> new BusinessRuleViolationException("Employee was not found."));
    }
}
