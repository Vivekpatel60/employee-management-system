package com.EMS.ems.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Component;

/** Centralizes role assignment and employee-management rules. */
@Component
public class EmployeeRolePolicy {

    public Role roleForRegistration(Role requestedRole, boolean superuser) {
        Role role = requestedRole == null ? Role.EMPLOYEE : requestedRole;
        if (role == Role.SUPERUSER) {
            throw new BusinessRuleViolationException(
                    "Another superuser cannot be registered");
        }
        validateAssignableRole(role, superuser);
        return role;
    }

    public Role roleForUpdate(Employee employee, Role requestedRole, boolean superuser) {
        requireCanManage(employee, superuser, "update");
        Role role = requestedRole == null ? employee.getRole() : requestedRole;
        validateAssignableRole(role, superuser);
        return role;
    }

    public void requireCanManage(Employee employee, boolean superuser, String action) {
        if (!superuser && employee.getRole() != Role.EMPLOYEE) {
            throw new BusinessRuleViolationException(
                    "Only a superuser can " + action + " admin accounts.");
        }
    }

    public void validateAssignableRole(Role role, boolean superuser) {
        if (role == Role.SUPERUSER) {
            throw new BusinessRuleViolationException(
                    "Superuser role cannot be assigned here");
        }
        if (role == Role.ADMIN && !superuser) {
            throw new BusinessRuleViolationException(
                    "Only superuser can assign administrator role");
        }
    }
}
