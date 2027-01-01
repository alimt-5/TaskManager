# TaskManager

### A Modern Productivity & Habit Tracking Application for Android

TaskManager is a modern Android productivity application designed to help users organize their daily activities, manage tasks, build consistent habits, and understand their productivity through meaningful statistics and visual analytics.

Built with **Kotlin and Jetpack Compose**, the application follows Clean Architecture and MVVM principles to provide a maintainable, scalable, and reliable foundation for everyday productivity management.

TaskManager brings task management, habit tracking, reminders, productivity analytics, and Android home screen widgets together in one application.

---

## 📱 Screenshots

TaskManager features a modern interface designed around clarity, usability, and efficient task management.


### Today Dashboard

<p align="center">
  <img src="screenshots/today_dashboard1.png" width="280" alt="Today Dashboard"/>
  <img src="screenshots/today_dashboard2.png" width="280" alt="Today Dashboard"/>
</p>

The main dashboard provides an overview of daily activities, upcoming tasks, habit progress, and productivity status.

### Task Management

<p align="center">
  <img src="screenshots/task_management.png" width="280" alt="Task Management"/>
  <img src="screenshots/task_details.png" width="280" alt="Task Details"/>
</p>

Organize daily responsibilities, manage priorities, track deadlines, and monitor task completion.

### Habit Tracking

<p align="center">
  <img src="screenshots/habit_tracker.png" width="280" alt="Habit Tracker"/>
  <img src="screenshots/habit_details.png" width="280" alt="Habit Details"/>
</p>

Build positive routines, record daily progress, and maintain consistency through streak tracking and habit history.

### Productivity Analytics

<p align="center">
  <img src="screenshots/insights_dashboard.png" width="280" alt="Insights Dashboard"/>
  <img src="screenshots/activity_heatmap.png" width="280" alt="Activity Heatmap"/>
</p>

Understand productivity patterns through statistics, weekly charts, activity history, and completion rates.

### Android Home Screen Widgets

<p align="center">
  <img src="screenshots/task_widget.png" width="250" alt="Task Focus Widget"/>
  <img src="screenshots/habit_widget.png" width="250" alt="Daily Habits Widget"/>
  <img src="screenshots/weekly_widget.png" width="250" alt="Weekly Momentum Widget"/>
</p>

Access important productivity information directly from the Android home screen.

---

## 🎯 Problems This Application Solves

Managing daily responsibilities and maintaining productive habits can become difficult when information is scattered across different applications or stored without a clear structure.

TaskManager addresses several common productivity challenges:

| Problem | Solution |
|---|---|
| Forgetting daily responsibilities | Task management and reminders |
| Difficulty prioritizing activities | Priority levels and task sorting |
| Missing important deadlines | Due dates and deadline indicators |
| Inconsistent daily routines | Habit tracking and streak monitoring |
| Lack of productivity awareness | Statistics and visual analytics |
| Difficulty identifying productivity patterns | Weekly reports and activity heatmaps |
| Repeatedly opening the application to check tasks | Interactive Android widgets |
| Losing personal productivity data | Backup and restore functionality |

The main goal is to provide users with a centralized environment where they can plan, execute, track, and evaluate their daily activities.

---

## ✨ Features

### 1. Task Management

A comprehensive task management system for organizing everyday activities.

- Create, edit, and delete tasks.
- Mark tasks as completed or restore them to active status.
- Organize tasks using categories.
- Assign priority levels:
    - Low
    - Medium
    - High
- Set due dates and deadlines.
- Schedule task reminders.
- Filter tasks by completion status and category.
- Sort tasks by creation date, priority, and due date.
- Manually reorder tasks.
- Search through existing tasks.
- Persist task information locally using Room Database.

### 2. Habit Tracker

A dedicated system for building and maintaining positive daily routines.

- Create, edit, and delete habits.
- Track daily habit completion.
- Record individual habit check-ins.
- View weekly completion history.
- Calculate current streaks.
- Calculate best streaks.
- Track total completed habit sessions.
- Visualize habit consistency.
- Review individual habit performance.
- Maintain historical habit records.

Habit tracking helps users understand their consistency and identify routines that need more attention.

### 3. Productivity Analytics

A visual analytics system that transforms daily activity data into meaningful productivity insights.

Available analytics include:

- Total completed tasks.
- Active and pending tasks.
- Task completion rate.
- Weekly productivity statistics.
- Daily task and habit activity.
- Habit consistency metrics.
- Current and best streak comparisons.
- Task priority distribution.
- Task category distribution.
- Activity heatmap.
- Weekly productivity trends.

