# Use Case & Sequence Diagrams — FitTrack Pro

This document contains Mermaid diagrams illustrating system interactions:
1. **System Use Case Diagram** (Actors: Regular User & Administrator)
2. **Sequence Diagram** (Workout Logging & Validation Flow)

---

## 1. System Use Case Diagram

```mermaid
flowchart LR
    subgraph Actors
        U(("fa:fa-user Standard User"))
        A(("fa:fa-user-shield System Admin"))
    end

    subgraph FitTrack System
        UC1[Register & Sign In]
        UC2[Log & Manage Workouts]
        UC3[View Visual Progress Charts]
        UC4[Join Fitness Challenges]
        UC5[Submit Fitness Tips]
        UC6[Update Profile & Password]

        UC7[View System Metrics & Stats]
        UC8[Manage Users - CRUD]
        UC9[Moderate Fitness Content]
        UC10[Configure System Settings]
        UC11[Monitor Live Activity Logs]
    end

    U --> UC1
    U --> UC2
    U --> UC3
    U --> UC4
    U --> UC5
    U --> UC6

    A --> UC1
    A --> UC7
    A --> UC8
    A --> UC9
    A --> UC10
    A --> UC11
```

---

## 2. Sequence Diagram — Workout Logging Flow

```mermaid
sequenceDiagram
    autonumber
    actor User as User Browser
    participant Filter as Spring Security Filter
    participant Ctrl as WorkoutController
    participant Svc as WorkoutService
    participant Repo as WorkoutRepository
    participant Audit as ActivityLogService
    participant DB as Database (H2 / MySQL)

    User->>Filter: POST /user/workouts/save (Workout Details)
    Filter->>Ctrl: Forward authenticated request (User Principal)
    Note over Ctrl: Validate form fields via @Valid
    alt Validation Errors Present
        Ctrl-->>User: Return to workout-form.html with field error messages
    else Valid Form Data
        Ctrl->>Svc: saveWorkout(workout, currentUser)
        Svc->>Svc: workout.setUser(currentUser)
        Svc->>Repo: save(workout)
        Repo->>DB: INSERT INTO workouts (...)
        DB-->>Repo: Saved Workout Record
        Repo-->>Svc: Workout Entity
        Svc->>Audit: log("WORKOUT_LOGGED", details, user.email)
        Audit->>DB: INSERT INTO activity_logs (...)
        Svc-->>Ctrl: Saved Workout
        Ctrl-->>User: HTTP 302 Redirect to /user/workouts (Flash success message)
    end
```

---

## 3. Sequence Diagram — Content Moderation Flow

```mermaid
sequenceDiagram
    autonumber
    actor Member as Standard Member
    actor Admin as System Admin
    participant Server as Spring Boot Application
    participant DB as Database

    Member->>Server: POST /user/content/new (Submit Tip)
    Server->>DB: Save with status = "PENDING"
    Server-->>Member: Flash: "Tip submitted for Admin review"

    Admin->>Server: GET /admin/content (Review Queue)
    Server->>DB: Query all submissions
    DB-->>Server: Return content list
    Server-->>Admin: Render content.html (Pending badges)

    Admin->>Server: POST /admin/content/status (contentId=3, status="APPROVED")
    Server->>DB: UPDATE fitness_contents SET status = 'APPROVED'
    Server->>DB: INSERT INTO activity_logs (action="CONTENT_APPROVED")
    Server-->>Admin: Redirect with "Content status updated to APPROVED"

    Note over Member,Admin: Now visible on public Landing Page & Member Tips feed!
```
