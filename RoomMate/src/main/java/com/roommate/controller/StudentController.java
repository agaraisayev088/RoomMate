package com.roommate.controller;

import com.roommate.entity.RoommatePost;
import com.roommate.entity.StudentProfile;
import com.roommate.entity.User;
import com.roommate.service.ApartmentListingService;
import com.roommate.service.RoommatePostService;
import com.roommate.service.StudentProfileService;
import com.roommate.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserService userService;
    private final StudentProfileService studentProfileService;
    private final RoommatePostService roommatePostService;
    private final ApartmentListingService apartmentListingService;

    public StudentController(UserService userService,
                             StudentProfileService studentProfileService,
                             RoommatePostService roommatePostService,
                             ApartmentListingService apartmentListingService) {
        this.userService = userService;
        this.studentProfileService = studentProfileService;
        this.roommatePostService = roommatePostService;
        this.apartmentListingService = apartmentListingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User student = userService.findByEmail(authentication.getName());
        StudentProfile profile = studentProfileService.getOrCreateProfile(student);
        List<RoommatePost> myPosts = roommatePostService.findByStudent(student.getId());

        model.addAttribute("student", student);
        model.addAttribute("profile", profile);
        model.addAttribute("myPostsCount", myPosts.size());
        model.addAttribute("totalRoommatePosts", roommatePostService.countAll());
        model.addAttribute("totalApartments", apartmentListingService.countAll());
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        User student = userService.findByEmail(authentication.getName());
        StudentProfile profile = studentProfileService.getOrCreateProfile(student);

        model.addAttribute("student", student);
        model.addAttribute("profile", profile);
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
                                @RequestParam String fullName,
                                @RequestParam String phone,
                                @RequestParam(required = false) String university,
                                @RequestParam(required = false) Integer age,
                                @RequestParam(required = false) String gender,
                                @RequestParam(required = false) Integer monthlyBudget,
                                @RequestParam(required = false) String preferredLocation,
                                @RequestParam(required = false) String bio,
                                RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(authentication.getName());

        if (fullName == null || fullName.trim().length() < 3) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ad və soyad ən azı 3 simvol olmalıdır.");
            return "redirect:/student/profile";
        }
        if (phone == null || phone.trim().length() < 7) {
            redirectAttributes.addFlashAttribute("errorMessage", "Düzgün əlaqə nömrəsi daxil edin.");
            return "redirect:/student/profile";
        }
        if (age != null && (age < 15 || age > 80)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Yaş 15 ilə 80 arasında olmalıdır.");
            return "redirect:/student/profile";
        }
        if (monthlyBudget != null && monthlyBudget <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Aylıq büdcə müsbət rəqəm olmalıdır.");
            return "redirect:/student/profile";
        }

        studentProfileService.updateProfile(
                student, fullName, phone, university, age, gender, monthlyBudget, preferredLocation, bio
        );
        redirectAttributes.addFlashAttribute("successMessage", "Profil məlumatlarınız uğurla yeniləndi.");
        return "redirect:/student/profile";
    }

    @GetMapping("/posts")
    public String myPosts(Authentication authentication, Model model) {
        User student = userService.findByEmail(authentication.getName());
        model.addAttribute("posts", roommatePostService.findByStudent(student.getId()));
        return "student/my-posts";
    }

    @GetMapping("/posts/new")
    public String newPostForm(Authentication authentication, Model model) {
        User student = userService.findByEmail(authentication.getName());
        StudentProfile profile = studentProfileService.getOrCreateProfile(student);

        RoommatePost post = new RoommatePost();
        post.setUniversity(profile.getUniversity());
        post.setLocation(profile.getPreferredLocation());
        post.setMonthlyBudget(profile.getMonthlyBudget());
        post.setPreferredGender("Fərqi yoxdur");

        model.addAttribute("post", post);
        model.addAttribute("isEdit", false);
        return "student/post-form";
    }

    @PostMapping("/posts/new")
    public String createPost(Authentication authentication,
                             @ModelAttribute("post") RoommatePost post,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        String error = validatePost(post);
        if (error != null) {
            model.addAttribute("errorMessage", error);
            model.addAttribute("isEdit", false);
            return "student/post-form";
        }

        User student = userService.findByEmail(authentication.getName());
        roommatePostService.createPost(student, post);
        redirectAttributes.addFlashAttribute("successMessage", "Otaq yoldaşı elanınız uğurla yerləşdirildi.");
        return "redirect:/student/posts";
    }

    @GetMapping("/posts/{id}/edit")
    public String editPostForm(@PathVariable Long id,
                               Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(authentication.getName());
        RoommatePost post = roommatePostService.findById(id).orElse(null);

        if (post == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Elan tapılmadı.");
            return "redirect:/student/posts";
        }
        if (!post.getStudent().getId().equals(student.getId())) {
            return "redirect:/access-denied";
        }

        model.addAttribute("post", post);
        model.addAttribute("isEdit", true);
        return "student/post-form";
    }

    @PostMapping("/posts/{id}/edit")
    public String updatePost(@PathVariable Long id,
                             Authentication authentication,
                             @ModelAttribute("post") RoommatePost post,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        String error = validatePost(post);
        if (error != null) {
            post.setId(id);
            model.addAttribute("errorMessage", error);
            model.addAttribute("isEdit", true);
            return "student/post-form";
        }

        User student = userService.findByEmail(authentication.getName());
        try {
            roommatePostService.updatePost(id, student, post);
            redirectAttributes.addFlashAttribute("successMessage", "Elan uğurla yeniləndi.");
            return "redirect:/student/posts";
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/posts";
        }
    }

    @PostMapping("/posts/{id}/delete")
    public String deletePost(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(authentication.getName());
        try {
            roommatePostService.deletePost(id, student);
            redirectAttributes.addFlashAttribute("successMessage", "Elan uğurla silindi.");
        } catch (SecurityException ex) {
            return "redirect:/access-denied";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/posts";
    }

    private String validatePost(RoommatePost post) {
        if (post.getTitle() == null || post.getTitle().trim().length() < 5) {
            return "Elanın başlığı ən azı 5 simvol olmalıdır.";
        }
        if (post.getUniversity() == null || post.getUniversity().trim().isEmpty()) {
            return "Universitet adı mütləq daxil edilməlidir.";
        }
        if (post.getLocation() == null || post.getLocation().trim().isEmpty()) {
            return "Üstünlük verilən ərazi mütləq daxil edilməlidir.";
        }
        if (post.getMonthlyBudget() == null || post.getMonthlyBudget() <= 0) {
            return "Aylıq büdcə müsbət rəqəm olmalıdır.";
        }
        if (post.getDescription() == null || post.getDescription().trim().length() < 10) {
            return "Elanın təsviri ən azı 10 simvol olmalıdır.";
        }
        return null;
    }
}
