package com.fittrack.controller;

import com.fittrack.entity.FitnessContent;
import com.fittrack.entity.User;
import com.fittrack.service.FitnessContentService;
import com.fittrack.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller handling user submission of fitness tips/articles and viewing community content.
 */
@Controller
@RequestMapping("/user/content")
public class FitnessContentController {

    private final FitnessContentService fitnessContentService;
    private final UserService userService;

    public FitnessContentController(FitnessContentService fitnessContentService, UserService userService) {
        this.fitnessContentService = fitnessContentService;
        this.userService = userService;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    /**
     * View community articles and user's submitted articles.
     */
    @GetMapping
    public String viewContentPage(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);

        model.addAttribute("approvedContent", fitnessContentService.getApprovedContent());
        model.addAttribute("myContent", fitnessContentService.getContentByUser(user));

        if (!model.containsAttribute("content")) {
            model.addAttribute("content", new FitnessContent());
        }

        return "user/content";
    }

    /**
     * Submits new fitness tip/article for admin review.
     */
    @PostMapping("/new")
    public String submitContent(@Valid @ModelAttribute("content") FitnessContent content,
                                BindingResult bindingResult,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Please fill in all fields (Title must be between 3 and 200 characters).");
            return "redirect:/user/content";
        }

        User user = getAuthenticatedUser(authentication);

        try {
            fitnessContentService.submitContent(content, user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Fitness tip submitted successfully! It will appear publicly once approved by an Admin.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error submitting content: " + ex.getMessage());
        }

        return "redirect:/user/content";
    }
}
