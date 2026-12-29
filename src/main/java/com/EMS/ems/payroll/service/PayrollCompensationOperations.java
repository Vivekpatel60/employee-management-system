package com.EMS.ems.payroll.service;

import com.EMS.ems.payroll.dto.PayrollProfileInput;
import com.EMS.ems.payroll.dto.RevisionInput;
import com.EMS.ems.payroll.dto.StructureInput;
import com.EMS.ems.payroll.entity.PayrollEmployeeProfile;
import com.EMS.ems.payroll.entity.SalaryRevision;
import com.EMS.ems.payroll.entity.SalaryStructure;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PayrollCompensationOperations {
    SalaryStructure createStructure(StructureInput input);
    SalaryStructure updateStructure(long id, StructureInput input);
    List<SalaryStructure> structures();
    SalaryRevision assignRevision(RevisionInput input);
    List<SalaryRevision> revisions(long employeeId);
    Map<String, Object> mySalary(String username);
    PayrollEmployeeProfile saveProfile(long employeeId, PayrollProfileInput input);
    Optional<PayrollEmployeeProfile> profile(long employeeId);
}
