
package com.EMS.ems.dto;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import java.time.LocalDateTime;

/** Public employee fields returned by APIs; password hashes are deliberately excluded. */
public record EmployeeResponse(
        Long id,
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    /** Copies only approved public fields from the database entity. */
    public static EmployeeResponse from(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getUsername(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getRole(),
                employee.isEnabled(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }
}
