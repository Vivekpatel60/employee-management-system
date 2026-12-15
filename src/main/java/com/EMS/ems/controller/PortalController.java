
package com.EMS.ems.controller;

import com.EMS.ems.service.SetupService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortalController {

    private final SetupService setupService;

    public PortalController(SetupService setupService) {
        this.setupService = setupService;
    }
//LOGIN Karvanu, and superuser ke employee na acc redirect karse
    @GetMapping("/login")
    public String login() {

        if (!setupService.isSetupCompleted()) {
            return "redirect:/setup";
        }

        return "login";
    }

    @GetMapping("/superuser/dashboard")
    public String superuserDashboard() {
        return "superuser-dashboard";
    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard() {
        return "employee-dashboard";
    }
}
