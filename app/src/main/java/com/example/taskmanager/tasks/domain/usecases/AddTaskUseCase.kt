package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.repository.ReminderScheduler
import com.example.taskmanager.tasks.domain.repository.TaskRepository
import javax.inject.Inject

class AddTaskUseCase @Inject constructor(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) {

    suspend operator fun invoke(
        title: String,
        category: String,
        priority: String,
        dueDate: Long?,
        reminderAt: Long?
    ) {

        val task = Task(
            title = title.trim(),
            category = category,
            priority = priority,
            dueDate = dueDate,
            reminderAt = reminderAt,
            createdAt = System.currentTimeMillis()
        )

        val taskId = repository.addTask(task)

        reminderScheduler.schedule(
            task.copy(id = taskId)
        )
    }
}