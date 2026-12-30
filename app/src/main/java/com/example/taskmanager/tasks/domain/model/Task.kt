package com.example.taskmanager.tasks.domain.model

data class Task(
    val id: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long,
    val category: String = "Personal",
    val priority: String = "Medium",
    val dueDate: Long? = null,
    val reminderAt: Long? = null,
    val sortOrder: Long = 0L,
    val completedAt: Long? = null
)
