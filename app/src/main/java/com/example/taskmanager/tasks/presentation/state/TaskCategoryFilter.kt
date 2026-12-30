package com.example.taskmanager.tasks.presentation.state

enum class TaskCategoryFilter(
    val label: String,
    val value: String?
) {

    ALL("All", null),

    PERSONAL("Personal", "Personal"),

    WORK("Work", "Work"),

    STUDY("Study", "Study"),

    SHOPPING("Shopping", "Shopping")
}