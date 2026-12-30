package com.example.taskmanager.tasks.presentation.state

data class TaskEditorData(
    val title: String,
    val category: String,
    val priority: String,
    val dueDate: Long?,
    val reminderAt: Long?
)