# Academic Project Report
## ONLINE FITNESS TRACKING APPLICATION (FitTrack Pro)

---

### 1. Abstract
The **Online Fitness Tracking Application (FitTrack Pro)** is a responsive, web-based health and workout management platform engineered using **Java 17**, **Spring Boot 3**, **Spring Security 6**, **Spring Data JPA**, **Thymeleaf**, and **Bootstrap 5**. The primary purpose of this project is to assist individuals in systematically planning, logging, and monitoring their physical training habits and biometric trends. By combining server-side rendering, strict role-based access control, dynamic client-side visual analytics via **Chart.js**, and automated audit activity monitoring, the system provides an end-to-end solution for both individual wellness enthusiasts and system administrators.

---

### 2. Introduction
In today's fast-paced environment, physical inactivity and irregular exercise routines have become prominent health concerns. While digital fitness trackers exist, many commercial offerings are overly complex, charge high subscription fees, or lock data within proprietary mobile silos. **FitTrack Pro** delivers an accessible, desktop-and-mobile-responsive web portal where users can register an account, log daily exercises across various intensity levels, track quantitative metrics (such as body weight) over time, and participate in community challenges to foster accountability.

---

### 3. Objectives
1. **User Empowerment:** Enable users to log workouts categorized by activity type, duration, intensity, and date.
2. **Visual Analytics:** Provide interactive visual graphs illustrating exercise time distribution and progression curves.
3. **Engagement & Gamification:** Offer community-driven fitness challenges with enrollment tracking.
4. **Knowledge Sharing:** Facilitate community fitness advice and nutrition tips with administrative moderation.
5. **Security & Data Isolation:** Implement role-based authentication (`ROLE_USER` vs. `ROLE_ADMIN`) ensuring strict privacy of personal workout entries.
6. **Administrative Governance:** Equip platform managers with live user management, system activity auditing, and global configuration capabilities.

---

### 4. Problem Statement
Many individuals fail to maintain long-term fitness routines due to:
- Absence of structured logging mechanisms.
- Lack of immediate visual feedback showcasing consistency and improvement.
- Isolation and lack of milestone-driven accountability challenges.
- Inflexible platforms that demand cumbersome native mobile installations without cross-platform accessibility.

FitTrack Pro resolves these bottlenecks by offering a centralized, intuitive web interface that requires zero client-side installation.

---

### 5. Scope
The application encompasses two dedicated actor scopes:
- **Member / User Scope:** Account creation, secure session login, workout CRUD operations, metric tracking, challenge enrollment, community article contributions, and profile customization.
- **Administrator Scope:** Comprehensive dashboard statistics, user directory management, content approval/rejection moderation, global system parameter configuration, and live activity auditing.

---

### 6. Existing vs. Proposed System

| Feature / Dimension | Existing / Manual Systems | Proposed FitTrack Pro System |
| :--- | :--- | :--- |
| **Data Recording** | Paper notebooks or disconnected spreadsheets | Centralized relational database with instant persistence |
| **Data Security** | Open to physical theft or unauthorized viewing | Encrypted passwords (BCrypt) + Session-based Spring Security |
| **Analytics** | Manual calculation of workout hours and averages | Automated Chart.js visualizations (Line & Bar charts) |
| **Accountability** | Isolated personal effort | Community challenges with real-time participation tracking |
| **Advice & Knowledge** | Scattered across unverified social media | Curated advice moderated and verified by platform admins |
| **Audit Monitoring** | None | Real-time administrative activity log with automatic polling |

---

### 7. System Requirements

#### Hardware Requirements:
- **Processor:** Intel Core i3 / AMD Ryzen 3 or higher
- **RAM:** Minimum 4 GB (8 GB recommended for development)
- **Disk Space:** 500 MB free hard disk space
- **Network:** Standard Local Area Network or Internet connection

#### Software Requirements:
- **Operating System:** Windows 10/11, Linux (Ubuntu/Debian), or macOS
- **JDK:** Java Development Kit (JDK) 17 or higher
- **Build Tool:** Apache Maven 3.8+
- **Database:** H2 In-Memory Database (Embedded) or MySQL 8.0+
- **Browser:** Google Chrome, Mozilla Firefox, Microsoft Edge, or Safari

---

### 8. Technology Stack Description
1. **Java 17 (LTS):** Core language leveraging modern language features (records, enhanced pattern matching, performance improvements).
2. **Spring Boot 3.2.5:** Micro-framework accelerating application development with embedded Tomcat, auto-configuration, and starter dependencies.
3. **Spring Data JPA & Hibernate:** Object-Relational Mapping (ORM) reducing boilerplate data access code through repository interfaces.
4. **Spring Security 6:** Provides session-based form authentication, BCrypt password hashing, and role-based URL protection.
5. **Thymeleaf 3:** Server-side Java template engine integrating directly with Spring Model attributes and HTML5 standards.
6. **Bootstrap 5.3.3:** Responsive CSS framework ensuring mobile-first styling and component layout.
7. **Chart.js:** HTML5 canvas-based charting library providing interactive visual representations of fitness data.

