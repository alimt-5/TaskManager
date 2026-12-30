package com.example.taskmanager.tasks.domain.model

data class HabitCompletion(
    val habitId: Long,
    val dateEpochDay: Long,
    val completedAt: Long
)
