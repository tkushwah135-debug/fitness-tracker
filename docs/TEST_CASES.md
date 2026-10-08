# System Test Cases — FitTrack Pro

This document enumerates the comprehensive functional, security, and integration test cases executed against the FitTrack Pro application.

---

## Functional & Security Test Suite

| Test ID | Test Scenario | Preconditions | Test Input | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | User Self-Registration | Application running; email not in DB | Name: "Test Runner", Email: "test@example.com", Password: "User@123" | User created with `ROLE_USER`, password hashed with BCrypt, redirect to `/login` | Verified; stored with BCrypt hash; redirected to `/login` | **PASS** |
| **TC-02** | Prevent Duplicate Email | User with email already exists | Re-register with "test@example.com" | Registration stopped; user receives: "An account with this email already exists" | Friendly error displayed on form; no duplicate entry | **PASS** |
| **TC-03** | Standard User Login | Valid user credentials in DB | `john@fittrack.com` / `User@123` | Authentication success; session cookie set; redirect to `/user/dashboard` | Redirected to `/user/dashboard`; user banner loaded | **PASS** |
| **TC-04** | Administrator Login | Valid admin credentials in DB | `admin@fittrack.com` / `Admin@123` | Authentication success; redirect to `/admin/dashboard` | Redirected to `/admin/dashboard`; stat cards rendered | **PASS** |
| **TC-05** | Invalid Login Handling | Application running | `john@fittrack.com` / `WrongPass!` | Login fails; user redirected to `/login?error=true` with alert message | "Invalid email or password. Please try again." displayed | **PASS** |
| **TC-06** | Role-Based Access Control (RBAC) | Authenticated as standard `ROLE_USER` | Navigate directly to `http://localhost:8080/admin/dashboard` | Access denied; HTTP 403 Access Forbidden error page rendered | HTTP 403 custom error template rendered safely | **PASS** |
| **TC-07** | Workout Creation (CRUD) | Logged in as User | Type: "Running", Duration: 35, Intensity: "HIGH", Date: Today | Workout saved with current user ID; success alert; rendered in workout table | Saved and rendered in table with HIGH badge | **PASS** |
| **TC-08** | Workout Validation | Logged in as User | Duration: -10 or blank type | Form validation halts submission; field error message shown | Red validation error displayed under input | **PASS** |
| **TC-09** | Workout Ownership Security | Logged in as User A | Send POST request to update or delete User B's workout ID | `SecurityException` thrown in service layer; operation rejected | Access prohibited; user cannot alter other's workouts | **PASS** |
| **TC-10** | Progress Metric Entry | Logged in as User | Metric value: 76.5 kg, Date: Today | Saved in DB; rendered in table and plotted on Chart.js line graph | Plotted on interactive graph curve immediately | **PASS** |
| **TC-11** | Challenge Enrollment | Active challenge available | Click "Join Challenge" | Participation record created (`IN_PROGRESS`); button changes to "Already Enrolled" | Enrolled; confirmed with congratulatory alert | **PASS** |
| **TC-12** | Duplicate Challenge Join Block | User already enrolled in challenge | Trigger duplicate enrollment POST | Blocked by service; alert: "You are already enrolled in this challenge" | Duplicate record prevented | **PASS** |
| **TC-13** | Mark Challenge Completed | User enrolled in challenge | Click "Mark Done" | Status updated to `COMPLETED`; success alert shown | Badge changes to green `COMPLETED` | **PASS** |
| **TC-14** | Submit Community Tip | Logged in as User | Title: "Recovery Guide", Description: "Hydrate properly" | Saved with status `PENDING`; confirmation alert | Appears in user's submission list with PENDING badge | **PASS** |
| **TC-15** | Admin Content Approval | Logged in as Admin | Click "Approve" on pending tip | Status updated to `APPROVED`; now visible on public landing page | Status changed to APPROVED; tip displays publicly | **PASS** |
| **TC-16** | Admin Add User | Logged in as Admin | Name: "Bob", Email: "bob@fittrack.com", Role: "ROLE_USER" | New account created; password encrypted; visible in user table | Successfully added and visible in user directory | **PASS** |
| **TC-17** | Admin Delete User | Logged in as Admin | Click "Delete" on standard user | User and associated workout records removed | User deleted with confirmation notification | **PASS** |
| **TC-18** | Admin Self-Deletion Prevention | Logged in as Admin | Admin attempts to delete own user ID | Action prohibited with error: "You cannot delete your own active admin account" | Blocked safely; admin account preserved | **PASS** |
| **TC-19** | Profile Password Update | Logged in as User | New password: "NewPassword@123" | Password re-hashed with BCrypt; old password invalidated | Old password rejected; new password successfully authenticates | **PASS** |
| **TC-20** | Live System Activity Polling | Logged in as Admin | Perform actions (workout log, signup) | JavaScript polls `/admin/api/activities` every 12s; table auto-updates | JSON received and table refreshed seamlessly | **PASS** |
| **TC-21** | System Settings Management | Logged in as Admin | Update `app_name` to "FitTrack Pro Max" | Setting saved in DB; success alert shown | Setting updated in database table | **PASS** |
| **TC-22** | Non-existent Route (404) | Any browser client | Navigate to `/non-existent-page` | Clean 404 custom error page rendered without stack trace | "404 - Page Not Found" error page displayed | **PASS** |

---

## Automated Unit Testing Summary
- **Test Engine:** JUnit 5 (Jupiter) & Mockito
- **Test Classes:** `UserServiceTest`, `WorkoutServiceTest`, `ChallengeServiceTest`
- **Total Unit Tests Executed:** 8
- **Results:** 8 Passed, 0 Failures, 0 Errors, 0 Skipped (BUILD SUCCESS in Maven Surefire)
