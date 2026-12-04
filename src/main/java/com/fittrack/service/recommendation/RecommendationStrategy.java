package com.fittrack.service.recommendation;

import java.util.Map;

/**
 * Strategy interface for polymorphic fitness recommendation generation.
 * Implementations inspect user workout patterns and produce tailored guidance.
 */
public interface RecommendationStrategy {

    /**
     * Checks whether this strategy applies to the user's dominant workout type and volume.
     */
    boolean supports(String topType, int totalMinutes);

    /**
     * Builds the recommendation payload (title, message, category) for the dashboard.
     */
    Map<String, String> buildRecommendation(String topType, int totalMinutes);
}
