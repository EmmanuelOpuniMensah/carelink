# CareLink

An Android welfare check-in app that helps council staff coordinate welfare visits for vulnerable residents, from the first request through to a safeguarding review.

Built in **Kotlin** with **Jetpack Compose** and a local **SQLite** database for the CSY2091 Mobile Application Development module at the University of Northampton.

<!-- Add 2–4 screenshots here, e.g. login, coordinator and worker screens:
![Login screen](screenshots/login.png)
-->

## The problem

Welfare visits involve several people: someone raises a concern, someone assigns a visit, a worker carries it out and someone checks the outcome. Done on paper or over the phone, it is hard to see what has happened, who did it and whether anything was missed. CareLink puts the whole process in one app, with every step recorded.

## How it works

A welfare request moves through five roles:

| Role | What they do |
|---|---|
| **Resident** | Submits a request (or saves it as a draft) and tracks its progress |
| **Coordinator** | Reviews requests and assigns them to a support worker with a priority and deadline |
| **Support Worker** | Carries out the visit and records the outcome |
| **Safeguarding Reviewer** | Verifies the visit or escalates it if there is a concern |
| **Admin** | Creates staff accounts and views the audit trail |

Each role only sees the data relevant to their job. For example, a worker only sees visits assigned to them.

## Features

**Security and accountability**
- **Role-based access:** each role has its own screen and can only see its own data
- **Audit trail:** every key action is recorded with who did it and when
- **Password hashing:** passwords are hashed with SHA-256 before they are stored, never saved as plain text
- **Session persistence:** users stay signed in between app launches (SharedPreferences)

**Workflow**
- **Mandatory notes:** workers cannot complete a visit without writing outcome notes
- **Structured escalation:** reviewers choose from five set reasons, keeping records consistent
- **Deadline countdown:** "Due in X days", "Due today" or "Overdue by X days" on each visit
- **Overdue highlighting and priority sorting:** urgent visits stand out at the top
- **Status timeline:** progress dots on each request card
- **Filter grid and summary cards:** quick filtering and counts by status

## Built with

| | |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Navigation | Jetpack Navigation Compose |
| Database | SQLite (`SQLiteOpenHelper`) |
| Session | SharedPreferences |

## Project structure

```
app/src/main/java/com/example/as4/
├── MainActivity.kt      Entry point: checks for a saved session and loads the navigation
├── NavGraph.kt          Routes and role-based navigation
├── DBHelper.kt          SQLite database: users, requests and audit log (CRUD)
├── PrefsHelper.kt       Login session (SharedPreferences)
├── LoginScreen.kt / RegisterScreen.kt
├── ResidentScreen.kt / CoordinatorScreen.kt / WorkerScreen.kt
├── ReviewerScreen.kt / AdminScreen.kt
└── Userclass.kt / WelfareRequest.kt / AuditLog.kt   Data classes
```

The database has three tables: `tblUsers`, `tblRequests` and `tblAudit`.

## Testing

30 manual test cases covered login, registration, request submission, assignment, visit completion, verification and escalation. All 30 passed.

## Running the app

1. Clone the repository and open it in **Android Studio**.
2. Let Gradle sync, then run it on an emulator or Android device.
3. Register a Resident account, or sign in as an Admin to create staff accounts.

If you change the database schema, uninstall the app first so the database is recreated.

## What I would improve next

- **Stronger password storage:** move from SHA-256 to a salted, slow hashing algorithm such as bcrypt or Argon2
- **Cloud database (e.g. Firebase)** so staff on different devices see the same data in real time
- **Push notifications** when a visit is assigned
- **Date picker** for deadlines instead of typing dd/MM/yyyy
- **Search** on the coordinator screen
- **Admin analytics:** open requests, average time to resolve and escalation rates

## Author

**Emmanuel Opuni Mensah**, BSc (Hons) Cyber Security, University of Northampton
