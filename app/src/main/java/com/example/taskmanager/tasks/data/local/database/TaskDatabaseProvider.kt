package com.example.taskmanager.tasks.data.local.database

import android.content.Context
import androidx.room.Room

object TaskDatabaseProvider {
    @Volatile
    private var instance: TaskDatabase? = null

    fun get(context: Context): TaskDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            TaskDatabase::class.java,
            "task_manager_database"
        )
            .addMigrations(
                TaskDatabase.MIGRATION_1_2,
                TaskDatabase.MIGRATION_2_3
            )
            .build()
            .also { instance = it }
    }
}
