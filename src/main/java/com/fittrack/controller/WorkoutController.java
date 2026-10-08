package com.fittrack.controller;

import com.fittrack.entity.User;
import com.fittrack.entity.Workout;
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

/**
 * Controller handling workout logging, editing, and deletion for users.
 */
@Controller
@RequestMapping("/user/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final UserService userService;

    public WorkoutController(WorkoutService workoutService, UserService userService) {
        this.workoutService = workoutService;
        this.userService = userService;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    /**
     * Lists all logged workouts for the logged-in user.
     */
    @GetMapping
    public String listWorkouts(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);
        model.addAttribute("workouts", workoutService.getWorkoutsForUser(user));
        return "user/workouts";
    }

    /**
     * Shows form to create a new workout log.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("workout")) {
            Workout workout = new Workout();
            workout.setDate(LocalDate.now());
            model.addAttribute("workout", workout);
        }
        model.addAttribute("pageTitle", "Log New Workout");
        return "user/workout-form";
    }

    /**
     * Shows form to edit an existing workout log.
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id,
                               Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(authentication);
        var optionalWorkout = workoutService.getWorkoutById(id);

        if (optionalWorkout.isEmpty() || !optionalWorkout.get().getUser().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Workout not found or unauthorized.");
            return "redirect:/user/workouts";
        }

        model.addAttribute("workout", optionalWorkout.get());
        model.addAttribute("pageTitle", "Edit Workout");
        return "user/workout-form";
    }

    /**
     * Saves a new or updated workout.
     */
    @PostMapping("/save")
    public String saveWorkout(@Valid @ModelAttribute("workout") Workout workout,
                              BindingResult bindingResult,
                              Authentication authentication,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", workout.getId() == null ? "Log New Workout" : "Edit Workout");
            return "user/workout-form";
        }

        User user = getAuthenticatedUser(authentication);

        try {
            if (workout.getId() == null) {
                workoutService.saveWorkout(workout, user);
                redirectAttributes.addFlashAttribute("successMessage", "Workout logged successfully!");
            } else {
                workoutService.updateWorkout(workout.getId(), workout, user);
                redirectAttributes.addFlashAttribute("successMessage", "Workout updated successfully!");
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving workout: " + ex.getMessage());
        }

        return "redirect:/user/workouts";
    }

    /**
     * Deletes a workout log.
     */
    @PostMapping("/delete/{id}")
    public String deleteWorkout(@PathVariable("id") Long id,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(authentication);

        try {
            workoutService.deleteWorkout(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Workout deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting workout: " + ex.getMessage());
        }

        return "redirect:/user/workouts";
    }
}
