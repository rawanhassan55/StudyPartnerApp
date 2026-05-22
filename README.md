# Study Partner — Session Timer App

**Study Partner** is a native Android application built for students and self-learners who want structured, measurable study time—not just a clock on the home screen. It pairs a **reliable background session timer** with **subject-based organization**, local session history, and task tracking so every focused block of work is tied to what you were actually studying.

The app is engineered with **Kotlin**, **Jetpack Compose**, **MVVM**, **Room**, and a **foreground service** timer core—designed to stay accurate, visible, and accountable while the user switches apps or locks the device.

---

## Why This App Exists

Most timer apps treat every session the same: start, stop, done. Real studying is organized by **subject**, **goals**, and **continuity**—you pause, resume, reconsider, and need proof of what you accomplished.

Study Partner addresses three practical gaps:

| Gap | How Study Partner responds |
|-----|----------------------------|
| Timers die in the background | A **foreground service** keeps the session alive with a persistent notification |
| Time isn’t tied to context | Every session is **linked to a subject** before meaningful tracking begins |
| Progress is hard to review | **Room-backed history** stores duration, date, and subject for later review and deletion |

The result is a small but complete productivity surface: plan (subjects & tasks), execute (timer), and reflect (session history)—without accounts, servers, or friction.

---

## Key Features

| Feature | Description |
|---------|-------------|
| **Timer lifecycle** | Full **Start → Stop → Resume → Cancel → Finish** flow with distinct behavior at each step |
| **Foreground service persistence** | Timer continues while the app is backgrounded; system is less likely to kill an active study session |
| **Live notification updates** | Ongoing notification reflects elapsed time during an active session |
| **Subject selection** | User selects which subject a session belongs to; validation blocks starting without context |
| **Session saving** | **Finish** persists duration, timestamp, and subject to local storage when rules are met |
| **Minimum duration rule** | Sessions under 36 seconds are rejected with clear feedback—reduces accidental taps |
| **Session history** | View and delete past sessions from the session screen and dashboard-adjacent flows |
| **Subject & task management** | Create subjects (goal hours, colors), tasks (due date, priority), and mark completion |
| **Dashboard overview** | Subject count, studied hours, goals, upcoming tasks, and recent sessions at a glance |
| **Snackbar feedback** | Consistent user feedback for saves, deletes, validation, and errors |
| **MVVM + reactive UI** | ViewModels expose state via **StateFlow**; Compose collects lifecycle-aware |

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | **Kotlin** |
| UI | **Jetpack Compose**, Material 3 |
| Architecture | **MVVM** (screen ViewModels, event-driven updates) |
| Async | **Kotlin Coroutines**, **StateFlow**, `SharingStarted.WhileSubscribed` |
| Persistence | **Room** (subjects, tasks, sessions) |
| DI | **Hilt** |
| Navigation | **Compose Destinations** (type-safe routes & nav args) |
| Background | **Foreground Service** + notification channel |
| Build | Gradle Kotlin DSL, Compose BOM, KSP |

**Minimum SDK:** 26 · **Target:** modern Android with notification permission flow on API 33+

---

## Architecture Overview

Study Partner separates **what the user sees** (Compose + ViewModel), **what runs in the background** (timer service), and **what survives restarts** (Room). The timer is intentionally **not** owned by the ViewModel alone—the service holds elapsed time and notification responsibility while the UI observes it through binding.

### Layer responsibilities

| Layer | Responsibility |
|-------|----------------|
| **UI (Compose)** | Screens, dialogs, lists; dispatches sealed **events**; collects **StateFlow** with `collectAsStateWithLifecycle()` |
| **ViewModel** | Screen state, validation, repository orchestration, snackbar events |
| **Repository** | Abstraction over Room DAOs; filtering/sorting (e.g. upcoming vs completed tasks) |
| **Foreground Service** | Coroutine-based tick loop, timer state machine, notification updates, exposed timer **StateFlows** |
| **Room** | Local source of truth for subjects, tasks, and saved sessions |

### Data flow (session timer)

```text
┌──────────────────────────────────────────────────────────────────┐
│                         Compose UI Layer                          │
│   SessionScreen  ──events──▶  SessionViewModel                    │
│        ▲                           │                              │
│        │ collect StateFlow         │ insertSession / subjects     │
│        │                           ▼                              │
│   bindService ◀────────────────  Repository ──────▶  Room DAOs    │
└────────┬─────────────────────────────────────────────────────────┘
         │ observe hours / minutes / seconds / TimerState
         ▼
┌──────────────────────────────────────────────────────────────────┐
│              StudySessionTimerService (Foreground)                │
│   onStartCommand(actions) ──▶ start / stop / cancel timer        │
│   Coroutine loop ──▶ update StateFlow + Notification             │
└──────────────────────────────────────────────────────────────────┘
         ▲
         │ startForegroundService(intent action)
         │
   ServiceHelper ── triggered from UI on Start / Stop / Cancel / Finish
```

### Screen map

