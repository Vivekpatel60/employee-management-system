package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeQueryService {
    Page<EmployeeResponse> getAllEmployees(Pageable pageable);
    Page<EmployeeResponse> searchEmployees(EmployeeSearchCriteria criteria, Pageable pageable);
    EmployeeResponse getEmployee(Long id);
    EmployeeResponse getByUsername(String username);
}
