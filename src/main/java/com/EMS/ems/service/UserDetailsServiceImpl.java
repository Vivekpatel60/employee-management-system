
package com.EMS.ems.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.repository.EmployeeRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
/** Adapts employee records to the Spring Security user model. */
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    public UserDetailsServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /** Loads the stored hash, roles, and enabled state for authentication checks. */
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + username
                        )
                );

        return User.builder()
                .username(employee.getUsername())
                .password(employee.getPasswordHash())
                .roles(employee.getRole().name())
                .disabled(!employee.isEnabled())
                .build();
    }
}
