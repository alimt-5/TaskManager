package com.example.taskmanager.tasks.data.repository

import com.example.taskmanager.tasks.data.local.dao.HabitDao
import com.example.taskmanager.tasks.data.local.entity.HabitCompletionEntity
import com.example.taskmanager.tasks.data.local.entity.HabitEntity
import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.domain.model.HabitCompletion
import com.example.taskmanager.tasks.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao
) : HabitRepository {
    override fun observeHabits(): Flow<List<Habit>> =
        habitDao.observeHabits().map { entities -> entities.map { it.toDomain() } }

    override fun observeCompletions(): Flow<List<HabitCompletion>> =
        habitDao.observeCompletions().map { entities -> entities.map { it.toDomain() } }

    override suspend fun saveHabit(habit: Habit): Long =
        habitDao.insertHabit(habit.toEntity())

    override suspend fun deleteHabit(habitId: Long) = habitDao.deleteHabit(habitId)

    override suspend fun setCompletion(
        habitId: Long,
        dateEpochDay: Long,
        completed: Boolean
    ) {
        if (completed) {
            habitDao.insertCompletion(
                HabitCompletionEntity(
                    habitId = habitId,
                    dateEpochDay = dateEpochDay,
                    completedAt = System.currentTimeMillis()
                )
            )
        } else {
            habitDao.deleteCompletion(habitId, dateEpochDay)
        }
    }

    private fun HabitEntity.toDomain() = Habit(
        id = id,
        title = title,
        description = description,
        createdAt = createdAt,
        colorArgb = colorArgb
    )

    private fun Habit.toEntity() = HabitEntity(
        id = id,
        title = title,
        description = description,
        createdAt = createdAt,
        colorArgb = colorArgb
    )

    private fun HabitCompletionEntity.toDomain() = HabitCompletion(
        habitId = habitId,
        dateEpochDay = dateEpochDay,
        completedAt = completedAt
    )
}
