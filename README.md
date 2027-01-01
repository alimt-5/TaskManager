# TaskManager

TaskManager is an Android app for managing to-do tasks and daily habits in one place. It is written in Kotlin with Jetpack Compose. All data is stored on the device: there is no account, no server and no cloud sync.

## Contents

- [Why this app](#why-this-app)
- [Use cases](#use-cases)
- [Screenshots](#screenshots)
- [Features](#features)
- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Known limitations](#known-limitations)

## Why this app

A to-do list records what has to be done once. A habit tracker records what should be done every day. Keeping them in separate apps means checking two places and never seeing the whole picture of a day. TaskManager puts both behind a single "Today" screen.

| Problem | How the app handles it |
|---|---|
| Not knowing what to do first | The Today screen shows the three top active tasks, ordered by priority and then due date |
| Forgetting a task | An optional reminder notification per task |
| Missing deadlines | Due dates, with overdue tasks highlighted and counted |
| Losing track of a routine | Daily check-ins, current streak and best streak for each habit |
| No sense of progress | Completion rate, weekly chart, 12-week activity map and weekday breakdown |
| Opening the app just to tick something off | Home screen widgets with one-tap check-off |
| Losing data when changing phones | Export and restore through a JSON file |

## Use cases

- **Students:** keep assignments under *Study* with due dates and reminders, and track a daily reading or practice habit.
- **Work:** separate work items from personal ones with categories and priorities.
- **Personal routines:** track habits such as exercise or drinking water and see how consistent they are.
- **Shopping and errands:** use the *Shopping* category as a simple checklist.
- **Offline use:** the app works without an internet connection.

## Screenshots

### Today

<p>
  <img src="screenshots/today_dashboard1.png" width="260" alt="Today screen: greeting and daily summary">
  <img src="screenshots/today_dashboard2.png" width="260" alt="Today screen: focus list and habits">
</p>

### Tasks

<p>
  <img src="screenshots/task_management.png" width="260" alt="Task list with search and filters">
  <img src="screenshots/task_details.png" width="260" alt="Edit task dialog">
</p>

### Habits

<p>
  <img src="screenshots/habit_tracker.png" width="260" alt="Habit tracker">
  <img src="screenshots/habit_details.png" width="260" alt="Edit habit dialog">
</p>

### Insights

<p>
  <img src="screenshots/insights_dashboard.png" width="260" alt="Insights: metrics and weekly activity">
  <img src="screenshots/activity_heatmap.png" width="260" alt="Insights: activity map and best days">
</p>

### Widgets

<p>
  <img src="screenshots/task_widget.png" width="230" alt="Task Focus widget">
  <img src="screenshots/habit_widget.png" width="230" alt="Daily Habits widget">
  <img src="screenshots/weekly_widget.png" width="230" alt="Weekly Momentum widget">
</p>

## Features

The app has five tabs: **Today, Tasks, Habits, Insights** and **Backup**.

### Today
- Greeting and current date.
- Number of tasks completed today and due today, plus a habit progress ring.
- Focus list of up to three active tasks, which can be completed directly.
- Up to four habits with one-tap check-in.

### Tasks
- Create, edit, complete, reopen and delete tasks.
- Category: Personal, Work, Study or Shopping.
- Priority: Low, Medium or High.
- Optional due date and reminder time. A reminder must be in the future and not later than the due date.
- Search by title.
- Filter by status (All, Active, Completed) and by category.
- Sort by Manual, Newest, Due Date or Priority.
- Reorder with up/down arrows (Manual sort with no filter or search).

### Habits
- Create, edit and delete habits with a name, description and color.
- Check in or undo a check-in for any of the last seven days.
- Current streak, best streak and total check-ins per habit.
- Per-habit view of the last 28 days.

### Insights
- Task completion rate, and completed, active and overdue counts.
- Weekly habit consistency (check-ins divided by habits × 7).
- Chart of tasks and check-ins over the last seven days.
- Activity map and weekday breakdown for the last 12 weeks.
- Distribution of tasks by category and priority.
- The highest current streak and best streak among all habits.

### Widgets

| Widget | Shows | Actions |
|---|---|---|
| Task Focus | Active tasks and overall progress | Complete a task |
| Daily Habits | Today's habits and streaks | Check in or undo |
| Weekly Momentum | Activity over recent days | Opens the app |

### Reminders
Reminders are scheduled with WorkManager, one job per task. The job is replaced when the task is edited and cancelled when the task is completed or deleted. On Android 13 and later the app asks for notification permission.

### Backup and restore
- Export tasks, habits and check-in history to a versioned JSON file.
- Restore validates the file format and version, asks for confirmation, then **replaces** all current data in a single database transaction.
- Reminders are rescheduled and widgets refreshed after a restore.
- Backup files are **not encrypted**.

## Architecture

The project is a single Gradle module organised in layers, with MVVM in the presentation layer.

```mermaid
flowchart TD
    UI[Compose screens] --> VM[ViewModels]
    VM --> UC[Use cases]
    UC --> RI[Repository interfaces]
    IMPL[Repository implementations] -. implement .-> RI
    IMPL --> DAO[Room DAOs]
    DAO --> DB[(SQLite database)]
    UC --> RS[ReminderScheduler]
    RS -. implemented by .-> WM[WorkManager]
    W[Glance widgets] --> DAO
    VM --> BM[Backup manager]
    BM --> DAO
```

| Layer | Responsibility |
|---|---|
| Presentation | Compose UI, ViewModels and UI state |
| Domain | Models, use cases and interfaces for repositories, reminders and widget updates |
| Data | Room, repository implementations, reminders, backup and widgets |
| Core | Hilt modules |

Two parts deliberately take a shortcut past the domain layer: the widgets and the backup manager access the Room DAOs directly.

### Data flow
1. A screen sends a user action to its ViewModel.
2. The ViewModel calls a use case, which works through a repository interface.
3. The repository writes to Room.
4. Room emits the new data as a Kotlin `Flow`.
5. The ViewModel exposes it to Compose, and the UI updates.
6. The ViewModel asks the widgets to refresh.

### Database
Room database, schema version 3, with migrations from versions 1 and 2.

| Table | Content |
|---|---|
| `tasks` | Title, status, category, priority, dates, reminder and manual order |
| `habits` | Name, description, color and creation date |
| `habit_completions` | One row per habit per day |

### Project structure

```text
app/src/main/java/com/example/taskmanager/
├── core/di/              Hilt modules
├── tasks/                Tasks and habits
│   ├── data/             backup, local, mapper, reminder, repository, widget
│   ├── domain/           model, repository, usecases
│   └── presentation/     component, screen, state, viewmodel
├── ui/theme/             Material 3 theme
├── MainActivity.kt
├── TaskManagerApp.kt     Bottom navigation
└── TaskManagerApplication.kt
```

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose, Material 3 (dynamic color on Android 12+) |
| Dependency injection | Hilt |
| Persistence | Room |
| Async | Coroutines and Flow |
| Background work | WorkManager |
| Widgets | Jetpack Glance |
| Build | Gradle Kotlin DSL, version catalog, KSP |

## Getting started

**Requirements:** a recent Android Studio that supports Android Gradle Plugin 9.4, the Android SDK, and a device or emulator running Android 9 (API 28) or later.

1. Clone or download this repository.
2. Open it in Android Studio and let Gradle sync.
3. Run the `app` configuration, or build from the terminal:

```bash
./gradlew assembleDebug        # macOS / Linux
.\gradlew.bat assembleDebug    # Windows
```

The Gradle wrapper downloads from a mirror (`maven.myket.ir`). If it is unreachable for you, change `distributionUrl` in `gradle/wrapper/gradle-wrapper.properties` to the official Gradle URL.

## Known limitations

- Editing a habit can erase its check-in history, because the habit is saved with a `REPLACE` insert that triggers the cascading delete.
- Reminders may arrive late, since WorkManager does not guarantee exact timing.
- Widgets refresh when data changes, not automatically at midnight.
- Habits are daily only; there are no custom schedules or recurring tasks.
- Categories are fixed.
- The interface is English only and left-to-right.
- There are no meaningful automated tests yet.
