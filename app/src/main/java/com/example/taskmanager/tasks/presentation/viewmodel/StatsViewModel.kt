package com.example.taskmanager.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.tasks.domain.usecases.GetTasksUseCase
import com.example.taskmanager.tasks.domain.usecase.ObserveHabitCompletionsUseCase
import com.example.taskmanager.tasks.domain.usecase.ObserveHabitsUseCase
import com.example.taskmanager.tasks.presentation.state.DailyPerformance
import com.example.taskmanager.tasks.presentation.state.StatsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    getTasks: GetTasksUseCase,
    observeHabits: ObserveHabitsUseCase,
    observeCompletions: ObserveHabitCompletionsUseCase
) : ViewModel() {
    val uiState = combine(
        getTasks(),
        observeHabits(),
        observeCompletions()
    ) { tasks, habits, completions ->
        val today = LocalDate.now()
        val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val zone = ZoneId.systemDefault()
        val taskCounts = tasks.filter { it.isCompleted }.mapNotNull { task ->
            task.completedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate().toEpochDay() }
        }.groupingBy { it }.eachCount()
        val habitCounts = completions.groupingBy { it.dateEpochDay }.eachCount()
        val daily = days.map { date ->
            DailyPerformance(
                epochDay = date.toEpochDay(),
                dayLabel = date.format(DateTimeFormatter.ofPattern("EE", Locale.ENGLISH)),
                completedTasks = taskCounts[date.toEpochDay()] ?: 0,
                completedHabits = habitCounts[date.toEpochDay()] ?: 0
            )
        }
        StatsUiState(
            totalTasks = tasks.size,
            completedTasks = tasks.count { it.isCompleted },
            activeTasks = tasks.count { !it.isCompleted },
            totalHabits = habits.size,
            checkInsThisWeek = daily.sumOf { it.completedHabits },
            dailyPerformance = daily
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}
