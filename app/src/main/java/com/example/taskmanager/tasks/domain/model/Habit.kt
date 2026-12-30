package com.example.taskmanager.tasks.domain.model

data class Habit(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val createdAt: Long,
    val colorArgb: Long = 0xFF4F46E5
)
