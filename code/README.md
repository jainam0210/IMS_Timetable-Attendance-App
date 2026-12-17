# IMS Prototype - Full Project Documentation

## 1. Project Overview

IMS Prototype is an Android application built with Kotlin and Jetpack Compose for institutional workflow simulation.

The app demonstrates:
- Role-based dashboards for Admin, Faculty, and Student
- Timetable creation and visualization (admin create/edit/delete; faculty/student read-only views)
- Attendance tracking for all roles, with marking/reporting for Admin and Faculty
- CSV export of attendance reports (Admin/Faculty only)
- Local persistence using Room database and Kotlin Flow

This project is implemented as a single-module Android app with a clear layered structure:
- UI layer: Compose screens/components + navigation state
- State layer: `MainViewModel` with reactive StateFlows
- Data layer: Room entities, DAOs, and repository abstraction

## 2. Tech Stack

- Language: Kotlin
- UI: Jetpack Compose + Material 3
- Architecture style: MVVM-like with repository pattern
- Persistence: Room (SQLite)
- Reactive streams: Kotlin Flow / StateFlow
- Build system: Gradle Kotlin DSL
- Android SDK:
  - compileSdk: 34
  - targetSdk: 34
  - minSdk: 24

Primary dependencies include:
- `androidx.compose:*` (Compose UI + Material3)
- `androidx.lifecycle:*` (ViewModel + lifecycle Compose integration)
- `androidx.navigation:navigation-compose`
- `androidx.room:*` with KSP compiler

## 3. Build & Run Instructions

### 3.1 Prerequisites

- Android Studio (latest stable recommended)
- Android SDK 34 installed
- JDK 17

### 3.2 Open and Build

1. Open the `code` folder in Android Studio.
2. Let Gradle sync complete.
3. Build the app using one of:
   - Android Studio: Build > Make Project
   - Terminal: `./gradlew assembleDebug` (Linux/Mac) or `gradlew.bat assembleDebug` (Windows)

### 3.3 Run

1. Start an emulator or connect a physical Android device.
2. Run the `app` configuration.
3. The launcher activity is `MainActivity`.

## 4. High-Level Architecture

### 4.1 Layers

1. Presentation/UI
- Compose screens in `ui/screens`
- Reusable components in `ui/components`
- Local route state handled in `ImsApp`

2. ViewModel
- `MainViewModel` exposes StateFlow-backed UI state
- Handles all CRUD events and business filtering logic

3. Data
- `ImsRepository` abstracts Room access
- `AttendanceDao` and `TimetableDao` perform DB operations

4. Storage
- `AppDatabase` singleton Room database
- Entities: `AttendanceRecord`, `TimetableEntry`

### 4.2 Data Flow

User action -> Compose callback -> `MainViewModel` method -> Repository -> DAO -> Room

Room emits updated Flow -> ViewModel StateFlow updates -> Compose recomposition

## 5. Project Structure

```text
code/
  app/
    src/main/java/com/example/imsprototype/
      MainActivity.kt
      data/
        AppDatabase.kt
        Dao.kt
        Entities.kt
        ImsRepository.kt
      ui/
        ImsApp.kt
        MainViewModel.kt
        components/
          AttendanceCircle.kt
          BottomNavBar.kt
          QuickActionCard.kt
          TopBar.kt
        screens/
          AttendanceScreen.kt
          DashboardScreen.kt
          LoginScreen.kt
          TimetableScreen.kt
        theme/
          Color.kt
          Theme.kt
          Type.kt
```

## 6. Core Modules

### 6.1 App Entry and App Shell

- `MainActivity`
  - Initializes Room database
  - Creates repository and ViewModel
  - Sets Compose content with `AcademicAtelierTheme`

- `ImsApp`
  - Handles login state with a local `isLoggedIn` flag
  - Switches between routes:
    - `login`
    - `dashboard`
    - `attendance`
    - `timetable`
  - Renders bottom navigation after login
  - Supports role cycling through Admin -> Faculty -> Student

