package com.fittrack.controller;

import com.fittrack.entity.ProgressEntry;
import com.fittrack.entity.User;
import com.fittrack.service.ChallengeService;
import com.fittrack.service.ProgressService;
import com.fittrack.service.UserService;
import com.fittrack.service.WorkoutService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Controller handling standard User dashboard, statistics,
 * rule-based recommendations, and profile management (with BCrypt password change).
 */
@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final WorkoutService workoutService;
    private final ProgressService progressService;
    private final ChallengeService challengeService;

    public UserController(UserService userService,
                          WorkoutService workoutService,
                          ProgressService progressService,
                          ChallengeService challengeService) {
        this.userService = userService;
        this.workoutService = workoutService;
        this.progressService = progressService;
        this.challengeService = challengeService;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    /**
     * User Dashboard showing personalized fitness metrics, recommendations,
     * recent workouts, enrolled challenges, and progress snapshot.
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);

        model.addAttribute("currentUser", user);
        model.addAttribute("totalWorkouts", workoutService.countWorkoutsForUser(user));
        model.addAttribute("totalMinutes", workoutService.calculateTotalMinutes(user));
        model.addAttribute("currentStreak", workoutService.calculateStreak(user));
        model.addAttribute("recentWorkouts", workoutService.getWorkoutsForUser(user));
        model.addAttribute("myChallenges", challengeService.getUserParticipations(user));

        // Rule-based fitness recommendation
        Map<String, String> recommendation = workoutService.getRecommendation(user);
        model.addAttribute("recommendation", recommendation);

        // Progress chart preview
        List<ProgressEntry> chartData = progressService.getProgressForChart(user);
        model.addAttribute("hasProgress", !chartData.isEmpty());
        if (!chartData.isEmpty()) {
            model.addAttribute("latestProgress", chartData.get(chartData.size() - 1));
        }

        return "user/dashboard";
    }

    /**
     * Profile Edit Page.
     */
    @GetMapping("/profile")
    public String viewProfile(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);
        model.addAttribute("user", user);
        return "user/profile";
    }

    /**
     * Updates user profile info and optional new password.
     */
    @PostMapping("/profile")
    public String updateProfile(@RequestParam("name") String name,
                                @RequestParam("email") String email,
                                @RequestParam(value = "newPassword", required = false) String newPassword,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(authentication);

        try {
            userService.updateProfile(user.getId(), name, email, newPassword);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Profile updated successfully!" + (newPassword != null && !newPassword.isBlank() ? " Password changed." : ""));
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error updating profile: " + ex.getMessage());
        }

        return "redirect:/user/profile";
    }
}
