
package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeUpdateRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Role;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeService {

    EmployeeResponse register(
            EmployeeRequest request,
            boolean superuser
    );

    List<EmployeeResponse> getAllEmployees();

    List<EmployeeResponse> searchEmployees(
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
    );

    EmployeeResponse getEmployee(Long id);

    EmployeeResponse getByUsername(String username);

    EmployeeResponse update(
            Long id,
            EmployeeUpdateRequest request,
            boolean superuser
    );

    void delete(Long id);
}
