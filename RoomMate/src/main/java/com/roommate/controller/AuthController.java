package com.roommate.controller;

import com.roommate.entity.Role;
import com.roommate.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/dashboard";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/dashboard";
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam(required = false) String fullName,
                               @RequestParam(required = false) String email,
                               @RequestParam(required = false) String password,
                               @RequestParam(required = false) String phone,
                               @RequestParam(required = false) String role,
                               Model model) {
        model.addAttribute("fullName", fullName);
        model.addAttribute("email", email);
        model.addAttribute("phone", phone);
        model.addAttribute("selectedRole", role);

        if (fullName == null || fullName.trim().length() < 3) {
            model.addAttribute("errorMessage", "Ad və soyad ən azı 3 simvoldan ibarət olmalıdır.");
            return "auth/register";
        }

        if (email == null || !email.trim().contains("@") || !email.trim().contains(".")) {
            model.addAttribute("errorMessage", "Düzgün e-poçt ünvanı daxil edin.");
            return "auth/register";
        }

        if (password == null || password.length() < 6) {
            model.addAttribute("errorMessage", "Şifrə ən azı 6 simvoldan ibarət olmalıdır.");
            return "auth/register";
        }

        if (phone == null || phone.trim().length() < 7) {
            model.addAttribute("errorMessage", "Düzgün əlaqə nömrəsi daxil edin.");
            return "auth/register";
        }

        Role parsedRole;
        try {
            parsedRole = Role.valueOf(role);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Zəhmət olmasa hesab növünü seçin (Tələbə və ya Ev sahibi).");
            return "auth/register";
        }

        try {
            userService.registerUser(fullName, email, password, phone, parsedRole);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
