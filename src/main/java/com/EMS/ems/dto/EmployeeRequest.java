
package com.EMS.ems.dto;

import com.EMS.ems.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmployeeRequest(

        @NotBlank(message = "Username is required")
        @Pattern(regexp = "[a-zA-Z0-9_]{4,50}", message = "Username must contain 4-50 letters, numbers or underscores")
        String username,

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must be at most 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must be at most 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "[0-9]{10,15}", message = "Phone number must contain 10-15 digits")
        String phone,

        @NotBlank(message = "Password is required")
        @Size(min = 10, max = 72, message = "Password must contain 10-72 characters")
        String password,

        Role role

) {}
