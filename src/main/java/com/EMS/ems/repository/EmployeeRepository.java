
package com.EMS.ems.repository;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adds Criteria API specifications to the normal employee repository methods. */
@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    /** Finds an account without requiring the username's letter case to match. */
    Optional<Employee> findByUsernameIgnoreCase(String username);

    /** Checks username uniqueness without regard to letter case. */
    boolean existsByUsernameIgnoreCase(String username);

    /** Finds an account by email without regard to letter case. */
    Optional<Employee> findByEmailIgnoreCase(String email);

    /** Checks email uniqueness without regard to letter case. */
    boolean existsByEmailIgnoreCase(String email);

    /** Checks whether a phone number is already assigned to an account. */
    boolean existsByPhone(String phone);

    /** Returns all employees whose role exactly matches the requested role. */
    List<Employee> findAllByRole(Role role);

    /** Checks whether at least one account has the requested role. */
    boolean existsByRole(Role role);

    /** Counts accounts with the requested role for the dashboard summary. */
    long countByRole(Role role);
}
