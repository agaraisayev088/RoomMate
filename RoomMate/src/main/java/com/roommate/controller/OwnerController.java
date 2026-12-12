package com.roommate.controller;

import com.roommate.entity.ApartmentListing;
import com.roommate.entity.User;
import com.roommate.service.ApartmentListingService;
import com.roommate.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/owner")
public class OwnerController {

    private final UserService userService;
    private final ApartmentListingService apartmentListingService;

    public OwnerController(UserService userService,
                           ApartmentListingService apartmentListingService) {
        this.userService = userService;
        this.apartmentListingService = apartmentListingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User owner = userService.findByEmail(authentication.getName());
        List<ApartmentListing> myListings = apartmentListingService.findByOwner(owner.getId());

        int totalSpots = myListings.stream()
                .mapToInt(a -> a.getAvailableSpots() == null ? 0 : a.getAvailableSpots())
                .sum();

        model.addAttribute("owner", owner);
        model.addAttribute("myListingsCount", myListings.size());
        model.addAttribute("totalAvailableSpots", totalSpots);
        return "owner/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        User owner = userService.findByEmail(authentication.getName());
        model.addAttribute("owner", owner);
        return "owner/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
                                @RequestParam String fullName,
                                @RequestParam String phone,
                                RedirectAttributes redirectAttributes) {
        if (fullName == null || fullName.trim().length() < 3) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ad və soyad ən azı 3 simvol olmalıdır.");
            return "redirect:/owner/profile";
        }
        if (phone == null || phone.trim().length() < 7) {
            redirectAttributes.addFlashAttribute("errorMessage", "Düzgün əlaqə nömrəsi daxil edin.");
            return "redirect:/owner/profile";
        }

        User owner = userService.findByEmail(authentication.getName());
        userService.updateBasicInfo(owner, fullName, phone);
        redirectAttributes.addFlashAttribute("successMessage", "Profil məlumatlarınız uğurla yeniləndi.");
        return "redirect:/owner/profile";
    }

    @GetMapping("/apartments")
    public String myApartments(Authentication authentication, Model model) {
        User owner = userService.findByEmail(authentication.getName());
        model.addAttribute("apartments", apartmentListingService.findByOwner(owner.getId()));
        return "owner/my-apartments";
    }

    @GetMapping("/apartments/new")
    public String newApartmentForm(Authentication authentication, Model model) {
        User owner = userService.findByEmail(authentication.getName());
        ApartmentListing listing = new ApartmentListing();
        listing.setContactPhone(owner.getPhone());

        model.addAttribute("apartment", listing);
        model.addAttribute("isEdit", false);
        return "owner/apartment-form";
    }

    @PostMapping("/apartments/new")
    public String createApartment(Authentication authentication,
                                  @ModelAttribute("apartment") ApartmentListing listing,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        String error = validateListing(listing);
        if (error != null) {
            model.addAttribute("errorMessage", error);
            model.addAttribute("isEdit", false);
            return "owner/apartment-form";
        }

        User owner = userService.findByEmail(authentication.getName());
        apartmentListingService.createListing(owner, listing);
        redirectAttributes.addFlashAttribute("successMessage", "Mənzil elanınız uğurla dərc edildi.");
        return "redirect:/owner/apartments";
    }

    @GetMapping("/apartments/{id}/edit")
    public String editApartmentForm(@PathVariable Long id,
                                    Authentication authentication,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        User owner = userService.findByEmail(authentication.getName());
        ApartmentListing listing = apartmentListingService.findById(id).orElse(null);

        if (listing == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mənzil elanı tapılmadı.");
            return "redirect:/owner/apartments";
        }
        if (!listing.getOwner().getId().equals(owner.getId())) {
            return "redirect:/access-denied";
        }

        model.addAttribute("apartment", listing);
        model.addAttribute("isEdit", true);
        return "owner/apartment-form";
    }

    @PostMapping("/apartments/{id}/edit")
    public String updateApartment(@PathVariable Long id,
                                  Authentication authentication,
                                  @ModelAttribute("apartment") ApartmentListing listing,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        String error = validateListing(listing);
        if (error != null) {
            listing.setId(id);
            model.addAttribute("errorMessage", error);
            model.addAttribute("isEdit", true);
            return "owner/apartment-form";
        }

        User owner = userService.findByEmail(authentication.getName());
        try {
            apartmentListingService.updateListing(id, owner, listing);
            redirectAttributes.addFlashAttribute("successMessage", "Mənzil elanı uğurla yeniləndi.");
            return "redirect:/owner/apartments";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/owner/apartments";
        }
    }

    @PostMapping("/apartments/{id}/delete")
    public String deleteApartment(@PathVariable Long id,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        User owner = userService.findByEmail(authentication.getName());
        try {
            apartmentListingService.deleteListing(id, owner);
            redirectAttributes.addFlashAttribute("successMessage", "Mənzil elanı uğurla silindi.");
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/apartments";
    }

    private String validateListing(ApartmentListing listing) {
        if (listing.getTitle() == null || listing.getTitle().trim().length() < 5) {
            return "Elanın başlığı ən azı 5 simvol olmalıdır.";
        }
        if (listing.getLocation() == null || listing.getLocation().trim().isEmpty()) {
            return "Yerləşmə (rayon və ya metro) mütləq daxil edilməlidir.";
        }
        if (listing.getAddress() == null || listing.getAddress().trim().length() < 5) {
            return "Ünvan ən azı 5 simvol olmalıdır.";
        }
        if (listing.getMonthlyRent() == null || listing.getMonthlyRent() <= 0) {
            return "Aylıq kirayə qiyməti müsbət rəqəm olmalıdır.";
        }
        if (listing.getRoomCount() == null || listing.getRoomCount() < 1) {
            return "Otaqların sayı ən azı 1 olmalıdır.";
        }
        if (listing.getAvailableSpots() == null || listing.getAvailableSpots() < 1) {
            return "Mövcud boş yerlərin sayı ən azı 1 olmalıdır.";
        }
        if (listing.getContactPhone() == null || listing.getContactPhone().trim().length() < 7) {
            return "Düzgün əlaqə nömrəsi daxil edin.";
        }
        if (listing.getDescription() == null || listing.getDescription().trim().length() < 10) {
            return "Mənzilin təsviri ən azı 10 simvol olmalıdır.";
        }
        return null;
    }
}