---

### 9. System Design & Architecture
FitTrack Pro follows the standard **Model-View-Controller (MVC)** layered architectural pattern:

```
[ Web Browser / Client ]
           │  HTTP Requests (GET / POST)
           ▼
[ Spring Security Filter Chain ] (Authenticates & Authorizes Roles)
           │
           ▼
[ Controller Layer ] (AuthController, UserController, AdminController, WorkoutController, etc.)
           │  Transfers Model Data
           ▼
[ Service Layer ] (UserService, WorkoutService, ChallengeService, ActivityLogService, etc.)
           │  Business Logic, Validations, and Ownership Verification
           ▼
[ Repository Layer ] (Spring Data JPA Repositories)
           │  Hibernate ORM Queries
           ▼
[ Database ] (H2 In-Memory DB / MySQL Relational DB)
```

---

### 10. Module Description

#### Module 1: Authentication & Authorization
- Supports account registration with email uniqueness validation and password hashing.
- Role-based redirect router (`CustomAuthenticationSuccessHandler`): admins route to `/admin/dashboard`, standard members route to `/user/dashboard`.
- Global error handling prevents leakage of internal stack traces.

#### Module 2: Workout Logging Management
- Members can record workout type, duration in minutes, intensity level (Low, Medium, High), and date.
- Enforces strict user ownership: members can only inspect, edit, or delete workouts created by their own user ID.

#### Module 3: Progress & Visual Analytics
- Enables logging of quantitative body metrics (e.g., body weight in kg).
- Dynamically feeds data into Chart.js to render a historical progression line curve and a 7-day active minutes bar chart.
- Computes active streak metrics and cumulative duration.

#### Module 4: Fitness Challenges
- Displays curated active, upcoming, and completed challenges.
- Validates against duplicate enrollments and allows users to mark participations as completed.

#### Module 5: Community Fitness Tips
- Allows users to draft and submit health advice.
- Submissions enter a `PENDING` queue until an administrator reviews and approves them for public display.

#### Module 6: Administration & Audit Monitoring
- Centralized Admin Console showcasing aggregate platform metrics.
- Complete User CRUD (Add user, Edit name/email/role, Delete user).
- Real-time Activity Log displaying user signups, workout sessions, and administrative actions with auto-refresh JavaScript polling every 12 seconds.
- Dynamic key-value system settings configuration.

---

### 11. Database Design (Entity Descriptions)

1. **`users` Table:**
   - `id` (BIGINT, PK, Auto-Increment)
   - `name` (VARCHAR(100), NOT NULL)
   - `email` (VARCHAR(100), NOT NULL, UNIQUE)
   - `password` (VARCHAR(255), NOT NULL, BCrypt Encrypted)
   - `role` (VARCHAR(20), NOT NULL, e.g. `ROLE_USER`, `ROLE_ADMIN`)

2. **`workouts` Table:**
   - `id` (BIGINT, PK)
   - `user_id` (BIGINT, FK -> users.id)
   - `type` (VARCHAR(50), NOT NULL)
   - `duration` (INT, NOT NULL)
   - `intensity` (VARCHAR(20), NOT NULL)
   - `date` (DATE, NOT NULL)

3. **`progress_entries` Table:**
   - `id` (BIGINT, PK)
   - `user_id` (BIGINT, FK -> users.id)
   - `"value"` (DOUBLE, NOT NULL)
   - `recorded_date` (DATE, NOT NULL)

4. **`challenges` Table:**
   - `id` (BIGINT, PK)
   - `title` (VARCHAR(150), NOT NULL)
   - `description` (TEXT)
   - `start_date` (DATE, NOT NULL)
   - `end_date` (DATE, NOT NULL)

5. **`challenge_participations` Table:**
   - `id` (BIGINT, PK)
   - `user_id` (BIGINT, FK -> users.id)
   - `challenge_id` (BIGINT, FK -> challenges.id)
   - `joined_date` (DATE, NOT NULL)
   - `status` (VARCHAR(30), NOT NULL)

6. **`fitness_contents` Table:**
   - `id` (BIGINT, PK)
   - `submitted_by` (BIGINT, FK -> users.id)
   - `title` (VARCHAR(200), NOT NULL)
   - `description` (TEXT NOT NULL)
   - `status` (VARCHAR(30), NOT NULL, e.g. `PENDING`, `APPROVED`, `REJECTED`)

7. **`system_settings` Table:**
   - `id` (BIGINT, PK)
   - `setting_key` (VARCHAR(100), NOT NULL, UNIQUE)
   - `setting_value` (VARCHAR(255), NOT NULL)

