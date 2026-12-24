package com.EMS.ems.dto;

import com.EMS.ems.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Optional employee fields; null or omitted fields are left unchanged. */
public record EmployeePatchRequest(
        @Size(min = 4, max = 50) String username,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Email String email,
        @Pattern(regexp = "[0-9]{10,15}") String phone,
        @Size(min = 10, max = 72) String password,
        Role role,
        Boolean enabled,
        @PastOrPresent(message = "Date of birth cannot be in the future")
        LocalDate dateOfBirth
) {}
