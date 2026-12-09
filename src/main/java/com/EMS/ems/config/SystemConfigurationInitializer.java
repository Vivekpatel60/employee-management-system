
package com.EMS.ems.config;

import com.EMS.ems.entity.SystemConfiguration;
import com.EMS.ems.repository.SystemConfigurationRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates the one-time setup row when the application starts for the first time. */
@Component
public class SystemConfigurationInitializer
        implements CommandLineRunner {

    private final SystemConfigurationRepository repository;

    public SystemConfigurationInitializer(
            SystemConfigurationRepository repository) {
        this.repository = repository;
    }

    /** Ensures the setup status exists before controllers read it. */
    @Override
    public void run(String... args) {

        if (!repository.existsById(1L)) {

            SystemConfiguration configuration =
                    new SystemConfiguration(1L, false);

            repository.save(configuration);

            System.out.println(
                    "EMS initial setup is required."
            );

        } else {

            System.out.println(
                    "EMS setup status loaded."
            );
        }
    }
}
