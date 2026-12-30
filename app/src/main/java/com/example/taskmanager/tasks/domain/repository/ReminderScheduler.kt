package com.example.taskmanager.tasks.domain.repository

import com.example.taskmanager.tasks.domain.model.Task

interface ReminderScheduler {
    fun schedule(task: Task)
    fun cancel(taskId: Long)
}