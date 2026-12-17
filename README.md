# IMS Timetable & Attendance App

An Android application (Kotlin, Jetpack Compose, Room) that prototypes the **timetable** and **attendance** modules of an Institute Management System (IMS), with role-based views for Admin, Faculty and Student.

Built by a two-person team (**Team Dhokla Lassi**) for the *Design and Analysis of Software Systems* course, IIIT Hyderabad, Spring 2026. The repository contains both the software-design/UI-UX work (UML report, Figma wireframes and high-fidelity UI) and the Android implementation derived from it.

**Team Dhokla Lassi**

- Jainam Modi
- Kartik Gupta

> **Scope note:** this is a self-contained academic prototype. It is **not** connected to the official IIIT Hyderabad IMS, has no backend, no cloud sync and no real authentication.

---

## Table of contents

1. [Problem statement and motivation](#problem-statement-and-motivation)
2. [Implemented features](#implemented-features)
3. [Screens and navigation](#screens-and-navigation)
4. [Software architecture](#software-architecture)
5. [Timetable management](#timetable-management)
6. [Attendance management](#attendance-management)
7. [Data models and persistence](#data-models-and-persistence)
8. [UI/UX design process](#uiux-design-process)
9. [Technology stack](#technology-stack)
10. [Repository structure](#repository-structure)
11. [Prerequisites, build and run](#prerequisites-build-and-run)
12. [Example usage](#example-usage)
13. [Software engineering concepts demonstrated](#software-engineering-concepts-demonstrated)
14. [Known limitations](#known-limitations)
15. [Team and academic context](#team-and-academic-context)

---

## Problem statement and motivation

Institutes typically schedule classes and track attendance in separate tools or spreadsheets. Schedulers need to avoid overloading faculty, faculty need a fast way to mark and report attendance, and students want to see their schedule and attendance standing without manual counting.

This project explores a single mobile app covering those workflows for three kinds of users:

| Role | Intended use |
|---|---|
| **Admin** | Build and edit the weekly timetable, check workloads, view/mark attendance, export reports |
| **Faculty** | View their schedule, mark attendance for a class, filter and export attendance reports |
| **Student** | View the timetable and a read-only attendance summary/calendar |

## Implemented features

Verified against the source in `code/`:

- Login screen (UI only; see [limitations](#known-limitations)).
- Role-based dashboards (Admin / Faculty / Student) with search, quick-action cards and a local-only settings dialog.
- **Timetable**: weekly grid; create, edit and delete slots (Admin); drag/long-press placement from a template tray; overlap checking; weekly workload limits; faculty workload roster; read-only Faculty and Student schedules (including a "next class" card for students).
- **Attendance**: per-subject attendance hub with computed percentages; monthly calendar with present/absent colouring; mark-attendance flow (batch → subject → date/slot → roster with per-student toggle and remark, "mark all present"); reports filtered by faculty, subject, date range and student, with totals; **CSV export** shared through Android `FileProvider`.
- Local persistence with **Room (SQLite)**, observed reactively via Kotlin `Flow`/`StateFlow`.
- Role switching from the UI to demonstrate the three views.

## Screens and navigation

The app is a single `Activity` (`MainActivity`) hosting Compose UI. There are **4 top-level destinations**:

| Destination | Reached via | Variants / internal views |
|---|---|---|
| Login | App start | — |
| Dashboard ("Home") | Bottom nav | Admin, Faculty, Student variants |
| Timetable | Bottom nav / dashboard card | Admin: Weekly Grid, Create Timetable, Faculty Roster. Faculty: schedule. Student: schedule |
| Attendance | Bottom nav / dashboard card | Hub, Calendar, Mark Setup, Mark Roster, Reports (Student sees only Hub and Calendar) |

Navigation is a **local route string** held in `ImsApp` (`login`, `dashboard`, `timetable`, `attendance`) with a 3-item bottom bar (Home, Timetable, Attendance). Although `navigation-compose` is declared as a dependency, no `NavHost` is used. Attendance and Timetable manage their internal sub-views with local state enums.

```mermaid
flowchart LR
    Login -->|any input, no auth| Home
    Home <--> Timetable
    Home <--> Attendance
    Timetable <--> Attendance
    subgraph Timetable
      direction TB
      TA[Admin: Grid / Create / Roster]
      TF[Faculty: schedule]
      TS[Student: schedule]
    end
    subgraph Attendance
      direction TB
      AH[Hub] --> AC[Calendar]
      AH --> MS[Mark setup] --> MR[Mark roster]
      AH --> RP[Reports + CSV]
    end
```

## Software architecture

A single-module app with a layered, ViewModel + Repository structure (MVVM-style, using Jetpack `ViewModel`):

```mermaid
flowchart TD
    UI["Compose UI<br/>ImsApp · screens · components"] -- events --> VM["MainViewModel<br/>StateFlows + business filtering"]
    VM -- suspend calls --> Repo[ImsRepository]
    Repo --> DAO["AttendanceDao · TimetableDao"]
    DAO --> DB[("Room / SQLite<br/>ims_local_db")]
    DB -- Flow --> DAO --> Repo --> VM
    VM -- StateFlow, collectAsStateWithLifecycle --> UI
```

- **UI layer** – Compose screens in `ui/screens`, reusable pieces in `ui/components`, Material 3 theme ("Academic Atelier") in `ui/theme`.
- **State layer** – one `MainViewModel` (created via `MainViewModelFactory`) exposing `role`, `dashboardQuery`, `reportType`/`reportFilter`, `attendanceRecords`, `timetableEntries`, `dashboardStats` and `filteredAttendance`. Derived state uses `combine`; streams are shared with `stateIn(WhileSubscribed(5s))`.
- **Data layer** – `ImsRepository` delegates to two Room DAOs; `AppDatabase` is a singleton.
- Screen-local UI state (form fields, selected tab, calendar month, etc.) is held with `remember`/`mutableStateOf` inside the composables.
- Dependencies are wired manually in `MainActivity` (no DI framework).

## Timetable management

- A `TimetableEntry` is a slot: day, start/end (`HH:mm`), subject, faculty, room.
- **Validation on create/edit** (`TimetableScreen.kt`): subject and faculty required; times must parse as `HH:mm`; start must precede end.
- **Workload rules** (`validateWorkloadLimits`): a slot is rejected if it would push a faculty member above **20 h/week** or a subject above **10 h/week** of student load. Errors are shown as inline messages/banners.
- **Overlap checking** is applied when placing slots on the weekly grid; the grid also flags faculty/subject limit violations.
- **Faculty Roster** tab sums weekly hours per faculty and flags overload.
- Faculty and Student roles get read-only schedule views; Students additionally see the next upcoming class for the current day/time.

## Attendance management

- An `AttendanceRecord` stores date (`yyyy-MM-dd`), student name, subject, present flag, notes and time slot.
- **Percentage logic**: `present × 100 / total` using integer division, returning 0 when there are no records. It is computed per subject (hub), per day/month (calendar) and overall (dashboard stats).
- **Marking flow**: choose batch and subject, pick a date/slot (derived from timetable entries), then toggle each student present/absent with optional remark. Setup validates that batch, subject and a well-formed date are chosen. The roster is a built-in list of 10 sample students, not a real class list.
- **Reports**: the ViewModel supports Daily / Monthly / Subject filters; the report screen additionally filters by faculty, subject, date range and student name, shows total/present/absent counts, and exports CSV to the app cache, shared via `FileProvider` (Admin/Faculty only).
- Students see a read-only view limited to a fixed demo profile.

## Data models and persistence

| Entity (Room table) | Fields |
|---|---|
| `AttendanceRecord` (`attendance_records`) | `id` (auto PK), `date`, `studentName`, `subject`, `isPresent`, `notes`, `timeSlot` |
| `TimetableEntry` (`timetable_entries`) | `id` (auto PK), `dayOfWeek`, `startTime`, `endTime`, `subject`, `faculty`, `room` |

Enums: `UserRole` (`ADMIN`, `FACULTY`, `STUDENT`), `ReportType` (`DAILY`, `MONTHLY`, `SUBJECT`).

Data is stored locally in a Room database named `ims_local_db` (schema version 4, `exportSchema = false`, `fallbackToDestructiveMigration()` — **a schema change wipes existing data**). Dates, times and days are stored as strings. Dashboard settings (language/currency dialog) and role are in-memory only and not persisted.

## UI/UX design process

The design work preceded the implementation and is kept in the repository and on Figma:

| Artifact | Location |
|---|---|
| Task 1 — UML class diagram, sequence/state diagrams, responsibilities table, coupling/cohesion analysis for the full IMS | [`A3-Task1.pdf`](A3-Task1.pdf) |
| Task 2 — UI/UX prototyping report: design inspirations (Google Classroom, Google/Notion Calendar, Workday, Zoho People), usability principles applied, design-vs-implementation comparison figures | [`A3_Task2.pdf`](A3_Task2.pdf) |
| Low-fidelity wireframes (Figma) | [Wireframes](https://www.figma.com/design/aSIPm1HopYcU0wzDWnY1gY/Task2-wireframe?node-id=39-3808&t=wGwosjCguAW3iB6o-1) (the Task 2 report cites an alternate link to the same file: [link](https://www.figma.com/design/aSIPm1HopYcU0wzDWnY1gY/Untitled?node-id=39-3808&t=QzvHvWla0iqElXZs-1)) |
| High-fidelity UI (Figma) | [High-fidelity UI](https://www.figma.com/design/xvG0cjpERY5AQb7fX2ZHvw/Task2-UI?node-id=0-1&t=YLnabRQNJgV6ZfMe-1) |

Per the reports, the design chose a persistent three-icon bottom bar (Dashboard, Timetable, Attendance), role-dependent dashboard tiles, an X/Y calendar-style timetable grid with a drag-and-drop tray, read-only colour-coded views for Faculty/Student, and segmented Daily/Monthly/Subject attendance filters. Usability principles applied include consistency, error handling (workload-limit warnings) and reducing short-term memory load (pre-computed attendance percentages, pinned batch/date in the roster).

**Design vs. implementation.** The Task 1 UML covers a much larger IMS (admissions, exams, payroll, finance, messaging, …). The Android app implements only the **Dashboard, Timetable and Attendance** modules plus a login screen. The Figma files and PDFs are design artifacts — they are **not** screenshots of the running app, and not every designed screen or feature is implemented. No screenshots of the running app are currently included in this repository.

## Technology stack

| Area | Technology (from `build.gradle.kts`) |
|---|---|
| Language | Kotlin 1.9.24, JVM target 17 |
| UI | Jetpack Compose (BOM 2024.06.00, compiler ext. 1.5.14), Material 3 |
| State | `ViewModel`, Kotlin `StateFlow`/`Flow`, `lifecycle-runtime-compose` |
| Persistence | Room 2.6.1 (KSP `1.9.24-1.0.20`) |
| Build | Gradle Kotlin DSL, Android Gradle Plugin 8.5.2 |
| SDK | `minSdk 24`, `targetSdk 34`, `compileSdk 34` |
| Other | AndroidX `FileProvider` for CSV sharing |

## Repository structure

```text
.
├── README.md
├── A3-Task1.pdf                 # UML / system design report
├── A3_Task2.pdf                 # UI/UX prototyping report
└── code/                        # Android Studio project (Gradle root)
    ├── build.gradle.kts, settings.gradle.kts, gradle.properties
    ├── README.md                # Developer-oriented code notes
    └── app/src/main/
        ├── AndroidManifest.xml
        ├── res/                 # themes, strings, colours, FileProvider paths
        └── java/com/example/imsprototype/
            ├── MainActivity.kt
            ├── data/            # AppDatabase, Dao, Entities, ImsRepository
            └── ui/
                ├── ImsApp.kt, MainViewModel.kt
                ├── components/  # TopBar, BottomNavBar, QuickActionCard, AttendanceCircle
                ├── screens/     # Login, Dashboard, Timetable, Attendance
                └── theme/
```

## Prerequisites, build and run

**Prerequisites:** Android Studio (recent stable), JDK 17, Android SDK Platform 34.

The repository does not include the Gradle wrapper (`gradlew`, `gradle/wrapper/` are git-ignored), so build through Android Studio, which provides Gradle:

1. Open the `code/` folder in Android Studio and let Gradle sync finish.
2. Select an emulator (Device Manager → create a device running API 24+) or connect a physical device with USB debugging enabled.
3. Run the `app` configuration. `MainActivity` is the launcher activity.

A command-line build requires a locally installed Gradle (e.g. `gradle assembleDebug` inside `code/`). Builds and on-device runs were not re-verified as part of this documentation update.

## Example usage

1. Launch the app and tap the login button (credentials are not checked).
2. Use **Current View** at the top to switch to **Admin**.
3. **Timetable → Create Timetable**: add, e.g., Monday 09:00–10:00, a subject, faculty and room. Try exceeding 20 h for one faculty to see the workload error.
4. **Attendance → Mark**: choose batch, subject and one of the date/slots derived from the timetable, then mark students and submit.
5. Open the attendance **Hub/Calendar** to see per-subject percentages, or **Reports** to filter and export a CSV.
6. Switch to **Student** to see the read-only schedule and attendance views.

## Software engineering concepts demonstrated

- Requirements-to-design flow: UML modelling → wireframes → high-fidelity UI → implementation.
- Separation of concerns and layering (UI / ViewModel / repository / DAO).
- Unidirectional, reactive data flow with `Flow`/`StateFlow`.
- Role-based access control at the UI level.
- Domain-rule validation (time format, overlap, workload limits) and user-facing error messages.
- Usability heuristics (Shneiderman's principles) and reuse of familiar interaction patterns.
- Local persistence with an ORM and a repository abstraction.

## Known limitations

Observed from the code:

- **Authentication is mocked**: the login button proceeds without validating credentials; role is switchable by anyone.
- No backend, cloud sync, or integration with the official IIIT-H IMS; data is local to the device.
- Several parts of the UI use hard-coded demo content: the 10-student roster, the Student view's fixed profile, some dashboard cards/news, and faculty data in parts of the timetable screens. There is no student/course/batch management.
- Student attendance isn't tied to a real logged-in user.
- Destructive Room migration: bumping the schema version erases data. Dates/times are strings, so validity relies on UI checks.
- `ViewModel.addAttendance` and the timetable add/update paths perform no validation themselves; checks live in the composables.
- `navigation-compose` is declared but unused; no `NavHost`, so there is no back-stack/deep-link handling.
- Business logic is embedded in large screen files (`AttendanceScreen.kt`, `TimetableScreen.kt`, each >1,300 lines).
- No unit or UI tests exist in the repository (test dependencies are declared only); release builds have minification disabled.
- Settings dialog (language/currency) is not persisted.

## Team and academic context
Developed for *Design and Analysis of Software Systems* (Spring 2026), IIIT Hyderabad. Third-party libraries are the AndroidX/Jetpack, Material and Kotlin components listed above. Design inspirations (Google Classroom, Google/Notion Calendar, Workday, Zoho People, Apple Control Center) are credited in `A3_Task2.pdf`; the project is not affiliated with any of them.
