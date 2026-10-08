-- ===================================================================
-- Seed Data Script for Online Fitness Tracking Application
-- Default Admin: admin@fittrack.com / admin123
-- Default Users: john@example.com / user123, jane@example.com / user123
-- Note: Passwords below are pre-hashed using BCrypt ($2a$10$...)
-- ===================================================================

-- System Settings
INSERT INTO system_settings (id, setting_key, setting_value) VALUES
(1, 'app_name', 'FitTrack Pro'),
(2, 'max_challenge_duration_days', '60'),
(3, 'support_email', 'support@fittrack.com');

-- Users
-- Password for admin123 is $2a$10$e8wFvZG1J4r7Wj/gZ654.OuU4.yQ7cKffFshQ6tqRjQn4qj4U7qB2 (or generated via DataInitializer)
-- Password for user123 is  $2a$10$e8wFvZG1J4r7Wj/gZ654.OuU4.yQ7cKffFshQ6tqRjQn4qj4U7qB2
INSERT INTO users (id, name, email, password, role) VALUES
(1, 'Admin User', 'admin@fittrack.com', '$2a$10$3zZ6Vz.XG9m/32eQ5HjY4.7g3YtL6lS4qI8T1c7q2Qh0p4.m3I3G2', 'ROLE_ADMIN'),
(2, 'John Doe', 'john@example.com', '$2a$10$3zZ6Vz.XG9m/32eQ5HjY4.7g3YtL6lS4qI8T1c7q2Qh0p4.m3I3G2', 'ROLE_USER'),
(3, 'Jane Smith', 'jane@example.com', '$2a$10$3zZ6Vz.XG9m/32eQ5HjY4.7g3YtL6lS4qI8T1c7q2Qh0p4.m3I3G2', 'ROLE_USER');

-- Challenges
INSERT INTO challenges (id, title, description, start_date, end_date) VALUES
(1, '30-Day Summer Shred', 'Daily high-intensity cardio and core workouts to build stamina.', '2026-09-01', '2026-09-30'),
(2, '10,000 Steps Daily Sprint', 'Hit at least 10,000 steps every day for two consecutive weeks.', '2026-09-10', '2026-09-24');

-- Workouts
INSERT INTO workouts (id, user_id, type, duration, intensity, date) VALUES
(1, 2, 'Running', 35, 'HIGH', '2026-09-11'),
(2, 2, 'Strength Training', 45, 'MEDIUM', '2026-09-13'),
(3, 2, 'Cycling', 50, 'MEDIUM', '2026-09-14'),
(4, 3, 'Pilates', 40, 'MEDIUM', '2026-09-13');

-- Progress Entries
INSERT INTO progress_entries (id, user_id, "value", recorded_date) VALUES
(1, 2, 78.5, '2026-09-01'),
(2, 2, 78.0, '2026-09-05'),
(3, 2, 77.4, '2026-09-08'),
(4, 2, 77.1, '2026-09-12'),
(5, 2, 76.8, '2026-09-15');

-- Challenge Participations
INSERT INTO challenge_participations (id, user_id, challenge_id, joined_date, status) VALUES
(1, 2, 1, '2026-09-01', 'IN_PROGRESS'),
(2, 3, 2, '2026-09-10', 'IN_PROGRESS');

-- Fitness Contents
INSERT INTO fitness_contents (id, submitted_by, title, description, status) VALUES
(1, 2, '5 Essential Post-Workout Recovery Habits', 'Proper hydration, active mobility stretching, and balanced protein intake reduce soreness.', 'APPROVED'),
(2, 3, 'Beginner Meal Prep Strategy for Fitness Goals', 'Preparing high-protein meals in advance helps prevent impulsive fast-food choices.', 'PENDING');
