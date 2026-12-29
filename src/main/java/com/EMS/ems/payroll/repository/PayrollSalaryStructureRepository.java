package com.EMS.ems.payroll.repository;
import com.EMS.ems.payroll.entity.SalaryStructure; import org.springframework.data.jpa.repository.JpaRepository;
public interface PayrollSalaryStructureRepository extends JpaRepository<SalaryStructure,Long> {}
