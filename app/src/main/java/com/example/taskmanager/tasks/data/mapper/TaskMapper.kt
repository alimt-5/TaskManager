package com.example.taskmanager.tasks.data.mapper

import com.example.taskmanager.tasks.data.local.entity.TaskEntity
import com.example.taskmanager.tasks.domain.model.Task

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
    category = category,
    priority = priority,
    dueDate = dueDate,
    reminderAt = reminderAt,
    sortOrder = sortOrder,
    completedAt = completedAt
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    isCompleted = isCompleted,
    createdAt = createdAt,
    category = category,
    priority = priority,
    dueDate = dueDate,
    reminderAt = reminderAt,
    sortOrder = sortOrder,
    completedAt = completedAt
)
