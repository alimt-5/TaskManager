package com.example.taskmanager.tasks.domain.repository

import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabits(): Flow<List<Habit>>
    fun observeCompletions(): Flow<List<HabitCompletion>>
    suspend fun saveHabit(habit: Habit): Long
    suspend fun deleteHabit(habitId: Long)
    suspend fun setCompletion(habitId: Long, dateEpochDay: Long, completed: Boolean)
}
