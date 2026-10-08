# FitTrack Pro — Online Fitness Tracking Application

> **Academic College Project Level — Fully Functional, Submission Ready**

---

## 1. Project Overview
**FitTrack Pro** is an intuitive, web-based Online Fitness Tracking Application built using **Java 17**, **Spring Boot 3**, **Spring Security 6**, **Spring Data JPA**, **Thymeleaf**, and **Bootstrap 5**. The system allows individual users to log workouts, track body metrics and active minutes over time using dynamic **Chart.js** charts, join community fitness challenges, and receive rule-based exercise recommendations. It also provides an **Administrative Console** for user management, content moderation, system setting customization, and live activity monitoring.

---

## 2. Technology Stack
- **Programming Language:** Java 17 (Amazon Corretto / OpenJDK)
- **Framework:** Spring Boot 3.2.5 (Spring MVC, Spring Data JPA, Spring Security)
- **Template Engine:** Thymeleaf 3 + Thymeleaf Spring Security 6 dialect
- **UI & Styling:** Bootstrap 5.3.3 + Bootstrap Icons 1.11.3
- **Visualization:** Chart.js 4.x (Doughnut, Bar, and Line charts)
- **Database:**
  - **H2 Database (In-Memory)** — *Default with zero setup needed*
  - **MySQL 8.x** — *Production/local alternative, easily toggled in properties*
- **Build Tool:** Apache Maven 3.9+
- **Unit Testing:** JUnit 5 + Mockito

---

## 3. Features by Role

| Feature Area | User Role (`ROLE_USER`) | Admin Role (`ROLE_ADMIN`) |
| :--- | :--- | :--- |
| **Authentication** | Registration & Login via Spring Security | Protected Login with Admin redirection |
| **Dashboard** | Metrics cards (Workouts, Minutes, Streak), Rule-based recommendations | System counts (Users, Workouts, Challenges, Participations), Chart.js category stats |
| **Workouts** | Full CRUD (Type, Duration, Intensity, Date) with strict user ownership | Global workout aggregation and metrics |
| **Progress Tracking** | Weight/metric history table + Chart.js line & weekly bar graphs | Monitored in overall database |
| **Challenges** | Browse active/upcoming challenges, Join (no duplicates), mark Complete | Monitored in system metrics |
| **Fitness Tips** | Read approved tips; Submit new tips for admin review | Moderate submissions: Approve or Reject |
| **User Governance** | Profile edit (Name, Email, BCrypt Password change) | Full User Management: Add, Edit, Change Role, Delete |
| **System Audit** | Personal actions logged automatically | Live Activity Monitor with auto-polling (every 12s) |
| **Settings** | Governed by platform settings | Key-Value configuration manager |

---

## 4. Default Seed Credentials

The application initializes default demo data automatically on first run:

| Role | Email Address | Password | Description |
| :--- | :--- | :--- | :--- |
| **System Admin** | `admin@fittrack.com` | `Admin@123` | Full administrative privileges |
| **Standard User 1** | `john@fittrack.com` | `User@123` | Active user with 8 workouts & progress history |
| **Standard User 2** | `priya@fittrack.com` | `User@123` | Active user with yoga & pilates workouts |
| **Standard User 3** | `rahul@fittrack.com` | `User@123` | Active user enrolled in step challenge |

*Note: All passwords are securely encrypted using BCrypt before persistence.*

---

## 5. Prerequisites & Environment Setup

### Required Tools:
1. **JDK 17** installed and configured (`JAVA_HOME` environment variable set).
2. **Apache Maven 3.8+** installed and available on PATH.
3. Modern Web Browser (Chrome, Firefox, Edge).

---

## 6. How to Run the Application

### Option A: Running with Maven (Recommended)
Open your terminal inside the project directory (`fitness-tracker`):

```powershell
# Set Java and Maven environment variables (Windows PowerShell)
$env:JAVA_HOME = "C:\Users\TUSHAR\tools\jdk-17\jdk17.0.20_10"
$env:PATH = "$env:JAVA_HOME\bin;C:\Users\TUSHAR\tools\maven\apache-maven-3.9.6\bin;$env:PATH"

# Run Spring Boot
mvn spring-boot:run
```

Once the application starts, access:
* **Web Application:** `http://localhost:8080`
* **H2 Database Console:** `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:fittrackdb`
  - **User Name:** `sa`
  - **Password:** *(leave blank)*

---

### Option B: Running as Standalone JAR Package
```powershell
mvn clean package
java -jar target/fitness-tracker-1.0.0.jar
```

---

### Option C: Switching from H2 to MySQL (Optional)
1. Open `src/main/resources/application.properties`.
2. Comment out the H2 settings block.
3. Uncomment the MySQL configuration block:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/fitness_tracker?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
   ```
4. Start MySQL server and run `mvn spring-boot:run`.

---

## 7. Project Directory Structure
```
fitness-tracker/
│
├── pom.xml                               # Project Object Model dependencies
├── README.md                             # Quick project overview
├── docs/                                 # Complete Academic Submission Documentation
│   ├── README.md                         # Detailed project guide
│   ├── PROJECT_REPORT.md                 # Complete academic project report
│   ├── ER_DIAGRAM.md                     # Database ER Diagram (Mermaid)
│   ├── USE_CASE_DIAGRAM.md               # Use Case & Sequence Diagrams (Mermaid)
│   ├── TEST_CASES.md                     # Comprehensive Test Cases Table
│   ├── VIVA_QA.md                        # 25 Viva Examination Questions & Answers
│   └── SCREENSHOT_CHECKLIST.md           # Report Screenshot Capture Checklist
│
└── src/
    ├── main/
    │   ├── java/com/fittrack/
    │   │   ├── FitnessTrackerApplication.java
    │   │   ├── config/                   # SecurityConfig, DataInitializer, SuccessHandler
    │   │   ├── controller/               # Auth, User, Admin, Workout, Progress, Challenge, Content
    │   │   ├── entity/                   # User, Workout, ProgressEntry, Challenge, Content, etc.
    │   │   ├── exception/                # GlobalExceptionHandler & ErrorController
    │   │   ├── repository/               # Spring Data JPA Repository interfaces
    │   │   └── service/                  # Business logic & ownership checks
    │   └── resources/
    │       ├── application.properties    # H2 / MySQL configuration
    │       ├── schema.sql                # SQL reference schema
    │       ├── data.sql                  # Seed data script
    │       └── templates/                # Thymeleaf HTML Templates
    │           ├── index.html            # Landing / Home page
    │           ├── login.html            # Sign In view
    │           ├── register.html         # Sign Up view
    │           ├── error.html            # 404 / 403 / 500 Error template
    │           ├── fragments/            # Navbar & Alert templates
    │           ├── admin/                # Admin views (dashboard, users, content, settings)
    │           └── user/                 # User views (dashboard, workouts, progress, challenges, etc.)
    └── test/
        └── java/com/fittrack/            # Unit tests for Services & Security
```
