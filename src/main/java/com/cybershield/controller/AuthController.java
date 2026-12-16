package com.cybershield.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cybershield.dto.RegisterRequestDto;
import com.cybershield.entity.User;
import com.cybershield.repository.UserRepository;
import com.cybershield.service.AuthService;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService,
                          UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/auth/login";
    }

    // Show Registration Page
    @GetMapping("/auth/register")
    public String showRegister(Model model) {

        model.addAttribute("registerDto",
                new RegisterRequestDto());

        return "auth/register";
    }

    // Register User Based on Selected Role
    @PostMapping("/auth/register")
    public String register(
            @Valid @ModelAttribute("registerDto")
            RegisterRequestDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {

            authService.register(dto);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Account created successfully! Please login."
            );

            return "redirect:/auth/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());

            return "auth/register";
        }
    }

    // Show Login Page
    @GetMapping("/auth/login")
    public String showLogin() {
        return "auth/login";
    }

    // Redirect According to Actual Database Role
    @GetMapping("/auth/dashboard")
    public String redirectByRole(
            org.springframework.security.core.Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return "redirect:/auth/login";
        }

        User user = userRepository.findByEmail(
                authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        switch (user.getRole()) {

            case CITIZEN:
                return "redirect:/citizen/dashboard";

            case ADMIN:
                return "redirect:/admin/dashboard";

            case OFFICER:
                return "redirect:/officer/dashboard";

            default:
                return "redirect:/auth/login";
        }
    }
}