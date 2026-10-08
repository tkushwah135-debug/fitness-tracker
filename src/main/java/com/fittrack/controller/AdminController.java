package com.fittrack.controller;

import com.fittrack.entity.ActivityLog;
import com.fittrack.entity.User;
import com.fittrack.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controller managing Admin features:
 * - Admin Dashboard (metrics, Chart.js statistics, auto-polling activity monitoring)
 * - User Management (view users, add user, edit user details & roles, delete users)
 * - Fitness Content Moderation (approve / reject)
 * - System Settings (key-value configuration)
 * - REST API for activity log auto-refresh polling
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final WorkoutService workoutService;
    private final ChallengeService challengeService;
    private final FitnessContentService fitnessContentService;
    private final SystemSettingService systemSettingService;
    private final ActivityLogService activityLogService;

    public AdminController(UserService userService,
                           WorkoutService workoutService,
                           ChallengeService challengeService,
                           FitnessContentService fitnessContentService,
                           SystemSettingService systemSettingService,
                           ActivityLogService activityLogService) {
        this.userService = userService;
        this.workoutService = workoutService;
        this.challengeService = challengeService;
        this.fitnessContentService = fitnessContentService;
        this.systemSettingService = systemSettingService;
        this.activityLogService = activityLogService;
    }

    /**
     * Admin Dashboard with overview cards, Chart.js statistics, and activity log.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("totalWorkouts", workoutService.countTotalWorkouts());
        model.addAttribute("activeChallenges", challengeService.countActiveChallenges());
        model.addAttribute("totalParticipations", challengeService.countTotalParticipations());
        model.addAttribute("pendingContentCount", fitnessContentService.countPendingContent());

        // Prepare Chart.js data: Workouts distribution by type across system
        Map<String, Long> workoutsByType = workoutService.getWorkoutsCountByType();
        List<String> chartLabels = new ArrayList<>(workoutsByType.keySet());
        List<Long> chartValues = new ArrayList<>(workoutsByType.values());
        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("chartValues", chartValues);

        // System Activity Logs for initial render
        model.addAttribute("recentActivities", activityLogService.getRecentActivities());

        // Recent users for preview table
        model.addAttribute("recentUsers", userService.getAllUsers());
        return "admin/dashboard";
    }

    /**
     * REST endpoint polled every 10-15 seconds via JavaScript for real-time monitoring.
     */
    @GetMapping("/api/activities")
    @ResponseBody
    public ResponseEntity<List<ActivityLog>> getRecentActivitiesJson() {
        return ResponseEntity.ok(activityLogService.getRecentActivities());
    }

    /**
     * User Management: View all users.
     */
    @GetMapping("/users")
    public String viewUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        if (!model.containsAttribute("newUser")) {
            model.addAttribute("newUser", new User());
        }
        return "admin/users";
    }

    /**
     * User Management: Add a new user directly by Admin.
     */
    @PostMapping("/users/add")
    public String addUser(@Valid @ModelAttribute("newUser") User user,
                          BindingResult bindingResult,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Validation error: Please ensure all fields are filled and password has at least 6 characters.");
            return "redirect:/admin/users";
        }

        try {
            userService.createUserByAdmin(user, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "New user '" + user.getName() + "' created successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding user: " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * User Management: Edit user name, email, and role.
     */
    @PostMapping("/users/edit")
    public String editUser(@RequestParam("id") Long id,
                           @RequestParam("name") String name,
                           @RequestParam("email") String email,
                           @RequestParam("role") String role,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            userService.updateUserByAdmin(id, name, email, role, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "User #" + id + " (" + name + ") details updated successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating user: " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * User Management: Update role.
     */
    @PostMapping("/users/role")
    public String updateUserRole(@RequestParam("userId") Long userId,
                                 @RequestParam("role") String role,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.updateRole(userId, role);
            redirectAttributes.addFlashAttribute("successMessage", "User role updated successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating role: " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * User Management: Delete user.
     */
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * Fitness Content Management: View submissions.
     */
    @GetMapping("/content")
    public String viewContent(Model model) {
        model.addAttribute("contents", fitnessContentService.getAllContent());
        return "admin/content";
    }

    /**
     * Fitness Content Management: Approve or Reject content.
     */
    @PostMapping("/content/status")
    public String updateContentStatus(@RequestParam("contentId") Long contentId,
                                      @RequestParam("status") String status,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        try {
            fitnessContentService.updateStatus(contentId, status, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Content status updated to " + status + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating status: " + ex.getMessage());
        }
        return "redirect:/admin/content";
    }

    /**
     * System Settings: View and manage settings.
     */
    @GetMapping("/settings")
    public String viewSettings(Model model) {
        model.addAttribute("settings", systemSettingService.getAllSettings());
        return "admin/settings";
    }

    /**
     * System Settings: Update setting key-value pair.
     */
    @PostMapping("/settings/update")
    public String updateSetting(@RequestParam("settingKey") String settingKey,
                                @RequestParam("settingValue") String settingValue,
                                RedirectAttributes redirectAttributes) {
        try {
            systemSettingService.updateSetting(settingKey, settingValue);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Setting '" + settingKey + "' updated successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating setting: " + ex.getMessage());
        }
        return "redirect:/admin/settings";
    }
}
