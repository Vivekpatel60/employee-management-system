
package com.EMS.ems.controller;

import com.EMS.ems.service.SetupService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SetupController {

    private final SetupService setupService;

    public SetupController(SetupService setupService) {
        this.setupService = setupService;
    }

    @GetMapping("/")
    public String home() {

        if (!setupService.isSetupCompleted()) {
            return "redirect:/setup";
        }

        return "redirect:/login";
    }

    @GetMapping("/setup")
    public String setupPage() {

        if (setupService.isSetupCompleted()) {
            return "redirect:/login";
        }

        return "setup";
    }
//registration mate
    @PostMapping("/setup")
    public String createSuperuser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {
//password and username check karva
        try {

            username = username.trim();

            if (!username.matches("[a-zA-Z0-9_]{4,30}")) {
                throw new IllegalArgumentException(
                        "Username must contain 4–30 letters, numbers or underscores."
                );
            }

            if (password.length() < 10) {
                throw new IllegalArgumentException(
                        "Password must contain at least 10 characters."
                );
            }

            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException(
                        "Passwords do not match."
                );
            }

            setupService.createSuperuser(username, password);

            return "redirect:/login?setup=success";

        } catch (IllegalArgumentException |
                 IllegalStateException ex) {

            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);

            return "setup";
        }
    }
}
