package com.fittrack.service;

import com.fittrack.entity.User;
import com.fittrack.entity.Workout;
import com.fittrack.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class handling Workout logging, updates, deletions,
 * statistics (streak, total minutes), rule-based recommendations,
 * and chart aggregations.
 */
@Service
@Transactional
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ActivityLogService activityLogService;

    public WorkoutService(WorkoutRepository workoutRepository, ActivityLogService activityLogService) {
        this.workoutRepository = workoutRepository;
        this.activityLogService = activityLogService;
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

        if (!workout.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized: You do not have permission to edit this workout.");
        }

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

        if (!workout.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Unauthorized: You do not have permission to delete this workout.");
        }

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
     * Rule-based recommendations based on workout history.
     */
    @Transactional(readOnly = true)
    public Map<String, String> getRecommendation(User user) {
        List<Workout> workouts = workoutRepository.findByUserOrderByDateDesc(user);
        Map<String, String> rec = new HashMap<>();

        if (workouts.isEmpty()) {
            rec.put("title", "Start Your Journey");
            rec.put("message", "You haven't logged any workouts yet. Try a 20-minute brisk walk or light stretching today to build momentum!");
            rec.put("category", "Beginner Friendly");
            return rec;
        }

        // Find most frequent workout type
        Map<String, Long> typeCount = workouts.stream()
                .collect(Collectors.groupingBy(Workout::getType, Collectors.counting()));
        String topType = typeCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("General");

        int totalMins = workouts.stream().mapToInt(w -> w.getDuration() != null ? w.getDuration() : 0).sum();

        if (topType.equalsIgnoreCase("Cardio") || topType.equalsIgnoreCase("Running") || topType.equalsIgnoreCase("Cycling")) {
            rec.put("title", "Cross-Training Suggestion");
            rec.put("message", "Awesome job on endurance! You frequently log " + topType + ". Consider adding 2 sessions of Strength Training or Core workouts this week to prevent injury and boost metabolism.");
            rec.put("category", "Strength & Core");
        } else if (topType.equalsIgnoreCase("Strength Training") || topType.equalsIgnoreCase("Weightlifting")) {
            rec.put("title", "Active Recovery Suggestion");
            rec.put("message", "High power output! To maximize muscle hypertrophy and mobility, schedule a 20-minute Yoga or light cycling recovery session between heavy lifting days.");
            rec.put("category", "Recovery & Mobility");
        } else {
            if (totalMins < 120) {
                rec.put("title", "Target: 150 Active Minutes");
                rec.put("message", "The World Health Organization recommends at least 150 minutes of moderate exercise weekly. You've logged " + totalMins + " minutes. Push for one more 30-min session this week!");
                rec.put("category", "Weekly Goal");
            } else {
                rec.put("title", "High Performance Maintenance");
                rec.put("message", "Outstanding dedication! You've logged " + totalMins + " minutes of activity. Maintain proper hydration and aim for 7-8 hours of quality sleep to optimize muscle recovery.");
                rec.put("category", "Performance & Wellness");
            }
        }

        return rec;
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
