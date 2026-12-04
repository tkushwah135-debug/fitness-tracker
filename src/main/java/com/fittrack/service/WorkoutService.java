package com.fittrack.service;

import com.fittrack.entity.User;
import com.fittrack.entity.Workout;
import com.fittrack.repository.WorkoutRepository;
import com.fittrack.service.recommendation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class handling Workout logging, updates, deletions,
 * statistics (streak, total minutes), polymorphic recommendations,
 * and chart aggregations.
 */
@Service
@Transactional
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ActivityLogService activityLogService;
    private final List<RecommendationStrategy> recommendationStrategies;

    public WorkoutService(WorkoutRepository workoutRepository, ActivityLogService activityLogService) {
        this(workoutRepository, activityLogService, defaultStrategies());
    }

    @Autowired
    public WorkoutService(WorkoutRepository workoutRepository,
                          ActivityLogService activityLogService,
                          List<RecommendationStrategy> recommendationStrategies) {
        this.workoutRepository = workoutRepository;
        this.activityLogService = activityLogService;
        this.recommendationStrategies = (recommendationStrategies == null || recommendationStrategies.isEmpty())
                ? defaultStrategies()
                : recommendationStrategies;
    }

    private static List<RecommendationStrategy> defaultStrategies() {
        return List.of(
                new CardioCrossTrainingStrategy(),
                new StrengthRecoveryStrategy(),
                new WeeklyGoalStrategy(),
                new HighPerformanceStrategy()
        );
    }

    /**
     * Retrieves all workouts for a specific user ordered by date descending.
     */
    @Transactional(readOnly = true)
    public List<Workout> getWorkoutsForUser(User user) {
        return workoutRepository.findByUserOrderByDateDesc(user);
    }

    /**
     * Retrieves a workout by its ID.
     */
    @Transactional(readOnly = true)
    public Optional<Workout> getWorkoutById(Long id) {
        return workoutRepository.findById(id);
    }

    /**
     * Saves a new workout associated with the given user.
     */
    public Workout saveWorkout(Workout workout, User user) {
        workout.setUser(user);
        Workout saved = workoutRepository.save(workout);
        activityLogService.log("WORKOUT_LOGGED",
                "User " + user.getName() + " logged " + workout.getDuration() + " min " + workout.getType() + " (" + workout.getIntensity() + ")",
                user.getEmail());
        return saved;
    }

    /**
     * Updates an existing workout ensuring the requesting user owns it.
     */
    public Workout updateWorkout(Long id, Workout updatedData, User user) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout not found with id: " + id));

        workout.verifyOwnedBy(user, "edit");

        workout.setType(updatedData.getType());
        workout.setDuration(updatedData.getDuration());
        workout.setIntensity(updatedData.getIntensity());
        workout.setDate(updatedData.getDate());

        Workout saved = workoutRepository.save(workout);
        activityLogService.log("WORKOUT_UPDATED",
                "User " + user.getName() + " updated workout ID #" + id,
                user.getEmail());
        return saved;
    }

    /**
     * Deletes a workout after verifying user ownership.
     */
    public void deleteWorkout(Long id, User user) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout not found with id: " + id));

        workout.verifyOwnedBy(user, "delete");

        workoutRepository.delete(workout);
        activityLogService.log("WORKOUT_DELETED",
                "User " + user.getName() + " deleted workout ID #" + id,
                user.getEmail());
    }

    /**
     * Count of workouts logged by the user.
     */
    @Transactional(readOnly = true)
    public long countWorkoutsForUser(User user) {
        return workoutRepository.countByUser(user);
    }

    /**
     * Total workouts logged across all users (for Admin dashboard stats).
     */
    @Transactional(readOnly = true)
    public long countTotalWorkouts() {
        return workoutRepository.count();
    }

    /**
     * Total workout minutes logged by the user.
     */
    @Transactional(readOnly = true)
    public int calculateTotalMinutes(User user) {
        List<Workout> workouts = workoutRepository.findByUserOrderByDateDesc(user);
        return workouts.stream()
                .mapToInt(w -> w.getDuration() != null ? w.getDuration() : 0)
                .sum();
    }

    /**
     * Calculate current streak (consecutive days with at least one workout).
     */
    @Transactional(readOnly = true)
    public int calculateStreak(User user) {
        List<Workout> workouts = workoutRepository.findByUserOrderByDateDesc(user);
        if (workouts.isEmpty()) {
            return 0;
        }

        // Get unique dates sorted descending
        Set<LocalDate> dates = workouts.stream()
                .map(Workout::getDate)
                .collect(Collectors.toCollection(TreeSet::new));

        LocalDate today = LocalDate.now();
        LocalDate checkDate = today;

        // If today has no workout, check if yesterday had one
        if (!dates.contains(checkDate)) {
            checkDate = today.minusDays(1);
            if (!dates.contains(checkDate)) {
                return 0;
            }
        }

        int streak = 0;
        while (dates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }

        return streak;
    }

    /**
     * Polymorphic rule-based recommendations based on workout history.
     */
    @Transactional(readOnly = true)
    public Map<String, String> getRecommendation(User user) {
        List<Workout> workouts = workoutRepository.findByUserOrderByDateDesc(user);

        if (workouts.isEmpty()) {
            return Map.of(
                    "title", "Start Your Journey",
                    "message", "You haven't logged any workouts yet. Try a 20-minute brisk walk or light stretching today to build momentum!",
                    "category", "Beginner Friendly"
            );
        }

        // Find most frequent workout type
        Map<String, Long> typeCount = workouts.stream()
                .collect(Collectors.groupingBy(Workout::getType, Collectors.counting()));
        String topType = typeCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("General");

        int totalMins = workouts.stream().mapToInt(w -> w.getDuration() != null ? w.getDuration() : 0).sum();

        return recommendationStrategies.stream()
                .filter(strategy -> strategy.supports(topType, totalMins))
                .findFirst()
                .map(strategy -> strategy.buildRecommendation(topType, totalMins))
                .orElseGet(() -> new HighPerformanceStrategy().buildRecommendation(topType, totalMins));
    }

    /**
     * Breakdown of workouts by category/type across the entire system (for Admin Chart.js).
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getWorkoutsCountByType() {
        List<Workout> all = workoutRepository.findAll();
        return all.stream()
                .collect(Collectors.groupingBy(Workout::getType, Collectors.counting()));
    }

    /**
     * Daily minutes for the past 7 days for user progress chart.
     */
    @Transactional(readOnly = true)
    public Map<String, Integer> getLast7DaysMinutes(User user) {
        List<Workout> workouts = workoutRepository.findByUserOrderByDateDesc(user);
        Map<String, Integer> result = new LinkedHashMap<>();

        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            int mins = workouts.stream()
                    .filter(w -> d.equals(w.getDate()))
                    .mapToInt(w -> w.getDuration() != null ? w.getDuration() : 0)
                    .sum();
            result.put(d.getDayOfWeek().toString().substring(0, 3) + " (" + d.getMonthValue() + "/" + d.getDayOfMonth() + ")", mins);
        }
        return result;
    }
}
