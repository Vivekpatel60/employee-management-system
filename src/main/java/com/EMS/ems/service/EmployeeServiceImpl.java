package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeePatchRequest;
import com.EMS.ems.dto.EmployeeRequest;
import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.dto.EmployeeUpdateRequest;
import org.springframework.stereotype.Service;

/** Compatibility facade for callers that need both employee query and command operations. */
@Service
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeQueryService queries;
    private final EmployeeCommandService commands;

    public EmployeeServiceImpl(EmployeeQueryService queries, EmployeeCommandService commands) {
        this.queries = queries;
        this.commands = commands;
    }

    @Override
    public EmployeeResponse register(EmployeeRequest request, boolean superuser) {
        return commands.register(request, superuser);
    }

    @Override
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request, boolean superuser) {
        return commands.update(id, request, superuser);
    }

    @Override
    public EmployeeResponse patch(Long id, EmployeePatchRequest request, boolean superuser) {
        return commands.patch(id, request, superuser);
    }

    @Override
    public EmployeeResponse patchMyProfile(String username, EmployeePatchRequest request) {
        return commands.patchMyProfile(username, request);
    }

    @Override
    public void delete(Long id, boolean superuser) {
        commands.delete(id, superuser);
    }

    @Override
    public org.springframework.data.domain.Page<EmployeeResponse> getAllEmployees(
            org.springframework.data.domain.Pageable pageable) {
        return queries.getAllEmployees(pageable);
    }

    @Override
    public org.springframework.data.domain.Page<EmployeeResponse> searchEmployees(
            EmployeeSearchCriteria criteria,
            org.springframework.data.domain.Pageable pageable) {
        return queries.searchEmployees(criteria, pageable);
    }

    @Override
    public EmployeeResponse getEmployee(Long id) {
        return queries.getEmployee(id);
    }

    @Override
    public EmployeeResponse getByUsername(String username) {
        return queries.getByUsername(username);
    }
}
