package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeePatchRequest;
import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.EmployeeUpdateRequest;

public interface EmployeeCommandService {
    EmployeeResponse register(EmployeeRequest request, boolean superuser);
    EmployeeResponse update(Long id, EmployeeUpdateRequest request, boolean superuser);
    EmployeeResponse patch(Long id, EmployeePatchRequest request, boolean superuser);
    EmployeeResponse patchMyProfile(String username, EmployeePatchRequest request);
    void delete(Long id, boolean superuser);
}
