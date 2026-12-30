package com.example.taskmanager.tasks.presentation.state

data class DailyPerformance(
    val epochDay: Long,
    val dayLabel: String,
    val completedTasks: Int,
    val completedHabits: Int
)

data class StatsUiState(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val activeTasks: Int = 0,
    val totalHabits: Int = 0,
    val checkInsThisWeek: Int = 0,
    val dailyPerformance: List<DailyPerformance> = emptyList()
) {
    val taskCompletionRate: Int
        get() = if (totalTasks == 0) 0 else (completedTasks * 100 / totalTasks)
}
