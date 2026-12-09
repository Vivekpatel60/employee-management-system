
package com.EMS.ems.dto;

import com.EMS.ems.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Validated input fields accepted when creating or updating an employee. */
public record EmployeeRequest(

        @NotBlank
        @Size(min = 4, max = 50)
        String username,

        @NotBlank
        @Size(max = 100)
        String firstName,

        @NotBlank
        @Size(max = 100)
        String lastName,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Pattern(regexp = "[0-9]{10,15}")
        String phone,

        @NotBlank
        @Size(min = 10, max = 72)
        String password,

        /** Optional role; the service defaults new employees to EMPLOYEE. */
        Role role

) {}
