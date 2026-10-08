# 🏋️ FitTrack Pro — Online Fitness Tracking Application

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/Thymeleaf-3.x-005F0F?style=for-the-badge&logo=thymeleaf" />
  <img src="https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=for-the-badge&logo=bootstrap" />
  <img src="https://img.shields.io/badge/H2-Database-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven" />
  <img src="https://img.shields.io/badge/Tests-8%20Passing-success?style=for-the-badge" />
</p>

> A full-stack college project built with **Java Spring Boot**, **Spring Security**, **Spring Data JPA**, **Thymeleaf**, and **Bootstrap 5**. Supports two roles — **Admin** and **User** — with complete CRUD operations, role-based access control, Chart.js data visualizations, and a live activity log.

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Database Schema](#-database-schema)
- [Getting Started](#-getting-started)
- [Demo Credentials](#-demo-credentials)
- [Application Routes](#-application-routes)
- [Security](#-security)
- [Running Tests](#-running-tests)
- [Screenshots](#-screenshots)
- [Documentation](#-documentation)
- [Author](#-author)

---

## ✨ Features

### 👤 User Features
| Feature | Description |
|---------|-------------|
| 🔐 Registration & Login | Secure account creation with BCrypt password hashing |
| 🏃 Workout Logging | Add, edit, delete workouts (type, duration, intensity, date) |
| 📊 Progress Tracking | Weekly bar & line charts using Chart.js; total stats + streak counter |
| 🏆 Fitness Challenges | Browse & join challenges; duplicate join prevention |
| 📜 Challenge History | View past/completed challenges and their status |
| 📝 Submit Fitness Content | Submit articles/tips for admin review |
| 💡 Recommendations | Rule-based "Recommended for You" section on the dashboard |
| 👤 Profile Management | Update name, email, and password (BCrypt re-hashed) |

### 🛡️ Admin Features
| Feature | Description |
|---------|-------------|
| 📋 Admin Dashboard | Stats cards + Chart.js doughnut chart for workout categories |
| 👥 User Management | List, add, edit, delete users with role assignment |
| 📰 Content Moderation | Approve / Reject user-submitted fitness content |
| ⚙️ System Settings | Key-value settings page with edit form |
| 📈 Fitness Statistics | Total users, workouts, challenges, participations |
| 🔴 Live Activity Log | Real-time audit log polling every 12 seconds (no WebSockets) |

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Web MVC | Spring MVC + Thymeleaf |
| Security | Spring Security 6 (BCrypt, Session-based, RBAC) |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory, dev) / MySQL-compatible |
| Frontend | Bootstrap 5.3, Chart.js, vanilla JS |
| Build | Apache Maven 3.9 |
| Testing | JUnit 5, Mockito |
| Validation | Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Min`) |

---

## 📁 Project Structure

```
fitness-tracker/
├── src/
│   ├── main/
│   │   ├── java/com/fittrack/
│   │   │   ├── FitnessTrackerApplication.java   ← Main entry point
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java           ← Spring Security + RBAC
│   │   │   │   ├── CustomAuthenticationSuccessHandler.java
│   │   │   │   └── DataInitializer.java          ← Seed data on startup
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── WorkoutController.java
│   │   │   │   ├── ProgressController.java
│   │   │   │   ├── ChallengeController.java
│   │   │   │   ├── FitnessContentController.java
│   │   │   │   └── AdminController.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── Workout.java
│   │   │   │   ├── ProgressEntry.java
│   │   │   │   ├── Challenge.java
│   │   │   │   ├── ChallengeParticipation.java
│   │   │   │   ├── FitnessContent.java
│   │   │   │   ├── SystemSetting.java
│   │   │   │   └── ActivityLog.java
│   │   │   ├── repository/             ← Spring Data JPA Repositories (8)
│   │   │   ├── service/                ← Business logic layer (7 services)
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java   ← 404, 403, 500 handler
│   │   └── resources/
│   │       ├── templates/
│   │       │   ├── index.html           ← Landing page
│   │       │   ├── login.html
│   │       │   ├── register.html
│   │       │   ├── error.html
│   │       │   ├── fragments/
│   │       │   │   └── navbar.html      ← Shared navbar fragment
│   │       │   ├── user/
│   │       │   │   ├── dashboard.html
│   │       │   │   ├── workouts.html
│   │       │   │   ├── workout-form.html
│   │       │   │   ├── progress.html
│   │       │   │   ├── challenges.html
│   │       │   │   ├── content.html
│   │       │   │   └── profile.html
│   │       │   └── admin/
│   │       │       ├── dashboard.html
│   │       │       ├── users.html
│   │       │       ├── content.html
│   │       │       └── settings.html
│   │       ├── static/                  ← CSS, JS, images
│   │       ├── application.properties
│   │       └── schema.sql
│   └── test/
│       └── java/com/fittrack/
│           ├── UserServiceTest.java      ← 3 tests
│           ├── WorkoutServiceTest.java   ← 3 tests
│           └── ChallengeServiceTest.java ← 2 tests
├── docs/
│   ├── README.md
│   ├── PROJECT_REPORT.md
│   ├── ER_DIAGRAM.md
│   ├── USE_CASE_DIAGRAM.md
│   ├── TEST_CASES.md
│   ├── VIVA_QA.md
│   └── SCREENSHOT_CHECKLIST.md
├── pom.xml
└── README.md
```

---

## 🗄 Database Schema

The application uses **8 JPA entities** mapped to H2 (in-memory) tables:

```
users               → id, name, email, password, role, created_at
workouts            → id, user_id, type, duration_minutes, intensity, workout_date
progress_entries    → id, user_id, value, recorded_date, notes
challenges          → id, title, description, start_date, end_date, status
challenge_participations → id, user_id, challenge_id, joined_at, result
fitness_contents    → id, user_id, title, body, status, submitted_at
system_settings     → id, setting_key, setting_value, updated_at
activity_logs       → id, actor, action, details, timestamp
```

> H2 Console is available at `http://localhost:8080/h2-console`
> (JDBC URL: `jdbc:h2:mem:fittrackdb`, Username: `SA`, no password)

---

## 🚀 Getting Started

### Prerequisites

Make sure you have installed:
- **Java 17+** — [Download JDK 17](https://adoptium.net/)
- **Apache Maven 3.9+** — [Download Maven](https://maven.apache.org/download.cgi)

Verify installation:
```bash
java -version
mvn -version
```

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/fitness-tracker.git
cd fitness-tracker
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

That's it! The app starts on **http://localhost:8080**

### 3. Build a JAR (Optional)

```bash
mvn clean package
java -jar target/fitness-tracker-1.0.0.jar
```

### Windows Users (if Java/Maven not in PATH)

If you get `mvn not found`, set environment variables first:
```powershell
$env:JAVA_HOME = "C:\path\to\your\jdk17"
$env:PATH = "$env:JAVA_HOME\bin;C:\path\to\maven\bin;$env:PATH"
mvn spring-boot:run
```

> **Tip:** Set `JAVA_HOME` and Maven permanently in **System Environment Variables** so you never need to do this again.

---

## 🔑 Demo Credentials

The app seeds demo data automatically on every startup.

| Role | Email | Password |
|------|-------|----------|
| 🛡️ Admin | `admin@fittrack.com` | `Admin@123` |
| 👤 User | `john@fittrack.com` | `User@123` |
| 👤 User | `priya@fittrack.com` | `User@123` |
| 👤 User | `rahul@fittrack.com` | `User@123` |

> All passwords are stored as **BCrypt hashes** — never plain text.

---

## 🗺 Application Routes

### Public Routes
| Route | Description |
|-------|-------------|
| `GET /` | Landing page |
| `GET /login` | Login page |
| `GET /register` | Registration page |
| `POST /register` | Submit registration |

### User Routes (`/user/**` — requires `ROLE_USER`)
| Route | Description |
|-------|-------------|
| `GET /user/dashboard` | User dashboard with stats & recommendations |
| `GET /user/workouts` | View all workouts |
| `GET /user/workouts/new` | Add workout form |
| `POST /user/workouts/save` | Save workout |
| `GET /user/workouts/edit/{id}` | Edit workout form |
| `POST /user/workouts/delete/{id}` | Delete workout |
| `GET /user/progress` | Progress page with charts |
| `GET /user/challenges` | Browse & join challenges |
| `GET /user/content` | Submit fitness content |
| `GET /user/profile` | View/edit profile |
| `POST /user/profile/update` | Save profile changes |

### Admin Routes (`/admin/**` — requires `ROLE_ADMIN`)
| Route | Description |
|-------|-------------|
| `GET /admin/dashboard` | Admin dashboard with stats & live log |
| `GET /admin/api/activities` | REST endpoint for activity polling |
| `GET /admin/users` | User management table |
| `POST /admin/users/save` | Add / edit user |
| `POST /admin/users/delete/{id}` | Delete user |
| `GET /admin/content` | Content moderation table |
| `POST /admin/content/update-status/{id}` | Approve / Reject content |
| `GET /admin/settings` | System settings |
| `POST /admin/settings/save` | Save settings |

---

## 🔒 Security

- **BCrypt password hashing** — all passwords hashed with strength 12
- **Role-Based Access Control (RBAC)**:
  - `/admin/**` → only `ROLE_ADMIN`
  - `/user/**` → only `ROLE_USER`
  - Unauthorized access → redirected to `/access-denied`
- **Session-based authentication** — Spring Security manages sessions
- **Ownership checks** — users can only view/edit/delete their own workouts and progress entries
- **Server-side validation** — `@NotBlank`, `@Email`, `@Min`, etc. with form error messages
- **Duplicate email prevention** — friendly error message on registration and user creation
- **Global exception handling** — no raw stack traces shown to users; custom 404/403/500 pages

---

## ✅ Running Tests

```bash
mvn test
```

**8 tests, all passing:**

| Test Class | Tests | What it covers |
|------------|-------|----------------|
| `UserServiceTest` | 3 | Registration, duplicate email, admin self-delete prevention |
| `WorkoutServiceTest` | 3 | Save workout, unauthorized update, authorized delete |
| `ChallengeServiceTest` | 2 | Join challenge success, duplicate join prevention |

---

## 📸 Screenshots

> *(Add screenshots here after running the app)*

| Page | Description |
|------|-------------|
| Landing Page | Hero section, features, CTA buttons |
| Login Page | Quick-fill demo buttons for all accounts |
| User Dashboard | Stats cards, recommendations, recent workouts |
| Workout Log | Table with Add/Edit/Delete; success messages |
| Progress Page | Chart.js bar chart + line chart |
| Challenges Page | Available challenges with Join button |
| Admin Dashboard | Stats + Chart.js doughnut + live activity log (auto-refresh) |
| User Management | Add/Edit user modals; delete with confirmation |
| Content Moderation | Approve/Reject buttons with status badges |

---

## 📚 Documentation

Detailed documentation is available in the [`/docs`](./docs) folder:

| File | Description |
|------|-------------|
| [`PROJECT_REPORT.md`](./docs/PROJECT_REPORT.md) | Full project report — abstract, objectives, modules, architecture |
| [`ER_DIAGRAM.md`](./docs/ER_DIAGRAM.md) | Entity-Relationship diagram (Mermaid) |
| [`USE_CASE_DIAGRAM.md`](./docs/USE_CASE_DIAGRAM.md) | Use case diagrams for Admin & User roles |
| [`TEST_CASES.md`](./docs/TEST_CASES.md) | Detailed test case document (unit + manual) |
| [`VIVA_QA.md`](./docs/VIVA_QA.md) | 30 expected viva questions with answers |
| [`SCREENSHOT_CHECKLIST.md`](./docs/SCREENSHOT_CHECKLIST.md) | Checklist of screenshots needed for submission |

---

## 🏗 Architecture Overview

```
Browser (Thymeleaf + Bootstrap 5)
        │
        ▼
Spring MVC Controllers
        │
        ▼
Service Layer (Business Logic + Validation + Activity Logging)
        │
        ▼
Spring Data JPA Repositories
        │
        ▼
H2 In-Memory Database (dev) / MySQL (prod)
```

**Key design decisions:**
- **Layered architecture** — Controller → Service → Repository → Entity
- **No circular dependencies** — `ActivityLogService` is standalone; all other services inject it
- **Thymeleaf fragments** — `navbar.html` shared across all pages using `th:replace`
- **H2 reserved keyword fix** — `ProgressEntry.value` column uses `@Column(name = "\"value\"")` due to H2 treating `VALUE` as reserved
- **Rule-based recommendations** — no ML/AI; computed from most-logged workout type + weekly minutes

---

## 👨‍💻 Author

**Tushar**
- College Project — Online Fitness Tracking Application
- Built with: Java 17, Spring Boot 3.2.5, Thymeleaf, Bootstrap 5, H2, Maven

---

## 📄 License

This project is for **educational purposes** (college submission). Feel free to use it as a reference.

---

<p align="center">
  Made with ❤️ using Spring Boot & Bootstrap 5
</p>
