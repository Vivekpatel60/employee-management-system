package com.EMS.ems.payroll.repository;
import com.EMS.ems.payroll.entity.SalaryStructure; import com.EMS.ems.payroll.entity.SalaryStructureItem; import org.springframework.data.jpa.repository.*;
public interface SalaryStructureItemRepository extends JpaRepository<SalaryStructureItem,Long> { @Modifying @Query("delete from SalaryStructureItem i where i.salaryStructure = :structure") void deleteForStructure(SalaryStructure structure); }
