package com.fittrack.controller;

import com.fittrack.entity.ProgressEntry;
import com.fittrack.entity.User;
import com.fittrack.service.ProgressService;
import com.fittrack.service.UserService;
import com.fittrack.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller handling user progress tracking (metrics, workout summaries, and Chart.js graphs).
 */
@Controller
@RequestMapping("/user/progress")
public class ProgressController {

    private final ProgressService progressService;
    private final WorkoutService workoutService;
    private final UserService userService;

    public ProgressController(ProgressService progressService,
                              WorkoutService workoutService,
                              UserService userService) {
        this.progressService = progressService;
        this.workoutService = workoutService;
        this.userService = userService;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    /**
     * Shows progress tracking page with summary cards, Chart.js graphs, and history table.
     */
    @GetMapping
    public String showProgress(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);

        // Summary cards
        model.addAttribute("totalWorkouts", workoutService.countWorkoutsForUser(user));
        model.addAttribute("totalMinutes", workoutService.calculateTotalMinutes(user));
        model.addAttribute("currentStreak", workoutService.calculateStreak(user));

        // Metric progress chart (e.g. weight tracking)
        List<ProgressEntry> chartData = progressService.getProgressForChart(user);
        List<ProgressEntry> tableData = progressService.getProgressForTable(user);

        List<String> chartLabels = chartData.stream()
                .map(e -> e.getRecordedDate().toString())
                .collect(Collectors.toList());

        List<Double> chartValues = chartData.stream()
                .map(ProgressEntry::getValue)
                .collect(Collectors.toList());

        model.addAttribute("tableEntries", tableData);
        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("chartValues", chartValues);

        // Weekly activity minutes chart
        Map<String, Integer> weeklyMins = workoutService.getLast7DaysMinutes(user);
        model.addAttribute("weeklyLabels", new ArrayList<>(weeklyMins.keySet()));
        model.addAttribute("weeklyValues", new ArrayList<>(weeklyMins.values()));

        if (!model.containsAttribute("entry")) {
            ProgressEntry newEntry = new ProgressEntry();
            newEntry.setRecordedDate(LocalDate.now());
            model.addAttribute("entry", newEntry);
        }

        return "user/progress";
    }

    /**
     * Saves a new progress entry.
     */
    @PostMapping("/save")
    public String saveProgress(@Valid @ModelAttribute("entry") ProgressEntry entry,
                               BindingResult bindingResult,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Invalid progress data. Please provide a positive value and valid date.");
            return "redirect:/user/progress";
        }

        User user = getAuthenticatedUser(authentication);

        try {
            progressService.saveProgressEntry(entry, user);
            redirectAttributes.addFlashAttribute("successMessage", "Progress entry recorded successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving progress: " + ex.getMessage());
        }

        return "redirect:/user/progress";
    }

    /**
     * Deletes a progress entry.
     */
    @PostMapping("/delete/{id}")
    public String deleteProgress(@PathVariable("id") Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(authentication);

        try {
            progressService.deleteProgressEntry(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Progress entry deleted.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting entry: " + ex.getMessage());
        }

        return "redirect:/user/progress";
    }
}
