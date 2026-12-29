package com.EMS.ems.payroll.repository;
import com.EMS.ems.entity.Employee; import com.EMS.ems.payroll.entity.PayrollEmployeeProfile; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface PayrollEmployeeProfileRepository extends JpaRepository<PayrollEmployeeProfile,Long> { Optional<PayrollEmployeeProfile> findByEmployee(Employee employee); }
