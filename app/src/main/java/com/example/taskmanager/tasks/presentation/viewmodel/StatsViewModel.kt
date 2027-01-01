package com.example.taskmanager.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.tasks.domain.model.HabitCompletion
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.usecases.GetTasksUseCase
import com.example.taskmanager.tasks.domain.usecases.ObserveHabitCompletionsUseCase
import com.example.taskmanager.tasks.domain.usecases.ObserveHabitsUseCase
import com.example.taskmanager.tasks.presentation.state.ActivityDay
import com.example.taskmanager.tasks.presentation.state.BreakdownItem
import com.example.taskmanager.tasks.presentation.state.DailyPerformance
import com.example.taskmanager.tasks.presentation.state.StatsUiState
import com.example.taskmanager.tasks.presentation.state.WeekdayActivity
import com.example.taskmanager.tasks.presentation.state.todayFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    getTasks: GetTasksUseCase,
    observeHabits: ObserveHabitsUseCase,
    observeCompletions: ObserveHabitCompletionsUseCase
) : ViewModel() {

    val uiState = combine(
        getTasks(), observeHabits(), observeCompletions(), todayFlow()
    ) { tasks, habits, completions, today ->
        buildStats(tasks, habits.size, completions, today)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    private fun buildStats(
        tasks: List<Task>,
        totalHabits: Int,
        completions: List<HabitCompletion>,
        today: LocalDate
    ): StatsUiState {
        val zone = ZoneId.systemDefault()
        val todayEpoch = today.toEpochDay()
        val weekStart = today.minusDays(6).toEpochDay()
        val monthStart = today.withDayOfMonth(1).toEpochDay()

        fun epochDayFromMillis(value: Long): Long =
            Instant.ofEpochMilli(value).atZone(zone).toLocalDate().toEpochDay()

        val tasksByDay = tasks.mapNotNull { task ->
            if (task.isCompleted) task.completedAt?.let(::epochDayFromMillis) else null
        }.groupingBy { it }.eachCount()
        val habitsByDay = completions.groupingBy { it.dateEpochDay }.eachCount()

        val week = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val epochDay = date.toEpochDay()
            DailyPerformance(
                epochDay = epochDay,
                dayLabel = date.format(DateTimeFormatter.ofPattern("EE", Locale.ENGLISH)),
                completedTasks = tasksByDay[epochDay] ?: 0,
                completedHabits = habitsByDay[epochDay] ?: 0
            )
        }

        val history = (83 downTo 0).map { offset ->
            val epochDay = today.minusDays(offset.toLong()).toEpochDay()
            ActivityDay(
                epochDay = epochDay,
                taskCount = tasksByDay[epochDay] ?: 0,
                habitCount = habitsByDay[epochDay] ?: 0
            )
        }

        val last90Start = today.minusDays(89).toEpochDay()
        val weekdayCounts = MutableList(7) { 0 }
        history.filter { it.epochDay >= last90Start }.forEach { day ->
            val dayOfWeek = LocalDate.ofEpochDay(day.epochDay).dayOfWeek.value - 1
            weekdayCounts[dayOfWeek] += day.total
        }
        val weekdayActivity = (1..7).map { value ->
            val dayOfWeek = java.time.DayOfWeek.of(value)
            WeekdayActivity(
                label = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                count = weekdayCounts[value - 1]
            )
        }

        val categoryBreakdown = tasks.groupingBy { it.category.ifBlank { "Uncategorized" } }
            .eachCount().map { BreakdownItem(it.key, it.value) }.sortedByDescending { it.count }.take(6)
        val priorityBreakdown = listOf("High", "Medium", "Low").mapNotNull { priority ->
            val count = tasks.count { it.priority == priority }
            if (count == 0) null else BreakdownItem(priority, count)
        }

        val completedDaysByHabit = completions.groupBy { it.habitId }
            .mapValues { (_, items) -> items.map { it.dateEpochDay }.toSet() }
        val currentStreak = completedDaysByHabit.values.maxOfOrNull { streak(it, todayEpoch) } ?: 0
        val bestStreak = completedDaysByHabit.values.maxOfOrNull(::bestStreak) ?: 0

        val overdueTasks = tasks.count { task ->
            !task.isCompleted && task.dueDate?.let { epochDayFromMillis(it) < todayEpoch } == true
        }
        val dueToday = tasks.count { task ->
            !task.isCompleted && task.dueDate?.let { epochDayFromMillis(it) == todayEpoch } == true
        }

        return StatsUiState(
            totalTasks = tasks.size,
            completedTasks = tasks.count { it.isCompleted },
            activeTasks = tasks.count { !it.isCompleted },
            overdueTasks = overdueTasks,
            dueToday = dueToday,
            totalHabits = totalHabits,
            checkInsThisWeek = completions.count { it.dateEpochDay in weekStart..todayEpoch },
            checkInsThisMonth = completions.count { it.dateEpochDay in monthStart..todayEpoch },
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            dailyPerformance = week,
            activityHistory = history,
            categoryBreakdown = categoryBreakdown,
            priorityBreakdown = priorityBreakdown,
            weekdayActivity = weekdayActivity
        )
    }

    private fun streak(days: Set<Long>, today: Long): Int {
        var cursor = if (today in days) today else today - 1L
        var count = 0
        while (cursor in days) { count++; cursor-- }
        return count
    }

    private fun bestStreak(days: Set<Long>): Int {
        if (days.isEmpty()) return 0
        var current = 1
        var best = 1
        val ordered = days.sorted()
        for (index in 1 until ordered.size) {
            if (ordered[index] == ordered[index - 1] + 1L) {
                current++
                best = maxOf(best, current)
            } else current = 1
        }
        return best
    }
}
