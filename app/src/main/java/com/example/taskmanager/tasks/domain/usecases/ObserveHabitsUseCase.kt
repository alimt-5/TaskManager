package com.example.taskmanager.tasks.domain.usecases

import com.example.taskmanager.tasks.domain.repository.HabitRepository
import javax.inject.Inject

class ObserveHabitsUseCase @Inject constructor(
    private val repository: HabitRepository
) {
    operator fun invoke() = repository.observeHabits()
}
