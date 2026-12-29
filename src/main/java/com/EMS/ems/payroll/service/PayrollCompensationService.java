package com.EMS.ems.payroll.service;

import com.EMS.ems.payroll.dto.PayrollProfileInput;
import com.EMS.ems.payroll.dto.RevisionInput;
import com.EMS.ems.payroll.dto.StructureInput;
import com.EMS.ems.payroll.entity.PayrollEmployeeProfile;
import com.EMS.ems.payroll.entity.SalaryRevision;
import com.EMS.ems.payroll.entity.SalaryStructure;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Compatibility facade for salary structure, profile, and revision operations. */
@Service
public class PayrollCompensationService implements PayrollCompensationOperations {
    private final SalaryStructureService structures;
    private final PayrollProfileService profiles;
    private final SalaryRevisionService revisions;

    public PayrollCompensationService(
            SalaryStructureService structures,
            PayrollProfileService profiles,
            SalaryRevisionService revisions) {
        this.structures = structures;
        this.profiles = profiles;
        this.revisions = revisions;
    }

    @Override
    public SalaryStructure createStructure(StructureInput input) {
        return structures.createStructure(input);
    }

    @Override
    public SalaryStructure updateStructure(long id, StructureInput input) {
        return structures.updateStructure(id, input);
    }

    @Override
    public List<SalaryStructure> structures() {
        return structures.structures();
    }

    @Override
    public SalaryRevision assignRevision(RevisionInput input) {
        return revisions.assignRevision(input);
    }

    @Override
    public List<SalaryRevision> revisions(long employeeId) {
        return revisions.revisions(employeeId);
    }

    @Override
    public Map<String, Object> mySalary(String username) {
        return revisions.mySalary(username);
    }

    @Override
    public PayrollEmployeeProfile saveProfile(long employeeId, PayrollProfileInput input) {
        return profiles.saveProfile(employeeId, input);
    }

    @Override
    public Optional<PayrollEmployeeProfile> profile(long employeeId) {
        return profiles.profile(employeeId);
    }
}
