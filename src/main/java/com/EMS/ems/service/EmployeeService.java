
package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeUpdateRequest;
import com.EMS.ems.dto.EmployeePatchRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeService {

    EmployeeResponse register(
            EmployeeRequest request,
            boolean superuser
    );

    Page<EmployeeResponse> getAllEmployees(Pageable pageable);

    Page<EmployeeResponse> searchEmployees(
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
            LocalDate dobTo,
            Pageable pageable
    );

    EmployeeResponse getEmployee(Long id);

    EmployeeResponse getByUsername(String username);

    EmployeeResponse update(
            Long id,
            EmployeeUpdateRequest request,
            boolean superuser
    );

    EmployeeResponse patch(
            Long id,
            EmployeePatchRequest request,
            boolean superuser
    );

    EmployeeResponse patchMyProfile(String username, EmployeePatchRequest request);

    void delete(Long id, boolean superuser);
}
