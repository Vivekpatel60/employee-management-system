package com.EMS.ems.service;

import com.EMS.ems.dto.SalaryResponse;
import com.EMS.ems.dto.SalaryStructureRequest;

public interface SalaryStructureOperations {
    SalaryResponse saveSalary(Long employeeId, SalaryStructureRequest request);
    SalaryResponse getSalary(Long employeeId);
    SalaryResponse getSalaryByUsername(String username);
}
