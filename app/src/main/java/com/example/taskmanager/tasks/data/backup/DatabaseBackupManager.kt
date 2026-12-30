package com.example.taskmanager.tasks.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.taskmanager.tasks.data.local.database.TaskDatabase
import com.example.taskmanager.tasks.data.local.entity.HabitCompletionEntity
import com.example.taskmanager.tasks.data.local.entity.HabitEntity
import com.example.taskmanager.tasks.data.local.entity.TaskEntity
import com.example.taskmanager.tasks.data.mapper.toDomain
import com.example.taskmanager.tasks.domain.repository.ReminderScheduler
import com.example.taskmanager.tasks.domain.repository.TaskWidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: TaskDatabase,
    private val reminderScheduler: ReminderScheduler,
    private val widgetUpdater: TaskWidgetUpdater
) {
    suspend fun exportTo(uri: Uri): BackupSummary = withContext(Dispatchers.IO) {
        val tasks = database.taskDao().getAllTasksOnce()
        val habits = database.habitDao().getAllHabitsOnce()
        val completions = database.habitDao().getAllCompletionsOnce()

        val root = JSONObject().apply {
            put("format", FORMAT_NAME)
            put("formatVersion", FORMAT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("tasks", JSONArray().apply {
                tasks.forEach { task ->
                    put(JSONObject().apply {
                        put("id", task.id)
                        put("title", task.title)
                        put("isCompleted", task.isCompleted)
                        put("createdAt", task.createdAt)
                        put("category", task.category)
                        put("priority", task.priority)
                        put("dueDate", task.dueDate ?: JSONObject.NULL)
                        put("reminderAt", task.reminderAt ?: JSONObject.NULL)
                        put("sortOrder", task.sortOrder)
                        put("completedAt", task.completedAt ?: JSONObject.NULL)
                    })
                }
            })
            put("habits", JSONArray().apply {
                habits.forEach { habit ->
                    put(JSONObject().apply {
                        put("id", habit.id)
                        put("title", habit.title)
                        put("description", habit.description)
                        put("createdAt", habit.createdAt)
                        put("colorArgb", habit.colorArgb)
                    })
                }
            })
            put("habitCompletions", JSONArray().apply {
                completions.forEach { completion ->
                    put(JSONObject().apply {
                        put("habitId", completion.habitId)
                        put("dateEpochDay", completion.dateEpochDay)
                        put("completedAt", completion.completedAt)
                    })
                }
            })
        }

        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Unable to open the selected backup destination.")
        output.bufferedWriter(Charsets.UTF_8).use { it.write(root.toString(2)) }
        BackupSummary(tasks.size, habits.size, completions.size)
    }

    suspend fun restoreFrom(uri: Uri): BackupSummary = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open the selected backup file.")
        val jsonText = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(jsonText)

        require(root.optString("format") == FORMAT_NAME) { "This file is not a Task Manager backup." }
        require(root.optInt("formatVersion", -1) == FORMAT_VERSION) { "Unsupported backup version." }

        val tasks = root.getJSONArray("tasks").toTaskEntities()
        val habits = root.getJSONArray("habits").toHabitEntities()
        val completions = root.getJSONArray("habitCompletions").toCompletionEntities()
        val habitIds = habits.map { it.id }.toSet()
        require(completions.all { it.habitId in habitIds }) { "Backup contains habit check-ins without a matching habit." }

        val oldTasks = database.taskDao().getAllTasksOnce()

        database.withTransaction {
            database.habitDao().deleteAllCompletions()
            database.habitDao().deleteAllHabits()
            database.taskDao().deleteAllTasks()
            if (habits.isNotEmpty()) database.habitDao().insertHabitsForRestore(habits)
            if (completions.isNotEmpty()) database.habitDao().insertCompletionsForRestore(completions)
            if (tasks.isNotEmpty()) database.taskDao().insertTasksForRestore(tasks)
        }

        oldTasks.forEach { reminderScheduler.cancel(it.id) }

        tasks.forEach { task ->
            if (task.isCompleted || task.reminderAt == null) {
                reminderScheduler.cancel(task.id)
            } else {
                reminderScheduler.schedule(task.toDomain())
            }
        }
        widgetUpdater.refresh()
        BackupSummary(tasks.size, habits.size, completions.size)
    }

    private fun JSONArray.toTaskEntities(): List<TaskEntity> = List(length()) { index ->
        val item = getJSONObject(index)
        TaskEntity(
            id = item.getLong("id"),
            title = item.getString("title"),
            isCompleted = item.getBoolean("isCompleted"),
            createdAt = item.getLong("createdAt"),
            category = item.optString("category", "Personal"),
            priority = item.optString("priority", "Medium"),
            dueDate = item.nullableLong("dueDate"),
            reminderAt = item.nullableLong("reminderAt"),
            sortOrder = item.optLong("sortOrder", 0L),
            completedAt = item.nullableLong("completedAt")
        )
    }

    private fun JSONArray.toHabitEntities(): List<HabitEntity> = List(length()) { index ->
        val item = getJSONObject(index)
        HabitEntity(
            id = item.getLong("id"),
            title = item.getString("title"),
            description = item.optString("description", ""),
            createdAt = item.getLong("createdAt"),
            colorArgb = item.optLong("colorArgb", 0xFF4F46E5)
        )
    }

    private fun JSONArray.toCompletionEntities(): List<HabitCompletionEntity> = List(length()) { index ->
        val item = getJSONObject(index)
        HabitCompletionEntity(
            habitId = item.getLong("habitId"),
            dateEpochDay = item.getLong("dateEpochDay"),
            completedAt = item.getLong("completedAt")
        )
    }

    private fun JSONObject.nullableLong(key: String): Long? {
        val value = opt(key)
        return if (value == null || value === JSONObject.NULL) null else (value as Number).toLong()
    }

    companion object {
        private const val FORMAT_NAME = "task-manager-backup"
        private const val FORMAT_VERSION = 1
    }
}

data class BackupSummary(
    val tasks: Int,
    val habits: Int,
    val habitCheckIns: Int
)
