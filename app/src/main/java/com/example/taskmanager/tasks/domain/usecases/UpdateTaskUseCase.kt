package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.repository.ReminderScheduler
import com.example.taskmanager.tasks.domain.repository.TaskRepository
import javax.inject.Inject

class UpdateTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(task: Task) {
        repository.updateTask(task)
        if (task.isCompleted || task.reminderAt == null) {
            reminderScheduler.cancel(task.id)
        } else {
            reminderScheduler.schedule(task)
        }
    }
}