| Screen | Primary role |
|--------|----------------|
| **Dashboard** | Hub: metrics, subjects, tasks, recent sessions, entry to live timer |
| **Subject** | Per-subject progress, tasks, sessions, subject CRUD |
| **Task** | Create/edit task with validation and subject picker |
| **Session** | Live timer, subject binding, history list, service connection |

---

## Timer Flow (Core Product Behavior)

Understanding the timer state machine is essential to how Study Partner behaves in production-like conditions.

| User action | System behavior |
|-------------|-----------------|
| **Start** | Fires foreground service start intent → `startForeground()` + coroutine timer loop → state **STARTED** |
| **Stop** | Cancels tick job, preserves **elapsed duration** → state **STOPPED** (resume-ready) |
| **Resume** | Same as start from **STOPPED**; continues from accumulated time → **STARTED** |
| **Cancel** | Stops timer, **resets duration to zero**, tears down foreground service and notification → **IDLE** |
| **Finish** | Reads elapsed seconds; if valid (≥ 36s) and subject set, **saves Session to Room**; may then cancel service to reset UI |

```text
                    ┌─────────┐
         Cancel      │  IDLE   │◀────────────────────────────┐
        ┌────────────▶│         │                             │
        │             └────┬────┘                             │
        │                  │ Start                            │
        │                  ▼                                  │
        │             ┌─────────┐     Stop      ┌──────────┐  │
        │             │ STARTED │──────────────▶│ STOPPED  │  │
        │             └────┬────┘               └────┬─────┘  │
        │                  │                         │        │
        │                  │ Stop                    │ Resume │
        │                  └────────────▶ STOPPED ◀───┘        │
        │                                      │               │
        │                                      │ Finish (ok)   │
        │                                      ▼               │
        │                                 Save to Room         │
        └────────────────────────────────────────────────────────┘
```

**Cancel** and **Finish** (after a successful save) both end the foreground lifecycle; **Stop** is intentionally non-destructive so pausing mid-session feels natural.

---

## Challenges & Solutions

| Challenge | Impact | Approach taken |
|-----------|--------|----------------|
| **Service lifecycle complexity** | Start/stop/cancel paths must not leak notifications or leave a zombie FGS | Explicit action constants; `stopForeground(STOP_FOREGROUND_REMOVE)` + `stopSelf()` on cancel; `START_STICKY` for recovery policy |
| **Timer accuracy** | Fixed `delay(1000)` loops drift over long sessions | Coroutine loop on main immediate dispatcher; tick drives UI StateFlow updates (wall-clock anchoring is a natural next step) |
| **Binding timing** | `onServiceConnected` is async; UI must not assume instant access | Session route binds in `DisposableEffect`; UI renders after service reference is available |
| **UI ↔ service synchronization** | Subject id must align between picker and saved session | ViewModel owns subject selection; service stores `subjectId` for continuity; effects sync on subject list load |
| **Finish vs save ordering** | Cancel must not race ahead of database insert | Finish triggers ViewModel save; cancel intent issued when duration threshold satisfied |
| **Notification permission (API 33+)** | FGS without visible notification fails user expectations | Runtime permission requested from main entry activity |

These are the kinds of tradeoffs Android product engineers navigate on any feature that combines **UI**, **FGS**, and **local DB** in one flow.

---

## Folder Structure

```text
StudyPartner/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/studypartner/
│   │   │   ├── MainActivity.kt
│   │   │   ├── StudyPartnerApp.kt
│   │   │   ├── data/
│   │   │   │   ├── local/              # Room DB, DAOs, converters
│   │   │   │   └── repository/         # Repository implementations
│   │   │   ├── di/                     # Hilt modules
│   │   │   ├── domain/
│   │   │   │   ├── model/              # Subject, Task, Session
│   │   │   │   └── repository/         # Contracts
│   │   │   ├── presentation/
│   │   │   │   ├── components/         # Shared Compose UI
│   │   │   │   ├── theme/              # Material 3, typography
│   │   │   │   └── ui/
│   │   │   │       ├── dashboard/
│   │   │   │       ├── subject/
│   │   │   │       ├── task/
│   │   │   │       └── session/        # Timer screen, ViewModel, Service
│   │   │   └── util/                   # Constants, helpers, Priority
│   │   ├── res/                        # Themes, drawables, strings
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Future Improvements

| Area | Direction |
|------|-----------|
| **Process death persistence** | Persist elapsed time and timer state (DataStore) so OEM kills do not silently reset long sessions |
| **Timer engine accuracy** | Anchor ticks to `SystemClock.elapsedRealtime()` instead of cumulative `delay` drift |
| **WorkManager evaluation** | Document why FGS remains correct for live timers vs deferrable background work |
| **Controller abstraction** | Introduce a narrow timer interface between UI and service for testability without changing product behavior |
| **Unit & instrumentation tests** | Test timer state machine, bind/unbind lifecycle, and minimum-duration validation |
| **Session history scale** | Paginate or SQL-limit history queries on the session screen |
| **Play policy hardening** | Complete `specialUse` FGS declaration and store listing data safety form |

---

## Author

**Rawan Hassan **  
Android Developer

[LinkedIn](https://www.linkedin.com/in/rawannhassan)

---