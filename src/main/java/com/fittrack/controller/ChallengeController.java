package com.fittrack.controller;

import com.fittrack.entity.Challenge;
import com.fittrack.entity.ChallengeParticipation;
import com.fittrack.entity.User;
import com.fittrack.service.ChallengeService;
import com.fittrack.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controller handling user interactions with fitness challenges.
 */
@Controller
@RequestMapping("/user/challenges")
public class ChallengeController {

    private final ChallengeService challengeService;
    private final UserService userService;

    public ChallengeController(ChallengeService challengeService, UserService userService) {
        this.challengeService = challengeService;
        this.userService = userService;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    /**
     * Shows all available challenges along with the user's participation history.
     */
    @GetMapping
    public String viewChallenges(Authentication authentication, Model model) {
        User user = getAuthenticatedUser(authentication);

        List<Challenge> allChallenges = challengeService.getAllChallenges();
        List<ChallengeParticipation> myParticipations = challengeService.getUserParticipations(user);

        // Set of challenge IDs user is already enrolled in
        Set<Long> joinedChallengeIds = myParticipations.stream()
                .map(p -> p.getChallenge().getId())
                .collect(Collectors.toSet());

        model.addAttribute("challenges", allChallenges);
        model.addAttribute("myParticipations", myParticipations);
        model.addAttribute("joinedChallengeIds", joinedChallengeIds);

        return "user/challenges";
    }

    /**
     * Joins a challenge.
     */
    @PostMapping("/join/{id}")
    public String joinChallenge(@PathVariable("id") Long id,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(authentication);

        try {
            challengeService.joinChallenge(id, user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Congratulations! You have joined this challenge. Keep pushing!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/user/challenges";
    }

    /**
     * Updates participation status (e.g., mark as 'COMPLETED').
     */
    @PostMapping("/status")
    public String updateParticipationStatus(@RequestParam("participationId") Long participationId,
                                           @RequestParam("status") String status,
                                           Authentication authentication,
                                           RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(authentication);

        try {
            challengeService.updateStatus(participationId, status, user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Challenge status marked as " + status + "!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating status: " + ex.getMessage());
        }

        return "redirect:/user/challenges";
    }
}
