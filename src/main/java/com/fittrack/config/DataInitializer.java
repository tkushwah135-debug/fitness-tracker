package com.fittrack.config;

import com.fittrack.entity.*;
import com.fittrack.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seeds the database with default sample data on first launch:
 * - 1 Administrator (admin@fittrack.com / Admin@123)
 * - 3 Standard Users (john@fittrack.com, priya@fittrack.com, rahul@fittrack.com / User@123)
 * - 12+ Sample Workouts spread across the last 4 weeks
 * - 3 Challenges (Upcoming, Active, Completed) with participations
 * - Fitness Content (Pending, Approved, Rejected)
 * - Default System Settings & Initial Activity Logs
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final ProgressEntryRepository progressEntryRepository;
    private final ChallengeRepository challengeRepository;
    private final ChallengeParticipationRepository participationRepository;
    private final FitnessContentRepository fitnessContentRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final ActivityLogRepository activityLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           WorkoutRepository workoutRepository,
                           ProgressEntryRepository progressEntryRepository,
                           ChallengeRepository challengeRepository,
                           ChallengeParticipationRepository participationRepository,
                           FitnessContentRepository fitnessContentRepository,
                           SystemSettingRepository systemSettingRepository,
                           ActivityLogRepository activityLogRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.progressEntryRepository = progressEntryRepository;
        this.challengeRepository = challengeRepository;
        this.participationRepository = participationRepository;
        this.fitnessContentRepository = fitnessContentRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.activityLogRepository = activityLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Data already seeded (idempotent)
        }

        // 1. Seed System Settings
        systemSettingRepository.save(new SystemSetting("app_name", "FitTrack Pro"));
        systemSettingRepository.save(new SystemSetting("max_challenge_duration_days", "60"));
        systemSettingRepository.save(new SystemSetting("support_email", "support@fittrack.com"));
        systemSettingRepository.save(new SystemSetting("allow_user_registration", "true"));
        systemSettingRepository.save(new SystemSetting("default_weekly_goal_minutes", "150"));

        // 2. Seed Users (1 Admin, 3 Regular Users)
        User admin = new User(
                "System Admin",
                "admin@fittrack.com",
                passwordEncoder.encode("Admin@123"),
                "ROLE_ADMIN"
        );
        userRepository.save(admin);

        User john = new User(
                "John Doe",
                "john@fittrack.com",
                passwordEncoder.encode("User@123"),
                "ROLE_USER"
        );
        userRepository.save(john);

        User priya = new User(
                "Priya Sharma",
                "priya@fittrack.com",
                passwordEncoder.encode("User@123"),
                "ROLE_USER"
        );
        userRepository.save(priya);

        User rahul = new User(
                "Rahul Verma",
                "rahul@fittrack.com",
                passwordEncoder.encode("User@123"),
                "ROLE_USER"
        );
        userRepository.save(rahul);

        LocalDate today = LocalDate.now();

        // 3. Seed 14 Sample Workouts spread across the last 4 weeks
        // John's workouts (consistent runner & lifter)
        workoutRepository.save(new Workout(john, "Running", 45, "HIGH", today.minusDays(24)));
        workoutRepository.save(new Workout(john, "Strength Training", 50, "MEDIUM", today.minusDays(20)));
        workoutRepository.save(new Workout(john, "Cycling", 60, "MEDIUM", today.minusDays(16)));
        workoutRepository.save(new Workout(john, "Running", 40, "HIGH", today.minusDays(12)));
        workoutRepository.save(new Workout(john, "Strength Training", 55, "HIGH", today.minusDays(8)));
        workoutRepository.save(new Workout(john, "Yoga & Mobility", 30, "LOW", today.minusDays(4)));
        workoutRepository.save(new Workout(john, "Running", 35, "HIGH", today.minusDays(1)));
        workoutRepository.save(new Workout(john, "Core & Abs", 25, "MEDIUM", today));

        // Priya's workouts (yoga & pilates enthusiast)
        workoutRepository.save(new Workout(priya, "Pilates", 45, "MEDIUM", today.minusDays(18)));
        workoutRepository.save(new Workout(priya, "Yoga & Mobility", 60, "LOW", today.minusDays(13)));
        workoutRepository.save(new Workout(priya, "HIIT Workout", 30, "HIGH", today.minusDays(7)));
        workoutRepository.save(new Workout(priya, "Pilates", 40, "MEDIUM", today.minusDays(2)));

        // Rahul's workouts (strength & swimming)
        workoutRepository.save(new Workout(rahul, "Strength Training", 60, "HIGH", today.minusDays(15)));
        workoutRepository.save(new Workout(rahul, "Swimming", 45, "HIGH", today.minusDays(9)));
        workoutRepository.save(new Workout(rahul, "Strength Training", 50, "MEDIUM", today.minusDays(3)));

        // 4. Seed Progress Entries (Weight tracking over 4 weeks for John)
        progressEntryRepository.save(new ProgressEntry(john, 80.2, today.minusDays(28)));
        progressEntryRepository.save(new ProgressEntry(john, 79.5, today.minusDays(21)));
        progressEntryRepository.save(new ProgressEntry(john, 78.8, today.minusDays(14)));
        progressEntryRepository.save(new ProgressEntry(john, 78.0, today.minusDays(7)));
        progressEntryRepository.save(new ProgressEntry(john, 77.4, today));

        // Priya's progress entries
        progressEntryRepository.save(new ProgressEntry(priya, 62.0, today.minusDays(20)));
        progressEntryRepository.save(new ProgressEntry(priya, 61.2, today.minusDays(10)));
        progressEntryRepository.save(new ProgressEntry(priya, 60.5, today));

        // 5. Seed 3 Challenges (One Completed, One Active, One Upcoming)
        Challenge completedChallenge = new Challenge(
                "30-Day Spring Kickoff",
                "Complete 20 workouts in 30 days to establish a solid daily fitness habit.",
                today.minusDays(45),
                today.minusDays(15)
        );
        challengeRepository.save(completedChallenge);

        Challenge activeChallenge = new Challenge(
                "10,000 Steps Daily Sprint",
                "Hit at least 10,000 steps every day for two consecutive weeks to boost cardiovascular fitness.",
                today.minusDays(7),
                today.plusDays(14)
        );
        challengeRepository.save(activeChallenge);

        Challenge upcomingChallenge = new Challenge(
                "Winter Strength & Conditioning",
                "Progressive full-body resistance training focused on compound movements and hypertrophy.",
                today.plusDays(5),
                today.plusDays(35)
        );
        challengeRepository.save(upcomingChallenge);

        // 6. Seed Challenge Participations
        participationRepository.save(new ChallengeParticipation(john, completedChallenge, today.minusDays(45), "COMPLETED"));
        participationRepository.save(new ChallengeParticipation(priya, completedChallenge, today.minusDays(44), "COMPLETED"));
        participationRepository.save(new ChallengeParticipation(john, activeChallenge, today.minusDays(7), "IN_PROGRESS"));
        participationRepository.save(new ChallengeParticipation(rahul, activeChallenge, today.minusDays(6), "IN_PROGRESS"));

        // 7. Seed Fitness Content (Pending, Approved, Rejected)
        fitnessContentRepository.save(new FitnessContent(
                john,
                "5 Essential Post-Workout Recovery Habits",
                "Proper hydration, active mobility stretching, 8 hours of sleep, and balanced protein intake within 45 minutes of training accelerate muscle repair and reduce soreness.",
                "APPROVED"
        ));

        fitnessContentRepository.save(new FitnessContent(
                priya,
                "Beginner Meal Prep Strategy for Fitness Goals",
                "Preparing high-protein meals in advance helps prevent impulsive fast-food choices. Batch cook lean chicken or tofu, roasted sweet potatoes, and steamed veggies for the week ahead.",
                "APPROVED"
        ));

        fitnessContentRepository.save(new FitnessContent(
                rahul,
                "Why Progressive Overload is King in Strength Training",
                "If you lift the exact same weight for the exact same reps every month, your muscles have no stimulus to grow. Increment weight or reps gradually each week.",
                "PENDING"
        ));

        fitnessContentRepository.save(new FitnessContent(
                john,
                "Miracle Drink to Burn Belly Fat in 24 Hours",
                "Drink this secret combination of vinegar and cayenne pepper before bed to instantly burn body fat overnight.",
                "REJECTED"
        ));

        // 8. Seed Activity Logs
        LocalDateTime now = LocalDateTime.now();
        activityLogRepository.save(new ActivityLog("SYSTEM_INIT", "Database seeded with default configurations and demo accounts", "SYSTEM", now.minusDays(1)));
        activityLogRepository.save(new ActivityLog("USER_REGISTERED", "New user registered: John Doe (john@fittrack.com)", "john@fittrack.com", now.minusHours(5)));
        activityLogRepository.save(new ActivityLog("WORKOUT_LOGGED", "John Doe logged 45 min Running (HIGH)", "john@fittrack.com", now.minusHours(3)));
        activityLogRepository.save(new ActivityLog("CHALLENGE_JOINED", "Rahul Verma joined challenge: 10,000 Steps Daily Sprint", "rahul@fittrack.com", now.minusHours(2)));
        activityLogRepository.save(new ActivityLog("CONTENT_APPROVED", "Admin approved article: '5 Essential Post-Workout Recovery Habits'", "admin@fittrack.com", now.minusHours(1)));

        System.out.println(">>> Demo data successfully initialized in Fitness Tracker! <<<");
    }
}
