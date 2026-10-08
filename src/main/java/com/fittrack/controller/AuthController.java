package com.fittrack.controller;

import com.fittrack.entity.User;
import com.fittrack.service.FitnessContentService;
import com.fittrack.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller handling public landing page, authentication views (login/register),
 * and access denied handler.
 */
@Controller
public class AuthController {

    private final UserService userService;
    private final FitnessContentService fitnessContentService;

    public AuthController(UserService userService, FitnessContentService fitnessContentService) {
        this.userService = userService;
        this.fitnessContentService = fitnessContentService;
    }

    /**
     * Public landing page.
     */
    @GetMapping("/")
    public String index(Model model, Authentication authentication) {
        model.addAttribute("articles", fitnessContentService.getApprovedContent());
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("dashboardUrl", isAdmin ? "/admin/dashboard" : "/user/dashboard");
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "index";
    }

    /**
     * Login view with error/logout alert handling.
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "registered", required = false) String registered,
                            Model model,
                            Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            return "redirect:" + (isAdmin ? "/admin/dashboard" : "/user/dashboard");
        }

        if (error != null) {
            model.addAttribute("errorMessage", "Invalid email or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("infoMessage", "You have been logged out successfully.");
        }
        if (registered != null) {
            model.addAttribute("successMessage", "Account created successfully! Please sign in with your credentials.");
        }

        return "login";
    }

    /**
     * Registration form view.
     */
    @GetMapping("/register")
    public String registerPage(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/user/dashboard";
        }

        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new User());
        }
        return "register";
    }

    /**
     * Process user registration form.
     */
    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("user") User user,
                                      BindingResult bindingResult,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! You can now log in with your credentials.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "An unexpected error occurred during registration. Please try again.");
            return "register";
        }
    }

    /**
     * Access denied 403 error page.
     */
    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("errorTitle", "403 - Access Denied");
        model.addAttribute("errorMessage", "You do not have administrative permissions to view this resource.");
        return "error";
    }
}
