package com.example.taskmanager.tasks.domain.repository

import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.model.TaskMoveDirection
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasks(): Flow<List<Task>>
    suspend fun addTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: Long)
    suspend fun moveTask(taskId: Long, direction: TaskMoveDirection)
}