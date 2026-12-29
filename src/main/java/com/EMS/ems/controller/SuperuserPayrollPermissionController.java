package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.entity.SystemConfiguration;
import com.EMS.ems.payroll.dto.PayrollReadPermissionInput;
import com.EMS.ems.repository.SystemConfigurationRepository;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/superuser/payroll-read-permission")
public class SuperuserPayrollPermissionController {
    private final SystemConfigurationRepository configurations;
    public SuperuserPayrollPermissionController(SystemConfigurationRepository configurations){this.configurations=configurations;}

    @GetMapping
    @Transactional(readOnly=true)
    public ApiResponse<Map<String,Boolean>> get(){
        boolean enabled=configurations.findById(1L).map(SystemConfiguration::isPayrollReadEnabled).orElse(false);
        return ApiResponse.success(200,"Payroll read permission",Map.of("enabled",enabled));
    }

    @PutMapping
    @Transactional
    public ApiResponse<Map<String,Boolean>> update(@Valid @RequestBody PayrollReadPermissionInput input,Authentication authentication){
        SystemConfiguration config=configurations.findByIdForUpdate(1L).orElseGet(()->new SystemConfiguration(1L,false));
        config.recordPayrollReadPermission(input.enabled(),authentication.getName());
        configurations.save(config);
        return ApiResponse.success(200,"SUPERUSER payroll read permission updated",Map.of("enabled",config.isPayrollReadEnabled()));
    }
}
