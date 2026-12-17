
package com.helpdesk.controller;

import com.helpdesk.service.RegistrationService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    // Display registration page
    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    // Process registration form
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String department,
            @RequestParam String _csrf,
            RedirectAttributes redirectAttributes) {

        try {
            registrationService.registerUser(
                    name, email, password, department);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful! Please log in.");

            return "redirect:/login";

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());

            return "redirect:/register";
        }
    }
}