The analytics section helps users evaluate their progress instead of relying only on subjective impressions.

### 4. Android Home Screen Widgets

TaskManager provides multiple home screen widgets using Jetpack Glance.

**Task Focus Widget**
- Displays active tasks.
- Shows task progress.
- Supports quick task completion.
- Allows restoring completed tasks.

**Daily Habits Widget**
- Displays daily habits.
- Shows habit streak information.
- Supports daily check-ins.
- Allows reversing a check-in.

**Weekly Momentum Widget**
- Displays weekly productivity activity.
- Provides a compact visual overview of progress.

Widgets reduce the need to repeatedly open the application to access important information.

### 5. Reminders and Notifications

A reminder system designed to help users stay aware of upcoming responsibilities.

- Schedule task reminders.
- Update reminders when task information changes.
- Cancel reminders when tasks are completed or deleted.
- Deliver notifications through Android notification channels.
- Use WorkManager for background scheduling.

### 6. Backup and Restore

A local data management system that helps users protect their productivity information.

- Export application data to JSON.
- Restore information from previously created backups.
- Preserve task information.
- Preserve habit information.
- Preserve habit completion history.
- Validate backup data before restoration.
- Use Android Storage Access Framework for file selection.

This functionality helps users retain their personal productivity records when changing devices or reinstalling the application.

---

## 🛠️ Technology Stack

TaskManager is developed using modern Android development technologies.

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative UI development |
| Material 3 | Modern Android design system |
| Clean Architecture | Separation of application responsibilities |
| MVVM | Presentation architecture |
| Hilt | Dependency injection |
| Room | Local database persistence |
| Kotlin Coroutines | Asynchronous operations |
| Kotlin Flow | Reactive data streams |
| WorkManager | Background task scheduling |
| Jetpack Glance | Android home screen widgets |
| KSP | Kotlin Symbol Processing |
| Gradle Version Catalog | Centralized dependency management |
| Android Storage Access Framework | Backup and restore file access |

---

## 🏗️ Architecture

The application follows **Clean Architecture** combined with the MVVM presentation pattern.

The primary objective is to separate business logic, data management, and user interface responsibilities.

### Architectural Overview

```text
                    Presentation Layer
                           |
              +------------+------------+
              |            |            |
            Screens     ViewModels    UI State
              |            |
              +------------+
                           |
                      Domain Layer
                           |
              +------------+------------+
              |            |            |
           UseCases     Models      Interfaces
              |                         |
              +-------------------------+
                           |
                       Data Layer
                           |
              +------------+------------+
              |            |            |
         Repositories    DAOs       Mappers
              |            |
              |          Room
              |
       Local Data Sources
```

### 1. Presentation Layer

Responsible for displaying application data and handling user interactions.

Main responsibilities:

- Jetpack Compose screens.
- Reusable UI components.
- ViewModels.
- UI state management.
- User interaction handling.
- Collecting reactive data using Kotlin Flow.

The presentation layer communicates with the domain layer through UseCases.

### 2. Domain Layer

Contains the core business logic of the application.

Main responsibilities:

- Business models.
- Repository interfaces.
- UseCases.
- Business rules.
- Task and habit operations.
- Productivity calculations.

The domain layer does not depend on Android UI components or database implementation details.

### 3. Data Layer

Responsible for retrieving, storing, and managing application data.

Main responsibilities:

- Room database.
- DAO interfaces.
- Database entities.
- Repository implementations.
- Data mapping between entities and domain models.
- Local data persistence.
- Reminder scheduling implementation.
- Backup and restore operations.

### 4. Core Layer

Contains shared infrastructure and application-wide components.

Examples include:

- Dependency injection modules.
- Shared utilities.
- Common configuration.
- Database configuration.
- Application-level components.

---

## 📂 Project Structure

The project is organized by feature and architectural responsibility.

```text
com.example.taskmanager
│
├── core
│   ├── di
│   ├── database
│   └── util
│
├── tasks
│   ├── data
│   │   ├── local
│   │   ├── repository
│   │   ├── reminder
│   │   └── widget
│   │
│   ├── domain
│   │   ├── model
│   │   ├── repository
│   │   └── usecase
│   │
│   └── presentation
│       ├── component
│       ├── screen
│       └── viewmodel
│
├── habits
│   ├── data
│   ├── domain
│   └── presentation
│
├── analytics
│   ├── domain
│   └── presentation
│
├── backup
│   ├── data
│   ├── domain
│   └── presentation
│
├── ui
│   ├── theme
│   └── navigation
│
├── MainActivity.kt
└── TaskManagerApplication.kt
```

The structure separates features while keeping their responsibilities organized and independently maintainable.

