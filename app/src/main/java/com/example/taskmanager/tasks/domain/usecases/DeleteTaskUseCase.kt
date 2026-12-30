package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.repository.ReminderScheduler
import com.example.taskmanager.tasks.domain.repository.TaskRepository
import javax.inject.Inject


class DeleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(taskId: Long) {
        repository.deleteTask(taskId)
        reminderScheduler.cancel(taskId)
    }
}