package com.EMS.ems.payroll.service;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.RevisionInput;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.*;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service
class SalaryRevisionService {
 private final EmployeeRepository employees; private final PayrollSalaryStructureRepository structures; private final SalaryRevisionRepository revisions;
 SalaryRevisionService(EmployeeRepository employees, PayrollSalaryStructureRepository structures, SalaryRevisionRepository revisions) { this.employees=employees; this.structures=structures; this.revisions=revisions; }

    @Transactional
    public SalaryRevision assignRevision(RevisionInput input) {
        Employee employee = findEmployee(input.employeeId());
        if (employee.getRole() != Role.EMPLOYEE)
            throw new BusinessRuleViolationException("Salary can only be assigned to an employee account.");
        SalaryStructure structure = structures.findById(input.salaryStructureId())
                .orElseThrow(() -> new BusinessRuleViolationException("Salary structure was not found."));
        List<SalaryRevision> old = revisions.findByEmployeeOrderByEffectiveFromDesc(employee);
        if (old.stream().anyMatch(r -> r.getEffectiveFrom().equals(input.effectiveFrom())))
            throw new BusinessRuleViolationException("A salary revision already exists on that effective date.");
        old.stream().filter(r -> r.getEffectiveTo() == null && r.getEffectiveFrom().isBefore(input.effectiveFrom()))
                .findFirst().ifPresent(r -> r.setEffectiveTo(input.effectiveFrom().minusDays(1)));
        if (old.stream().anyMatch(r -> r.getEffectiveFrom().isAfter(input.effectiveFrom())
                && (r.getEffectiveTo() == null || !r.getEffectiveTo().isBefore(input.effectiveFrom()))))
            throw new BusinessRuleViolationException("Revision date overlaps an existing salary revision.");
        SalaryRevision revision = new SalaryRevision();
        revision.setEmployee(employee);
        revision.setSalaryStructure(structure);
        revision.setEffectiveFrom(input.effectiveFrom());
        revision.setAnnualCtc(structure.getAnnualCtc());
        revision.setMonthlyCtc(structure.getMonthlyCtc());
        revision.setReason(input.reason());
        return revisions.save(revision); }

    @Transactional(readOnly = true)
    public List<SalaryRevision> revisions(long employeeId) {
        return revisions.findByEmployeeOrderByEffectiveFromDesc(findEmployee(employeeId)); }

    @Transactional(readOnly = true)
    public Map<String, Object> mySalary(String username) {
        Employee employee = employees.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new BusinessRuleViolationException("Employee was not found."));
        LocalDate today = LocalDate.now();
        SalaryRevision revision = revisions.findByEmployeeOrderByEffectiveFromDesc(employee).stream()
                .filter(item -> !item.getEffectiveFrom().isAfter(today)
                        && (item.getEffectiveTo() == null || !item.getEffectiveTo().isBefore(today)))
                .findFirst().orElse(null);
        if (revision == null) return Map.of();
        SalaryStructure structure = revision.getSalaryStructure();
        List<Map<String, Object>> salaryItems = structure.getItems().stream()
                .map(item -> Map.<String, Object>of(
                        "code", item.getComponent().getCode(),
                        "name", item.getComponent().getName(),
                        "category", item.getComponent().getCategory().name(),
                        "amount", item.getMonthlyAmount(),
                        "percentage", item.getPercentage() == null
                                ? java.math.BigDecimal.ZERO : item.getPercentage()))
                .toList();
        return Map.of(
                "effectiveFrom", revision.getEffectiveFrom(),
                "annualCtc", revision.getAnnualCtc(),
                "monthlyCtc", revision.getMonthlyCtc(),
                "structureName", structure.getName(),
                "components", salaryItems);
    }

    private Employee findEmployee(long employeeId) {
        return employees.findById(employeeId)
                .orElseThrow(() -> new BusinessRuleViolationException("Employee was not found."));
    }
}
