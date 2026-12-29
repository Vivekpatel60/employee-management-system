package com.EMS.ems.payroll.service;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.*;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.Locale;
@Service
class SalaryStructureService {
 private final SalaryComponentRepository components; private final PayrollSalaryStructureRepository structures; private final SalaryStructureItemRepository structureItems;
 SalaryStructureService(SalaryComponentRepository components, PayrollSalaryStructureRepository structures, SalaryStructureItemRepository structureItems) { this.components=components; this.structures=structures; this.structureItems=structureItems; }

    @Transactional
    public SalaryStructure createStructure(StructureInput input) {
        SalaryStructure structure = new SalaryStructure();
        structure.setName(input.name().trim());
        structure.setAnnualCtc(input.annualCtc());
        structure.setMonthlyCtc(input.monthlyCtc());
        addItems(structure, input.components());
        return structures.save(structure); }

    @Transactional
    public SalaryStructure updateStructure(long id, StructureInput input) {
        SalaryStructure structure = structures.findById(id)
                .orElseThrow(() -> new BusinessRuleViolationException("Salary structure was not found."));
        structure.setName(input.name().trim());
        structure.setAnnualCtc(input.annualCtc());
        structure.setMonthlyCtc(input.monthlyCtc());
        structureItems.deleteForStructure(structure);
        structure.getItems().clear();
        addItems(structure, input.components());
        return structures.save(structure); }

    @Transactional(readOnly = true)
    public List<SalaryStructure> structures() {
        return structures.findAll();
    }

    private void addItems(SalaryStructure structure, List<ComponentInput> inputs) {
        Set<String> seen = new HashSet<>();
        for (ComponentInput input : inputs) {
            String code = input.code().trim().toUpperCase(Locale.ROOT);
            if (!seen.add(code))
                throw new BusinessRuleViolationException("Salary component codes must be unique in a structure.");
            SalaryComponent.Category category;
            try {
                category = SalaryComponent.Category.valueOf(input.category().toUpperCase(Locale.ROOT));
            } catch (Exception e) {
                throw new BusinessRuleViolationException("Unsupported salary component category.");
            }
            SalaryComponent component = components.findByCodeIgnoreCase(code).orElseGet(() -> {
                SalaryComponent created = new SalaryComponent();
                created.setCode(code);
                created.setName(input.name().trim());
                created.setCategory(category);
                return components.save(created);
            });
            if (component.getCategory() != category)
                throw new BusinessRuleViolationException("A component code cannot change its category.");
            SalaryStructureItem item = new SalaryStructureItem();
            item.setSalaryStructure(structure);
            item.setComponent(component);
            item.setMonthlyAmount(input.amount());
            item.setPercentage(input.percentage());
            structure.getItems().add(item);
        }
    }
}
