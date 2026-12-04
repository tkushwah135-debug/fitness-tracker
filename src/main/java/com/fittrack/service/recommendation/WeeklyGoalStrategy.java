package com.fittrack.service.recommendation;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Encourages users under 120 active minutes to reach the WHO 150-minute weekly benchmark.
 */
@Component
@Order(3)
public class WeeklyGoalStrategy implements RecommendationStrategy {

    @Override
    public boolean supports(String topType, int totalMinutes) {
        return totalMinutes < 120;
    }

    @Override
    public Map<String, String> buildRecommendation(String topType, int totalMinutes) {
        return Map.of(
                "title", "Target: 150 Active Minutes",
                "message", "The World Health Organization recommends at least 150 minutes of moderate exercise weekly. You've logged "
                        + totalMinutes + " minutes. Push for one more 30-min session this week!",
                "category", "Weekly Goal"
        );
    }
}
