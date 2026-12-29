package com.EMS.ems.payroll.service;
import com.EMS.ems.entity.SystemConfiguration;
import com.EMS.ems.repository.SystemConfigurationRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
class PayrollReadAuthorizationService {
 private final SystemConfigurationRepository systemConfiguration;
 PayrollReadAuthorizationService(SystemConfigurationRepository systemConfiguration){this.systemConfiguration=systemConfiguration; }

    @Transactional(readOnly = true)
    public void requireReadPermission(Authentication authentication) {
        boolean superuser = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPERUSER"));
        if (superuser && !systemConfiguration.findById(1L)
                .map(SystemConfiguration::isPayrollReadEnabled).orElse(false)) {
            throw new AccessDeniedException("Payroll read permission is disabled for SUPERUSER.");
        }
    }
}
