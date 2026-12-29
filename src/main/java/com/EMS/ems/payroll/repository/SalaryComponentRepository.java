package com.EMS.ems.payroll.repository;
import com.EMS.ems.payroll.entity.SalaryComponent; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface SalaryComponentRepository extends JpaRepository<SalaryComponent,Long> { Optional<SalaryComponent> findByCodeIgnoreCase(String code); }
