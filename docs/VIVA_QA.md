# Viva Voce & Project Defense Q&A — FitTrack Pro
## 25 Essential Examination Questions & Concise Answers

---

### Q1: What is Spring Boot, and why did you choose it over standard Spring Framework?
**Answer:** Spring Boot is an opinionated extension of the Spring framework. It simplifies development by providing **auto-configuration**, an **embedded web server (Tomcat)**, and **starter dependencies (`spring-boot-starter-web`)**. This eliminates complex XML configurations and allows us to run the application with a single command or JAR file without setting up external servers.

---

### Q2: What is the MVC architectural pattern and how does it work in your project?
**Answer:** MVC stands for **Model-View-Controller**:
- **Model:** Java entities (`User`, `Workout`) representing database tables and domain data.
- **View:** Thymeleaf HTML templates rendered on the server with Bootstrap styling.
- **Controller:** `@Controller` classes that receive HTTP requests, invoke business services, attach data to the Model, and return template names.

---

### Q3: What is Spring Data JPA, and how does it simplify database operations?
**Answer:** Spring Data JPA is an abstraction built on top of JPA and Hibernate. Instead of writing boilerplate SQL or JDBC code, we declare interfaces extending `JpaRepository<T, ID>`. Spring automatically generates CRUD methods (`save`, `findById`, `findAll`, `delete`) and query methods based on method names (e.g., `findByEmail`).

---

### Q4: How is user authentication implemented in FitTrack Pro?
**Answer:** Authentication is handled by **Spring Security 6** using standard **Session-based Form Login**. When the user posts their email and password to `/login`, Spring Security invokes our custom `UserDetailsService`, loads the user from `UserRepository`, checks the password using `BCryptPasswordEncoder`, and establishes an HTTP session (`JSESSIONID`).

---

### Q5: What is BCrypt and why should plain-text passwords never be stored?
**Answer:** BCrypt is an adaptive cryptographic one-way hashing function that incorporates a random **salt** and a computational work factor. Plain-text passwords must never be stored because a database compromise would expose user credentials. With BCrypt, even identical passwords yield distinct hashes, protecting against rainbow table attacks.

---

### Q6: How does Role-Based Access Control (RBAC) work in your application?
**Answer:** In `SecurityConfig`, we configure `HttpSecurity` with URL authorization rules:
- `.requestMatchers("/admin/**").hasRole("ADMIN")`
- `.requestMatchers("/user/**").hasRole("USER")`
- Public routes (`/`, `/login`, `/register`) are marked `.permitAll()`
If a standard user tries to access an `/admin/**` URL, Spring Security denies access and displays our custom 403 error page.

---

### Q7: How does the application redirect users to different dashboards after login?
**Answer:** We implemented a `CustomAuthenticationSuccessHandler`. After successful authentication, it inspects the user's `GrantedAuthority`. If the user has `ROLE_ADMIN`, they are redirected to `/admin/dashboard`; if `ROLE_USER`, they are redirected to `/user/dashboard`.

---

### Q8: What database are you using, and how easy is it to switch between H2 and MySQL?
**Answer:** By default, the application runs on **H2 In-Memory Database** with zero setup needed (useful for demonstration and testing). In `application.properties`, we have a pre-configured, commented MySQL block. To switch to MySQL, we simply uncomment the MySQL properties and provide database credentials. Spring Data JPA handles table creation automatically via `hibernate.ddl-auto=update`.

---

### Q9: What is the purpose of Thymeleaf and how does it differ from JSP?
**Answer:** Thymeleaf is a modern server-side Java template engine that processes standard HTML5. Unlike JSP, Thymeleaf templates can be viewed as natural templates directly in a web browser without a running server. It integrates smoothly with Spring using attributes like `th:text`, `th:each`, `th:if`, and `sec:authorize`.

---

### Q10: How do you prevent a user from deleting or modifying another user's workouts?
**Answer:** We enforce **ownership verification** in the service layer (`WorkoutService`). Before updating or deleting a workout by ID, the service retrieves the record and compares `workout.getUser().getId()` with the authenticated user's ID (`user.getId()`). If they do not match, a `SecurityException` is thrown.

---

### Q11: How did you implement Chart.js graphs in Thymeleaf templates?
**Answer:** The controller gathers time-series or category data (e.g., dates and values), passes them to the Thymeleaf Model as Java Lists, and Thymeleaf renders them inline as JavaScript arrays using `/*[[${chartLabels}]]*/` and `/*[[${chartValues}]]*/`. The Chart.js library on the client then binds to the `<canvas>` element and renders dynamic Line, Bar, or Doughnut graphs.

---

### Q12: How does the live system activity monitoring feature work without WebSockets?
**Answer:** It uses **JavaScript AJAX Polling**. The `AdminController` exposes a REST endpoint (`/admin/api/activities`) returning the 20 most recent activity logs as JSON. On the Admin Dashboard, a lightweight JavaScript `setInterval` fetches this endpoint every 12 seconds and dynamically updates the HTML table without requiring full page reloads or complex WebSocket infrastructure.