### 6.2 State Management (`MainViewModel`)

`MainViewModel` is the single source for runtime app state and operations.

State exposed:
- `role`: current user role
- `dashboardQuery`: search query used in dashboard filtering
- `reportType` and `reportFilter`: attendance reporting controls
- `attendanceRecords`: live records from DB
- `timetableEntries`: live timetable entries from DB
- `dashboardStats`: derived metrics from attendance+timetable
- `filteredAttendance`: report view data based on report type/filter

Operations:
- Attendance: add/delete
- Timetable: add/update/delete
- Role and dashboard/report filter updates

### 6.3 Data Layer

- `ImsRepository`
  - Delegates all persistence actions to DAOs
  - Keeps ViewModel decoupled from direct DAO usage

- DAOs:
  - `AttendanceDao`
    - Observe all attendance records
    - Insert, delete
  - `TimetableDao`
    - Observe all timetable entries
    - Insert, update, delete

### 6.4 Room Database

`AppDatabase`:
- Entities: `AttendanceRecord`, `TimetableEntry`
- Version: 4
- Migration strategy: `fallbackToDestructiveMigration()`

Important implication:
- Any schema version change without defined migration wipes existing local data.

## 7. Data Model Reference

### 7.1 `AttendanceRecord`

Fields:
- `id: Int` (auto-generated primary key)
- `date: String` (`yyyy-MM-dd` expected by most filters)
- `studentName: String`
- `subject: String`
- `isPresent: Boolean`
- `notes: String`
- `timeSlot: String`

### 7.2 `TimetableEntry`

Fields:
- `id: Int` (auto-generated primary key)
- `dayOfWeek: String` (e.g., Monday)
- `startTime: String` (HH:mm)
- `endTime: String` (HH:mm)
- `subject: String`
- `faculty: String`
- `room: String`

### 7.3 Enums

- `UserRole`: `ADMIN`, `FACULTY`, `STUDENT`
- `ReportType`: `DAILY`, `MONTHLY`, `SUBJECT`

## 8. Screen-by-Screen Functional Documentation

### 8.1 Login Screen

Features:
- User ID and password inputs
- Remember session checkbox
- Static campus news/announcements section
- Login button invokes success callback without backend authentication

Current behavior:
- No real authentication or validation against server/database
- Login is UI-gated only

### 8.2 Dashboard Screen (Role-Based)

Single entry composable delegates to:
- `AdminDashboard`
- `FacultyDashboard`
- `StudentDashboard`

Shared capabilities:
- Search field used to filter visible dashboard/news cards
- Quick-action cards to navigate to Attendance/Timetable
- Settings dialog for language/currency choices (local-only state, not persisted)

Admin focus:
- Administrative controls cards
- Live insights card

Faculty focus:
- Teaching-oriented quick actions
- “Happening now” card

Student focus:
- Degree progress card
- Academic activity feed
- Student services cards

### 8.3 Attendance Screen

The attendance module uses internal sub-views:
- HUB
- CALENDAR
- MARK_SETUP
- MARK_ROSTER
- REPORTS

Role behavior:
- Student is restricted to read-only attendance views (hub/calendar)
- Student cannot access mark/reports setup sections
- Faculty can filter subjects by selected professor
- Admin sees all

Student attendance scope detail:
- Student view currently filters records for a hardcoded profile (`Aarav Mehta`) to simulate self-only visibility in prototype mode

Key features:
1. Attendance Hub
- Subject cards with computed attendance percentage
- Role-aware summaries

2. Subject Calendar
- Monthly calendar with present/absent coloring
- Daily/monthly attendance stats
- Per-date detail records and optional time-slot filtering

3. Mark Attendance Setup
- Select batch, subject, and a timetable-derived date/time slot
- Validates required inputs

4. Mark Attendance Roster
- Stub list of 10 students
- Per-student present/absent toggle and remark
- “Mark all present” switch
- Submits records into Room

