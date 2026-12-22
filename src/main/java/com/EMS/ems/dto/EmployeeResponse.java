
package com.EMS.ems.dto;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;

import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Role role,
        boolean enabled
) {
    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getUsername(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDateOfBirth(),
                employee.getRole(),
                employee.isEnabled()
        );
    }
}
