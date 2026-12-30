package com.example.taskmanager.tasks.data.repository


import androidx.room.withTransaction
import com.example.taskmanager.tasks.data.local.dao.TaskDao
import com.example.taskmanager.tasks.data.local.database.TaskDatabase
import com.example.taskmanager.tasks.data.mapper.toDomain
import com.example.taskmanager.tasks.data.mapper.toEntity
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.domain.model.TaskMoveDirection
import com.example.taskmanager.tasks.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val database: TaskDatabase
) : TaskRepository {

    override fun getTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addTask(task: Task): Long {
        val nextOrder = taskDao.getNextSortOrder()
        return taskDao.insertTask(
            task.copy(
                sortOrder = nextOrder
            ).toEntity()
        )
    }

    override suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTask(taskId)
    }

    override suspend fun moveTask(
        taskId: Long,
        direction: TaskMoveDirection
    ) {
        database.withTransaction {
            val tasks = taskDao.getAllTasksOnce()
            val currentIndex = tasks.indexOfFirst {
                it.id == taskId
            }
            if (currentIndex == -1) return@withTransaction
            val targetIndex = when (direction) {
                TaskMoveDirection.UP -> currentIndex - 1
                TaskMoveDirection.DOWN -> currentIndex + 1
            }
            if (targetIndex !in tasks.indices) {
                return@withTransaction
            }
            val currentTask = tasks[currentIndex]
            val targetTask = tasks[targetIndex]
            taskDao.updateSortOrder(
                taskId = currentTask.id,
                sortOrder = targetTask.sortOrder
            )
            taskDao.updateSortOrder(
                taskId = targetTask.id,
                sortOrder = currentTask.sortOrder
            )
        }
    }
}