---

### Q13: What is the purpose of the `DataInitializer` class?
**Answer:** `DataInitializer` implements `CommandLineRunner`. When the Spring Boot application boots up, it checks if `userRepository.count() == 0`. If the database is empty, it automatically seeds default administrators (`Admin@123`), sample users (`User@123`), 14 historical workouts, 3 challenges, and sample articles, making the demo ready immediately without manual data entry.

---

### Q14: How is duplicate email registration prevented?
**Answer:** At both database and service layers:
1. The `users` table has a `UNIQUE` constraint on the `email` column.
2. In `UserService.registerUser()`, we call `userRepository.existsByEmail()`. If true, an `IllegalArgumentException` is thrown and a friendly error message is displayed on the registration form.

---

### Q15: How does duplicate challenge enrollment prevention work?
**Answer:** `ChallengeParticipationRepository` provides `existsByUserAndChallenge(user, challenge)`. When a user clicks "Join Challenge", `ChallengeService` checks this method first; if the user is already enrolled, it throws an `IllegalStateException` rather than creating a duplicate row.

---

### Q16: How did you calculate the user's workout streak?
**Answer:** In `WorkoutService.calculateStreak(User user)`, we extract all distinct workout dates for that user sorted descending. We check if the user worked out today or yesterday. If so, we iterate backward consecutive calendar days, incrementing the streak counter until a day is missed.

---

### Q17: How does the rule-based fitness recommendation engine work?
**Answer:** In `WorkoutService.getRecommendation(User user)`, the service inspects the user's workout history:
- If no workouts are logged, it suggests beginner-friendly light cardio or walking.
- If the most frequent workout type is Running/Cardio, it suggests adding strength training for balanced endurance.
- If the most frequent type is Strength Training, it suggests active recovery and yoga.
- It also tracks whether the user is meeting the WHO standard of 150 active minutes per week.

---

### Q18: What is Global Exception Handling and how is it implemented?
**Answer:** We created a `@ControllerAdvice` class (`GlobalExceptionHandler`) that also implements Spring Boot's `ErrorController`. It intercepts exceptions like `SecurityException` and standard HTTP errors (such as 404 and 403), rendering a clean `error.html` template. This prevents exposing internal server stack traces to users.

---

### Q19: Why was the column `"value"` in `ProgressEntry` enclosed in quotes in JPA?
**Answer:** In SQL standards and specifically H2 database, `VALUE` is a reserved SQL keyword. If unquoted, Hibernate generates SQL syntax errors during table creation or querying. We used `@Column(name = "\"value\"")` to escape it safely.

---

### Q20: What are `@Valid` and `BindingResult` in Spring MVC?
**Answer:** `@Valid` triggers Bean Validation annotations (such as `@NotBlank`, `@Email`, `@Min`, `@Positive`) on model entities when form data is received. `BindingResult` captures any validation errors immediately so the controller can inspect `bindingResult.hasErrors()` and return the form with inline error alerts instead of failing.

---

### Q21: What is the relationship between the `Challenge` and `ChallengeParticipation` entities?
**Answer:** It is a **Many-to-Many** relationship resolved through an explicit join entity (`ChallengeParticipation`). This enables storing additional metadata per enrollment, such as `joinedDate` and completion `status` (`IN_PROGRESS`, `COMPLETED`).

---

### Q22: What is the difference between `@ManyToOne(fetch = FetchType.LAZY)` and `FetchType.EAGER`?
**Answer:** `FetchType.EAGER` fetches associated parent entity records immediately upon loading the child. `FetchType.LAZY` defers loading the related entity until it is explicitly accessed by getter methods. Using `LAZY` improves database performance and prevents unnecessary join queries.

---

### Q23: How are unit tests written for services in this project?
**Answer:** We use **JUnit 5** and **Mockito** (`@ExtendWith(MockitoExtension.class)`). We mock repository and auxiliary dependencies (`@Mock`) and test service logic in isolation (`@InjectMocks`), verifying both expected return values and exception triggers without requiring an active database or network connection.

---

### Q24: What is a runnable JAR file and how is it generated?
**Answer:** Spring Boot's Maven plugin repackages compiled application code and all nested third-party dependencies into a single fat/executable JAR file (`target/fitness-tracker-1.0.0.jar`). It can be launched anywhere Java 17 is installed using `java -jar <filename>.jar`.

---

### Q25: How does Content Moderation work between standard users and administrators?
**Answer:** When a standard member submits a fitness tip, the entity is stored with `status = "PENDING"`. It is hidden from public views. Platform administrators navigate to `/admin/content`, review the submission, and click "Approve" or "Reject". Only approved articles appear on the public Landing Page and community knowledge hub.
