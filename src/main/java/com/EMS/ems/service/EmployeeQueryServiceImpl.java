package com.EMS.ems.service;

import com.EMS.ems.dto.EmployeeResponse;
import com.EMS.ems.entity.Employee;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.exception.EmployeeNotFoundException;
import com.EMS.ems.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Transactional;

@Service
@Primary
public class EmployeeQueryServiceImpl implements EmployeeQueryService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeSpecificationFactory specificationFactory;

    public EmployeeQueryServiceImpl(EmployeeRepository employeeRepository, EmployeeSpecificationFactory specificationFactory) {
        this.employeeRepository = employeeRepository;
        this.specificationFactory = specificationFactory;
    }    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {

        return employeeRepository.findAll(pageable).map(EmployeeResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(
            EmployeeSearchCriteria criteria,
            Pageable pageable
    ) {

        if (criteria.dobFrom() != null && criteria.dobTo() != null
                && criteria.dobFrom().isAfter(criteria.dobTo())) {
            throw new BusinessRuleViolationException(
                    "DOB start date cannot be after DOB end date");
        }

        return employeeRepository.findAll(specificationFactory.create(criteria), pageable)
                .map(EmployeeResponse::from);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getByUsername(String username) {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found"));

        return EmployeeResponse.from(employee);
    }
}