5. Reports & CSV Export
- Filters by faculty/subject/date range/student name
- Summaries: total/present/absent
- CSV generated in cache and shared via FileProvider
- Entry point is available to Admin/Faculty roles only

### 8.4 Timetable Screen

Role-specific screens:
- Admin Timetable
- Faculty Schedule
- Student Schedule

Admin Timetable tabs:
1. Weekly Grid
- Visual schedule grid by day/time
- Drag-and-drop or click-to-drop template slot placement
- Conflict checks for overlapping slots
- Workload validations:
  - Faculty weekly limit: 20.0 hours
  - Subject weekly student-load limit: 10.0 hours

2. Create Timetable
- Form for day/time/subject/faculty/room
- Input validation and edit support

3. Faculty Roster
- Aggregates total teaching hours per faculty
- Flags overload conditions

Faculty Schedule:
- Select faculty chip
- Shows today’s classes + all DB entries for selected faculty
- Read-only schedule view (no create/edit controls)

Student Schedule:
- Weekly grid rendering all timetable entries
- Upcoming class card (next class for current day/time)
- Daily progress summary card
- Read-only schedule view (no create/edit controls)

### 8.5 Role Access Matrix

- Admin:
  - Dashboard: admin-focused cards and insights
  - Attendance: hub, calendar, mark setup/roster, reports + CSV export
  - Timetable: weekly grid, create/edit/delete entries, roster/workload checks
- Faculty:
  - Dashboard: faculty-focused cards and insights
  - Attendance: hub, calendar, mark setup/roster, reports + CSV export (subject scope depends on selected faculty)
  - Timetable: faculty schedule view (read-only)
- Student:
  - Dashboard: student-focused cards (mix of dynamic stats and demo/static content)
  - Attendance: hub + subject calendar (read-only)
  - Timetable: student schedule view (read-only)

## 9. Navigation and Role Model

Navigation approach:
- In-app navigation is controlled by local route state in `ImsApp`
- No `NavHost`/navigation graph is currently used for top-level flow

Role switching:
- Current view role can be changed from UI
- Intended for prototype demonstration rather than auth-bound roles

## 10. Theming and Design System

Theme files:
- `Color.kt`: custom palette
- `Type.kt`: typography set (serif-heavy titles, sans-serif body)
- `Theme.kt`: Material 3 light color scheme via `AcademicAtelierTheme`

Design intent:
- Academic dashboard style
- Role-distinct visual cards with semantic color cues

## 11. Security, Data, and Privacy Notes

Current implementation notes:
- Authentication is mocked (no backend validation)
- Sensitive data handling is not production-hardened
- Data is local-only (Room)
- CSV exports are generated in app cache and shared externally

## 12. Component and Utility Notes

Reusable UI components:
- `AtelierTopBar`
- `AtelierBottomNavBar`
- `QuickActionCard`
- `AttendanceCircle`

Utilities embedded in screens:
- Time parsing (`HH:mm`), duration calculations, workload checks
- CSV generation and Android file-sharing flow

## 13. Configuration Highlights

In `app/build.gradle.kts`:
- Java/Kotlin target: 17
- Compose enabled with compiler extension `1.5.14`
- BuildConfig includes a string constant `APP_IDENTIFIER` (a course-related identifier; value omitted here)

Manifest highlights:
- App label: IMS Prototype
- Main launcher: `MainActivity`
- `FileProvider` configured with `@xml/file_paths` cache-path

## 14. Quick Developer Onboarding

If you are new to this codebase:

1. Start at `MainActivity` to understand dependency setup.
2. Read `ImsApp` to see route/role orchestration.
3. Read `MainViewModel` to understand all state and business logic.
4. Read `AttendanceScreen` and `TimetableScreen` for full feature behavior.
5. Review Room entities/DAOs before changing reporting or schedule logic.

## 15. Glossary

- IMS: Institute Management System
- Roster: Student-wise attendance marking list
- Weekly Grid: Time-based schedule matrix
- Destructive Migration: DB schema upgrade strategy that recreates DB
