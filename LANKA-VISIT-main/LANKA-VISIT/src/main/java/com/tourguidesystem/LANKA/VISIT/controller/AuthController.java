package com.tourguidesystem.LANKA.VISIT.controller;

import com.tourguidesystem.LANKA.VISIT.service.UserAccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserAccountService userAccountService;

    public AuthController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping({"/login", "/login.html"})
    public String login() {
        return "auth/login";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model) {
        System.out.println("Registration attempt - FullName: " + fullName + ", Email: " + email);
        try {
            // Basic validation
            if (fullName == null || fullName.trim().isEmpty()) {
                System.out.println("Validation failed: Full name is empty");
                model.addAttribute("registerError", "Full name is required");
                return "auth/login";
            }
            if (email == null || email.trim().isEmpty()) {
                System.out.println("Validation failed: Email is empty");
                model.addAttribute("registerError", "Email is required");
                return "auth/login";
            }
            if (password == null || password.length() < 8) {
                System.out.println("Validation failed: Password too short");
                model.addAttribute("registerError", "Password must be at least 8 characters long");
                return "auth/login";
            }
            
            System.out.println("Attempting to register user...");
            userAccountService.registerUser(fullName.trim(), email.trim(), password);
            System.out.println("User registered successfully!");
        } catch (IllegalArgumentException ex) {
            System.out.println("Registration failed: " + ex.getMessage());
            model.addAttribute("registerError", ex.getMessage());
            return "auth/login";
        } catch (Exception ex) {
            System.out.println("Registration failed with exception: " + ex.getMessage());
            ex.printStackTrace();
            model.addAttribute("registerError", "Registration failed. Please try again.");
            return "auth/login";
        }
        return "redirect:/login?registered";
    }
}


