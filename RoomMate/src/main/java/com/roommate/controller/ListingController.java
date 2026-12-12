package com.roommate.controller;

import com.roommate.entity.ApartmentListing;
import com.roommate.entity.RoommatePost;
import com.roommate.entity.StudentProfile;
import com.roommate.service.ApartmentListingService;
import com.roommate.service.RoommatePostService;
import com.roommate.service.StudentProfileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ListingController {

    private final RoommatePostService roommatePostService;
    private final ApartmentListingService apartmentListingService;
    private final StudentProfileService studentProfileService;

    public ListingController(RoommatePostService roommatePostService,
                             ApartmentListingService apartmentListingService,
                             StudentProfileService studentProfileService) {
        this.roommatePostService = roommatePostService;
        this.apartmentListingService = apartmentListingService;
        this.studentProfileService = studentProfileService;
    }

    @GetMapping("/roommates")
    public String searchRoommates(@RequestParam(required = false) String location,
                                  @RequestParam(required = false) String university,
                                  @RequestParam(required = false) Integer maxBudget,
                                  Model model) {
        model.addAttribute("posts", roommatePostService.search(location, university, maxBudget));
        model.addAttribute("location", location);
        model.addAttribute("university", university);
        model.addAttribute("maxBudget", maxBudget);
        return "listings/roommates";
    }

    @GetMapping("/roommates/{id}")
    public String roommateDetail(@PathVariable Long id,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        RoommatePost post = roommatePostService.findById(id).orElse(null);
        if (post == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Otaq yoldaşı elanı tapılmadı.");
            return "redirect:/roommates";
        }

        StudentProfile profile = studentProfileService.findByUserId(post.getStudent().getId()).orElse(null);
        model.addAttribute("post", post);
        model.addAttribute("profile", profile);
        return "listings/roommate-detail";
    }

    @GetMapping("/apartments")
    public String searchApartments(@RequestParam(required = false) String location,
                                   @RequestParam(required = false) Integer maxRent,
                                   @RequestParam(required = false) Integer roomCount,
                                   Model model) {
        model.addAttribute("apartments", apartmentListingService.search(location, maxRent, roomCount));
        model.addAttribute("location", location);
        model.addAttribute("maxRent", maxRent);
        model.addAttribute("roomCount", roomCount);
        return "listings/apartments";
    }

    @GetMapping("/apartments/{id}")
    public String apartmentDetail(@PathVariable Long id,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        ApartmentListing apartment = apartmentListingService.findById(id).orElse(null);
        if (apartment == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mənzil elanı tapılmadı.");
            return "redirect:/apartments";
        }

        model.addAttribute("apartment", apartment);
        return "listings/apartment-detail";
    }
}
