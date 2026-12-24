
package com.EMS.ems.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.Role;
import com.EMS.ems.entity.SystemConfiguration;

import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.SystemConfigurationRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetupService {

    private final EmployeeRepository employeeRepository;
    private final SystemConfigurationRepository configurationRepository;
    private final PasswordEncoder passwordEncoder;

    public SetupService(
            EmployeeRepository employeeRepository,
            SystemConfigurationRepository configurationRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeRepository = employeeRepository;
        this.configurationRepository = configurationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public boolean isSetupCompleted() {
        return configurationRepository.findById(1L)
                .map(SystemConfiguration::isSetupCompleted)
                .orElse(false);
    }

    @Transactional
    public void createSuperuser(String username, String password) {

        SystemConfiguration configuration =
                configurationRepository.findByIdForUpdate(1L)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "System configuration not initialized."
                                )
                        );

        if (configuration.isSetupCompleted()
                || employeeRepository.existsByRole(Role.SUPERUSER)) {

            throw new IllegalStateException(
                    "Superuser setup has already been completed."
            );
        }

        if (employeeRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken."
            );
        }

        Employee superuser = new Employee();

        superuser.setUsername(username.trim());
        superuser.setPasswordHash(
                passwordEncoder.encode(password)
        );
        superuser.setRole(Role.SUPERUSER);
        superuser.setEnabled(true);

        employeeRepository.save(superuser);

        configuration.setSetupCompleted(true);
        configurationRepository.save(configuration);
    }
}
