package com.EMS.ems.service;

import com.EMS.ems.entity.Role;

import java.time.LocalDate;

/** Search filters accepted by the employee directory. */
public record EmployeeSearchCriteria(
        Long id,
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        Boolean enabled,
        String keyword,
        LocalDate dateOfBirth,
        Integer birthYear,
        LocalDate dobFrom,
        LocalDate dobTo
) {}
