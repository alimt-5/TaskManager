package com.example.taskmanager.tasks.presentation.state

data class DailyPerformance(
    val epochDay: Long,
    val dayLabel: String,
    val completedTasks: Int,
    val completedHabits: Int
) {
    val total: Int get() = completedTasks + completedHabits
}

data class ActivityDay(
    val epochDay: Long,
    val taskCount: Int,
    val habitCount: Int
) {
    val total: Int get() = taskCount + habitCount
}

data class BreakdownItem(
    val label: String,
    val count: Int
)

data class WeekdayActivity(
    val label: String,
    val count: Int
)

data class StatsUiState(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val activeTasks: Int = 0,
    val overdueTasks: Int = 0,
    val dueToday: Int = 0,
    val totalHabits: Int = 0,
    val checkInsThisWeek: Int = 0,
    val checkInsThisMonth: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val dailyPerformance: List<DailyPerformance> = emptyList(),
    val activityHistory: List<ActivityDay> = emptyList(),
    val categoryBreakdown: List<BreakdownItem> = emptyList(),
    val priorityBreakdown: List<BreakdownItem> = emptyList(),
    val weekdayActivity: List<WeekdayActivity> = emptyList()
) {
    val taskCompletionRate: Int
        get() = if (totalTasks == 0) 0 else (completedTasks * 100 / totalTasks)

    val habitConsistencyThisWeek: Int
        get() = if (totalHabits == 0) 0 else ((checkInsThisWeek * 100f) / (totalHabits * 7f)).toInt().coerceIn(0, 100)
}
