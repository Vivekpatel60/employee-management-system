
package com.EMS.ems.repository;

import com.EMS.ems.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SalaryStructureRepository
        extends JpaRepository<SalaryStructure, Long> {

    Optional<SalaryStructure> findByEmployee_Id(Long employeeId);
}
