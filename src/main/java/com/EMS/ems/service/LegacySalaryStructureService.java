package com.EMS.ems.service;

import com.EMS.ems.dto.SalaryResponse;
import com.EMS.ems.dto.SalaryStructureRequest;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.SalaryStructure;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.SalaryStructureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LegacySalaryStructureService implements SalaryStructureOperations {
    private final EmployeeRepository employees;
    private final SalaryStructureRepository salaries;

    public LegacySalaryStructureService(EmployeeRepository employees,
                                        SalaryStructureRepository salaries) {
        this.employees = employees;
        this.salaries = salaries;
    }

    @Override
    @Transactional
    public SalaryResponse saveSalary(Long employeeId, SalaryStructureRequest request) {
        Employee employee = findEmployee(employeeId);
        SalaryStructure salary = salaries.findByEmployee_Id(employeeId)
                .orElseGet(SalaryStructure::new);
        salary.setEmployee(employee);
        salary.setBasic(request.basic());
        salary.setHra(request.hra());
        salary.setConveyance(request.conveyance());
        salary.setSpecialAllowance(request.specialAllowance());
        salary.setPfPercentage(request.pfPercentage());
        salary.setTdsPercentage(request.tdsPercentage());
        return toResponse(salaries.save(salary));
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryResponse getSalary(Long employeeId) {
        return toResponse(salaries.findByEmployee_Id(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Salary structure not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryResponse getSalaryByUsername(String username) {
        Employee employee = employees.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        return getSalary(employee.getId());
    }

    private Employee findEmployee(Long employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
    }

    private SalaryResponse toResponse(SalaryStructure salary) {
        Employee employee = salary.getEmployee();
        return new SalaryResponse(employee.getId(), employee.getUsername(), salary.getBasic(),
                salary.getHra(), salary.getConveyance(), salary.getSpecialAllowance(),
                salary.getPfPercentage(), salary.getTdsPercentage());
    }
}
