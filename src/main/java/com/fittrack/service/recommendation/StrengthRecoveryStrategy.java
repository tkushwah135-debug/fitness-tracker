package com.fittrack.service.recommendation;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Recommends mobility and active recovery for strength-focused users.
 */
@Component
@Order(2)
public class StrengthRecoveryStrategy implements RecommendationStrategy {

    @Override
    public boolean supports(String topType, int totalMinutes) {
        return topType.equalsIgnoreCase("Strength Training")
                || topType.equalsIgnoreCase("Weightlifting");
    }

    @Override
    public Map<String, String> buildRecommendation(String topType, int totalMinutes) {
        return Map.of(
                "title", "Active Recovery Suggestion",
                "message", "High power output! To maximize muscle hypertrophy and mobility, schedule a 20-minute Yoga or light cycling recovery session between heavy lifting days.",
                "category", "Recovery & Mobility"
        );
    }
}
