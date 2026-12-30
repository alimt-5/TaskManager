package com.example.taskmanager.tasks.presentation.state

import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.domain.model.HabitCompletion

data class HabitUiState(
    val habits: List<Habit> = emptyList(),
    val completions: List<HabitCompletion> = emptyList()
)
