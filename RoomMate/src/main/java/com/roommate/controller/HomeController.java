package com.roommate.controller;

import com.roommate.entity.Role;
import com.roommate.entity.User;
import com.roommate.service.ApartmentListingService;
import com.roommate.service.RoommatePostService;
import com.roommate.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UserService userService;
    private final RoommatePostService roommatePostService;
    private final ApartmentListingService apartmentListingService;

    public HomeController(UserService userService,
                          RoommatePostService roommatePostService,
                          ApartmentListingService apartmentListingService) {
        this.userService = userService;
        this.roommatePostService = roommatePostService;
        this.apartmentListingService = apartmentListingService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("roommateCount", roommatePostService.countAll());
        model.addAttribute("apartmentCount", apartmentListingService.countAll());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboardRedirect(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        User user = userService.findByEmail(authentication.getName());
        if (user.getRole() == Role.STUDENT) {
            return "redirect:/student/dashboard";
        }
        return "redirect:/owner/dashboard";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
