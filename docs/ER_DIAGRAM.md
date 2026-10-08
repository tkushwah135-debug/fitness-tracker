# Entity-Relationship (ER) Diagram — FitTrack Pro

Below is the complete **Mermaid Entity-Relationship Diagram** illustrating all entities, attributes, primary keys, foreign keys, and relational cardinality in the FitTrack Pro system.

You can view this directly in any markdown previewer supporting Mermaid or copy-paste it into [Mermaid Live Editor](https://mermaid.live).

```mermaid
erDiagram
    USERS ||--o{ WORKOUTS : "logs"
    USERS ||--o{ PROGRESS_ENTRIES : "records"
    USERS ||--o{ CHALLENGE_PARTICIPATIONS : "enrolls"
    USERS ||--o{ FITNESS_CONTENTS : "submits"
    CHALLENGES ||--o{ CHALLENGE_PARTICIPATIONS : "contains"

    USERS {
        bigint id PK "Auto-Increment"
        varchar name "Full Name"
        varchar email "Unique Email"
        varchar password "BCrypt Encrypted"
        varchar role "ROLE_USER or ROLE_ADMIN"
    }

    WORKOUTS {
        bigint id PK "Auto-Increment"
        bigint user_id FK "References users(id)"
        varchar type "Running, Strength, etc."
        int duration "Duration in Minutes"
        varchar intensity "LOW, MEDIUM, HIGH"
        date date "Workout Date"
    }

    PROGRESS_ENTRIES {
        bigint id PK "Auto-Increment"
        bigint user_id FK "References users(id)"
        double value "Metric Value (e.g. Weight kg)"
        date recorded_date "Date Recorded"
    }

    CHALLENGES {
        bigint id PK "Auto-Increment"
        varchar title "Challenge Title"
        text description "Goal & Description"
        date start_date "Start Date"
        date end_date "End Date"
    }

    CHALLENGE_PARTICIPATIONS {
        bigint id PK "Auto-Increment"
        bigint user_id FK "References users(id)"
        bigint challenge_id FK "References challenges(id)"
        date joined_date "Date Enrolled"
        varchar status "IN_PROGRESS or COMPLETED"
    }

    FITNESS_CONTENTS {
        bigint id PK "Auto-Increment"
        bigint submitted_by FK "References users(id)"
        varchar title "Tip Title"
        text description "Advice Details"
        varchar status "PENDING, APPROVED, REJECTED"
    }

    SYSTEM_SETTINGS {
        bigint id PK "Auto-Increment"
        varchar setting_key "Unique Key"
        varchar setting_value "Config Value"
    }

    ACTIVITY_LOGS {
        bigint id PK "Auto-Increment"
        varchar action "Action Code"
        varchar details "Description of Event"
        varchar performed_by "User Email or System"
        timestamp timestamp "Event Timestamp"
    }
```

---

### Key Relationships & Multiplicity
1. **User to Workouts (1 : N):** One registered user can record zero or many workouts. Each workout belongs strictly to one user.
2. **User to Progress Entries (1 : N):** One user logs zero or many quantitative metric tracking entries over time.
3. **User to Challenge Participations (1 : N):** A user can participate in multiple challenges. A unique constraint ensures a user cannot enroll in the same challenge twice simultaneously.
4. **Challenge to Challenge Participations (1 : N):** Each challenge can have multiple user participants.
5. **User to Fitness Content (1 : N):** A user can author and submit multiple fitness tips for administrative moderation.
6. **System Settings & Activity Logs (Standalone):** Autonomous tables managing platform runtime flags and administrative security audit logs.
