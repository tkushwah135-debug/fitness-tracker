package com.fittrack.service.recommendation;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Recommends strength/core cross-training for cardio-focused users.
 */
@Component
@Order(1)
public class CardioCrossTrainingStrategy implements RecommendationStrategy {

    @Override
    public boolean supports(String topType, int totalMinutes) {
        return topType.equalsIgnoreCase("Cardio")
                || topType.equalsIgnoreCase("Running")
                || topType.equalsIgnoreCase("Cycling");
    }

    @Override
    public Map<String, String> buildRecommendation(String topType, int totalMinutes) {
        return Map.of(
                "title", "Cross-Training Suggestion",
                "message", "Awesome job on endurance! You frequently log " + topType
                        + ". Consider adding 2 sessions of Strength Training or Core workouts this week to prevent injury and boost metabolism.",
                "category", "Strength & Core"
        );
    }
}