8. **`activity_logs` Table:**
   - `id` (BIGINT, PK)
   - `action` (VARCHAR(100), NOT NULL)
   - `details` (VARCHAR(500), NOT NULL)
   - `performed_by` (VARCHAR(100), NOT NULL)
   - `timestamp` (TIMESTAMP, NOT NULL)

---

### 12. Testing & Verification Summary

| Test Case ID | Test Scenario | Input Data | Expected Output | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | User Registration | Valid name, email, password | User stored with BCrypt password, redirected to `/login` | As expected | **PASS** |
| **TC-02** | Duplicate Email Check | Pre-existing email address | Friendly error message displayed; registration halted | As expected | **PASS** |
| **TC-03** | User Login | `john@fittrack.com` / `User@123` | Session initialized, redirected to `/user/dashboard` | As expected | **PASS** |
| **TC-04** | Admin Login | `admin@fittrack.com` / `Admin@123` | Session initialized, redirected to `/admin/dashboard` | As expected | **PASS** |
| **TC-05** | Unauthorized URL Access | Standard user accesses `/admin/dashboard` | HTTP 403 Access Denied error page shown | As expected | **PASS** |
| **TC-06** | Workout Logging | Type: Running, Duration: 30, Int: HIGH | Workout stored in DB, rendered in table & chart | As expected | **PASS** |
| **TC-07** | Workout Ownership Check | User A deletes User B's workout | SecurityException thrown; action prohibited | As expected | **PASS** |
| **TC-08** | Challenge Duplicate Join | User attempts to re-join same challenge | Duplicate enrollment blocked with error notification | As expected | **PASS** |
| **TC-09** | Content Moderation Flow | User submits tip -> Admin approves | Status transitions from `PENDING` to `APPROVED` | As expected | **PASS** |
| **TC-10** | Admin User Governance | Admin adds new member / updates role | User table and system audit log updated immediately | As expected | **PASS** |
| **TC-11** | Profile Password Change | User provides new password | Password encrypted with BCrypt; re-login works | As expected | **PASS** |
| **TC-12** | System Activity Polling | REST API queried every 12s | Returns newest activity logs in JSON format | As expected | **PASS** |

---

### 13. Screen Descriptions
1. **Landing Page (`/`):** Hero presentation, features highlights, verified fitness advice feed, and direct Sign In/Sign Up triggers.
2. **Sign In (`/login`):** Streamlined login card with error feedback and quick-fill demo buttons.
3. **Sign Up (`/register`):** Registration form with field validation warnings and password requirements.
4. **User Dashboard (`/user/dashboard`):** Personalized overview with total workouts, active duration, current streak, rule-based recommendation banner, and recent sessions.
5. **Workout Logs (`/user/workouts`):** Table displaying chronological workout records with Edit and Delete options.
6. **Log/Edit Workout Form (`/user/workouts/new`):** Clean input form with activity suggestions datalist and intensity pickers.
7. **Progress Tracking (`/user/progress`):** Metric entry card, recorded history table, and two Chart.js visual charts.
8. **Fitness Challenges (`/user/challenges`):** Available community challenges side-by-side with user's enrolled challenge history.
9. **Fitness Tips (`/user/content`):** Form for drafting health tips and feed of verified community advice.
10. **Profile Settings (`/user/profile`):** Member details update form with BCrypt password change capability.
11. **Admin Dashboard (`/admin/dashboard`):** System metric counters, workouts category distribution doughnut chart, and live polling audit table.
12. **Admin User Management (`/admin/users`):** Complete user directory with Add User and Edit User modal dialogues.
13. **Admin Content Moderation (`/admin/content`):** Submission moderation table with Approve and Reject triggers.
14. **Admin System Settings (`/admin/settings`):** Key-value configuration editing panel.

---

### 14. Limitations
- Workouts and progress metrics are manually input by users (no direct Bluetooth/wearable device hardware syncing).
- Authentication uses HTTP session cookies (ideal for single-domain web apps, rather than mobile app JWT tokens).
- Exercises use standard predefined categories rather than GPS geospatial route tracing.

---

### 15. Future Enhancements
- Integration with third-party fitness wearable APIs (e.g., Google Fit, Apple HealthKit).
- GPS-based real-time distance and route mapping via OpenStreetMap.
- Social community interaction including workout comment threads and likes.
- AI-driven meal planning and automated macronutrient intake computation.

---

### 16. Conclusion
The **Online Fitness Tracking Application (FitTrack Pro)** demonstrates a complete, reliable, and secure college-level software engineering solution. Built on industry-standard Java and Spring Boot conventions, the application emphasizes clean architectural layering, role-based security, relational database design, interactive visual data representation, and real-time administrative monitoring. It satisfies all academic evaluation parameters and serves as a strong portfolio submission.
