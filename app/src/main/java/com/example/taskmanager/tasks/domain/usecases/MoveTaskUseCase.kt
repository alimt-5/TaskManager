package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.model.TaskMoveDirection
import com.example.taskmanager.tasks.domain.repository.TaskRepository
import javax.inject.Inject

class MoveTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(
        taskId: Long,
        direction: TaskMoveDirection
    ) {
        repository.moveTask(taskId, direction)
    }
}