---

## 🔄 Data Flow

TaskManager uses a unidirectional data flow approach in the presentation layer.

A typical task creation operation follows this process:

1. The user enters task information in a Compose screen.
2. The screen sends the user action to the ViewModel.
3. The ViewModel invokes the appropriate UseCase.
4. The UseCase communicates with a repository interface.
5. The repository implementation stores the information using Room.
6. Room emits updated information through Kotlin Flow.
7. The ViewModel receives the updated data.
8. Compose automatically updates the UI based on the new state.

This approach keeps UI components independent from database implementation details and improves maintainability.

---

## 💾 Data Persistence

Room Database is used for local data persistence.

The database manages information related to:

- Tasks.
- Task categories and priorities.
- Task deadlines and completion information.
- Habits.
- Habit completion history.

Kotlin Flow provides reactive access to database changes, allowing the application interface to remain synchronized with stored information.

---

## 🎨 User Experience

The application focuses on providing a clear and modern productivity experience.

Key design principles include:

- Minimal and organized layouts.
- Consistent visual hierarchy.
- Clear task status indicators.
- Color-coded priorities.
- Interactive habit tracking.
- Visual productivity feedback.
- Reusable Compose components.
- Consistent navigation.
- English user interface.
- Light and dark theme support.

---

## 🚀 Getting Started

### Requirements

Before running the project, make sure you have:

- Android Studio.
- JDK 17 or a compatible JDK required by the project configuration.
- Android SDK.
- Kotlin support.
- Gradle configured through the project wrapper.

### Installation

**1. Clone the repository**

```bash
git clone https://github.com/YOUR_USERNAME/TaskManager.git
```

**2. Open the project**

Open the cloned project in Android Studio.

**3. Sync Gradle**

Allow Android Studio to download and synchronize the required dependencies.

**4. Build the application**

```bash
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

**5. Run the application**

Connect an Android device or start an emulator and run the application.

---

## 📸 Adding Screenshots

To add your own application screenshots to this README, follow these steps.

### Step 1: Create a screenshots directory

Create the following folder in the root directory of your project:

```text
TaskManager/
│
├── app/
├── gradle/
├── screenshots/
│   ├── today_dashboard.png
│   ├── task_management.png
│   ├── task_details.png
│   ├── habit_tracker.png
│   ├── habit_details.png
│   ├── insights_dashboard.png
│   ├── activity_heatmap.png
│   ├── task_widget.png
│   ├── habit_widget.png
│   └── weekly_widget.png
│
├── README.md
└── build.gradle.kts
```

### Step 2: Capture screenshots

Run TaskManager on your Android device or emulator.

Navigate to each screen and capture screenshots.

You can use:

- Android Studio Emulator Screenshot Tool.
- Android device screenshot functionality.
- Android Studio Device Manager.

### Step 3: Add the images

Copy each screenshot into the `screenshots` folder.

Make sure the filenames match the filenames referenced in this README.

### Step 4: Display screenshots on GitHub

GitHub automatically renders Markdown image references.

For example:

```markdown
![Today Dashboard](screenshots/today_dashboard.png)
```

To control image width, you can use HTML:

```html
<img
  src="screenshots/today_dashboard.png"
  width="280"
  alt="Today Dashboard"
/>
```

### Step 5: Commit and push

```bash
git add README.md screenshots/

git commit -m "Add application screenshots"

git push origin main
```

Your screenshots will now appear directly on your GitHub repository page.

---

## 🔮 Future Improvements

Potential future development directions include:

- Custom habit schedules.
- Monthly and yearly productivity reports.
- Advanced habit analytics.
- More widget layouts and customization.
- Calendar integration.
- Task dependencies and subtasks.
- Recurring tasks.
- Cloud synchronization.
- Multi-device data synchronization.
- Data encryption for backups.
- Automated unit and UI testing.
- Accessibility improvements.

---

## 👨‍💻 Development Goals

TaskManager is also a practical Android development project focused on applying modern software engineering principles.

The project demonstrates the use of:

- Kotlin-based Android development.
- Declarative UI with Jetpack Compose.
- Clean Architecture.
- MVVM and reactive state management.
- Dependency injection with Hilt.
- Local persistence with Room.
- Asynchronous programming with Coroutines and Flow.
- Background processing with WorkManager.
- Android home screen widget development.
- Modular feature organization.
- Separation of business logic and presentation logic.

The codebase is designed to support future development while maintaining a clear separation of concerns.

---

## 📄 License

Add your chosen project license here before distributing the repository.

---

**TaskManager — Plan Better. Build Habits. Stay Productive.**