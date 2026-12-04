package com.fittrack.service.recommendation;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Fallback recommendation strategy for active users maintaining high weekly volume.
 */
@Component
@Order(4)
public class HighPerformanceStrategy implements RecommendationStrategy {

    @Override
    public boolean supports(String topType, int totalMinutes) {
        return true;
    }

    @Override
    public Map<String, String> buildRecommendation(String topType, int totalMinutes) {
        return Map.of(
                "title", "High Performance Maintenance",
                "message", "Outstanding dedication! You've logged " + totalMinutes
                        + " minutes of activity. Maintain proper hydration and aim for 7-8 hours of quality sleep to optimize muscle recovery.",
                "category", "Performance & Wellness"
        );
    }
}
