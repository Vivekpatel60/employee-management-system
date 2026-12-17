package com.EMS.ems.controller;

import com.EMS.ems.dto.SuperuserSetupForm;
import com.EMS.ems.service.SetupService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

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
    public String setupPage(Model model) {
        if (setupService.isSetupCompleted()) {
            return "redirect:/login";
        }
        if (!model.containsAttribute("setupForm")) {
            model.addAttribute("setupForm", new SuperuserSetupForm("", "", ""));
        }
        return "setup";
    }

    @PostMapping("/setup")
    public String createSuperuser(
            @Valid @ModelAttribute("setupForm") SuperuserSetupForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "setup";
        }

        try {
            setupService.createSuperuser(form.username().trim(), form.password());
            return "redirect:/login?setup=success";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            return "setup";
        }
    }
}
