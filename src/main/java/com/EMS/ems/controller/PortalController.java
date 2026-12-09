
package com.EMS.ems.controller;

import com.EMS.ems.service.SetupService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Selects the server-rendered pages used by browser-based users. */
@Controller
public class PortalController {

    private final SetupService setupService;

    public PortalController(SetupService setupService) {
        this.setupService = setupService;
    }

    /** Routes users through initial setup before displaying the login page. */
    @GetMapping("/login")
    public String login() {

        if (!setupService.isSetupCompleted()) {
            return "redirect:/setup";
        }

        return "login";
    }

    /** Opens the superuser dashboard template. */
    @GetMapping("/superuser/dashboard")
    public String superuserDashboard() {
        return "superuser-dashboard";
    }

    /** Opens the shared employee dashboard template. */
    @GetMapping("/employee/dashboard")
    public String employeeDashboard() {
        return "employee-dashboard";
    }
}
