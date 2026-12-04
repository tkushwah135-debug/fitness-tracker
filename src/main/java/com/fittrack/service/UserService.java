package com.fittrack.service;

import com.fittrack.entity.User;
import com.fittrack.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class handling User registration, authentication lookup,
 * profile updates, and admin user management (CRUD).
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class UserService {

    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final ProgressEntryRepository progressEntryRepository;
    private final ChallengeParticipationRepository participationRepository;
    private final FitnessContentRepository fitnessContentRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    @Autowired
    public UserService(UserRepository userRepository,
                       WorkoutRepository workoutRepository,
                       ProgressEntryRepository progressEntryRepository,
                       ChallengeParticipationRepository participationRepository,
                       FitnessContentRepository fitnessContentRepository,
                       PasswordEncoder passwordEncoder,
                       ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.progressEntryRepository = progressEntryRepository;
        this.participationRepository = participationRepository;
        this.fitnessContentRepository = fitnessContentRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    /**
     * Registers a new standard user with ROLE_USER and BCrypt encoded password.
     */
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("An account with this email address already exists. Please login or use a different email.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        User saved = userRepository.save(user);

        activityLogService.log("USER_REGISTERED",
                "New user registered: " + saved.getName() + " (" + saved.getEmail() + ")",
                saved.getEmail());
        return saved;
    }

    /**
     * Creates a new user directly by Admin (can specify ROLE_ADMIN or ROLE_USER).
     */
    public User createUserByAdmin(User user, String adminEmail) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("ROLE_USER");
        }
        User saved = userRepository.save(user);

        activityLogService.log("USER_CREATED_BY_ADMIN",
                "Admin created user: " + saved.getName() + " (" + saved.getEmail() + ") with role " + saved.getRole(),
                adminEmail);
        return saved;
    }

    /**
     * Admin updates a user's name, email, and role.
     */
    public User updateUserByAdmin(Long userId, String name, String email, String role, String adminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email " + email + " is already in use by another user.");
        }

        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        User saved = userRepository.save(user);

        activityLogService.log("USER_UPDATED_BY_ADMIN",
                "Admin updated user #" + userId + " (" + saved.getEmail() + ", role: " + saved.getRole() + ")",
                adminEmail);
        return saved;
    }

    /**
     * Retrieves a user by their registered email address.
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Retrieves a user by ID.
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Returns a list of all registered users for Admin view.
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Updates the role of a user (ROLE_USER or ROLE_ADMIN).
     */
    public User updateRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        user.setRole(newRole);
        User saved = userRepository.save(user);
        activityLogService.log("ROLE_UPDATED",
                "Role for " + saved.getEmail() + " changed to " + newRole,
                "ADMIN");
        return saved;
    }

    /**
     * Atomically deletes a user account and all associated records within a single transaction.
     * Protects an admin from deleting their own active account.
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId, String currentAdminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalStateException("You cannot delete your own active admin account.");
        }

        // Delete dependent records first inside the same transaction so partial deletions roll back on failure
        workoutRepository.deleteByUser(user);
        progressEntryRepository.deleteByUser(user);
        participationRepository.deleteByUser(user);
        fitnessContentRepository.deleteBySubmittedBy(user);

        userRepository.delete(user);
        activityLogService.log("USER_DELETED",
                "User " + user.getEmail() + " and associated records were deleted by Admin",
                currentAdminEmail);
    }

    /**
     * Updates user profile (name, email, and optional new password).
     */
    public User updateProfile(Long userId, String name, String email, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // Check if email changed and if new email already in use
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use by another account.");
        }

        user.setName(name);
        user.setEmail(email);

        if (newPassword != null && !newPassword.trim().isEmpty()) {
            if (newPassword.trim().length() < 6) {
                throw new IllegalArgumentException("New password must be at least 6 characters.");
            }
            user.setPassword(passwordEncoder.encode(newPassword.trim()));
        }

        User saved = userRepository.save(user);
        activityLogService.log("PROFILE_UPDATED",
                "User " + saved.getEmail() + " updated their profile information",
                saved.getEmail());
        return saved;
    }

    /**
     * Total user count for dashboard metric.
     */
    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }
}
