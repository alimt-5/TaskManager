package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.domain.repository.HabitRepository
import javax.inject.Inject

class SaveHabitUseCase @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(habit: Habit): Long {
        require(habit.title.isNotBlank()) { "Habit title cannot be blank." }
        return repository.saveHabit(habit.copy(title = habit.title.trim()))
    }
}
