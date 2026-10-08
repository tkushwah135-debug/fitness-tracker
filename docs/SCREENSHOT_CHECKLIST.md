# Project Report Screenshot Capture Checklist — FitTrack Pro

When preparing your final college academic report and PowerPoint presentation, take screenshots of the application in the following organized chronological order:

---

## Part 1: Public & Authentication Screens
- [ ] **1. Public Landing Page (`/`):**
  - Shows Hero banner ("FitTrack Pro — College Academic Project Edition").
  - Features overview cards (Workouts, Progress, Challenges, Admin).
  - Community fitness tips preview at the bottom.
- [ ] **2. Sign In Screen (`/login`):**
  - Clean card layout with email and password inputs.
  - "Demo Credentials (Quick Fill)" buttons for Admin and Users.
- [ ] **3. Sign Up Screen (`/register`):**
  - Registration form with Name, Email, Password, and validation indicators.
- [ ] **4. Registration Validation Error (Optional but recommended):**
  - Submitting duplicate email showing the red error banner: *"An account with this email address already exists"*.

---

## Part 2: Standard User Experience (`ROLE_USER`)
*Log in as `john@fittrack.com` / `User@123`:*
- [ ] **5. User Dashboard (`/user/dashboard`):**
  - Four top stat cards: Total Workouts, Total Active Time, Current Streak, Enrolled Challenges.
  - "Recommended for You" rule-based suggestion banner.
  - Recent Workouts table and Enrolled Challenges widget.
- [ ] **6. Workout Logs List (`/user/workouts`):**
  - Table showing logged workouts with type, duration, intensity badges (HIGH/MEDIUM/LOW), and date.
  - "Log New Workout" button.
- [ ] **7. Log New Workout Form (`/user/workouts/new`):**
  - Form displaying Type input with datalist auto-suggestions, Duration, Intensity dropdown, and Date.
- [ ] **8. Progress Tracking & Chart.js Visuals (`/user/progress`):**
  - Summary metric cards at the top.
  - "Minutes Past 7 Days" bar chart and "Metric Trend (e.g. Weight)" line chart.
  - "Record New Metric" form and Recorded History table.
- [ ] **9. Fitness Challenges (`/user/challenges`):**
  - Left panel: Available Community Challenges with "Join Challenge" / "Already Enrolled" buttons.
  - Right panel: "My Challenge History" showing enrolled challenges and "Mark Done" buttons.
- [ ] **10. Fitness Tips & Knowledge Hub (`/user/content`):**
  - "Share a Fitness Tip" submission form.
  - "My Submissions" list showing `PENDING` / `APPROVED` badges.
  - "Approved Community Advice" cards.
- [ ] **11. User Profile Settings (`/user/profile`):**
  - Edit name and email, plus optional BCrypt password update field.

---

## Part 3: Administrator Experience (`ROLE_ADMIN`)
*Log in as `admin@fittrack.com` / `Admin@123`:*
- [ ] **12. Admin Dashboard (`/admin/dashboard`):**
  - Four summary cards: Total Users, Total Workouts, Active Challenges, Participations.
  - Chart.js "Workouts by Category" doughnut chart.
  - "System Activity Monitoring" table with the green "Live Polling (every 12s)" indicator.
- [ ] **13. User Management (`/admin/users`):**
  - Full registered user table with roles.
  - Click "Add New User" button to show the modal popup.
  - Click "Edit" on a user to show the Edit details modal popup.
- [ ] **14. Content Moderation (`/admin/content`):**
  - Submissions table showing author, title, snippet, and Approve / Reject buttons.
- [ ] **15. System Settings (`/admin/settings`):**
  - Key-value configuration table with the edit form.

---

## Part 4: Security & Error Handling
- [ ] **16. Access Denied 403 Page (`/access-denied`):**
  - Log in as `john@fittrack.com` and manually navigate to `http://localhost:8080/admin/dashboard`.
  - Capture the friendly "403 - Access Forbidden" card.
- [ ] **17. H2 In-Memory Database Web Console (`/h2-console`):**
  - Login screen showing JDBC URL `jdbc:h2:mem:fittrackdb`.
  - Database tables view showing generated tables (`users`, `workouts`, `activity_logs`, etc.).

---

### Tip for Viva Presentations:
Assemble screenshots 1, 5, 8, 12, and 13 into your primary slides. They showcase full-stack completeness (HTML/CSS UI, Chart.js analytics, Spring Security RBAC, and database integrity).
