package com.example.taskmanager.tasks.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long,
    @ColumnInfo(defaultValue = "'Personal'")
    val category: String = "Personal",
    @ColumnInfo(defaultValue = "'Medium'")
    val priority: String = "Medium",
    val dueDate: Long? = null,
    val reminderAt: Long? = null,
    @ColumnInfo(defaultValue = "0")
    val sortOrder: Long = 0L,
    val completedAt: Long? = null
)
