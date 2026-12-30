package com.example.taskmanager.tasks.domain.repository

interface TaskWidgetUpdater {
    suspend fun refresh()
}
