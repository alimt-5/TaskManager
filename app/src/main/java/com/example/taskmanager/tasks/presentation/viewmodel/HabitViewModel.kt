package com.example.taskmanager.tasks.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.tasks.domain.model.Habit
import com.example.taskmanager.tasks.domain.usecase.DeleteHabitUseCase
import com.example.taskmanager.tasks.domain.usecase.ObserveHabitCompletionsUseCase
import com.example.taskmanager.tasks.domain.usecase.ObserveHabitsUseCase
import com.example.taskmanager.tasks.domain.usecase.SaveHabitUseCase
import com.example.taskmanager.tasks.domain.usecase.SetHabitCompletionUseCase
import com.example.taskmanager.tasks.presentation.state.HabitUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HabitViewModel @Inject constructor(
    observeHabits: ObserveHabitsUseCase,
    observeCompletions: ObserveHabitCompletionsUseCase,
    private val saveHabit: SaveHabitUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    private val setCompletion: SetHabitCompletionUseCase
) : ViewModel() {
    val uiState = combine(
        observeHabits(),
        observeCompletions()
    ) { habits, completions ->
        HabitUiState(habits, completions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitUiState())

    fun save(id: Long?, title: String, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            try {
                saveHabit(
                    Habit(
                        id = id ?: 0L,
                        title = title.trim(),
                        description = description.trim(),
                        createdAt = if (id == null) System.currentTimeMillis() else
                            uiState.value.habits.firstOrNull { it.id == id }?.createdAt ?: System.currentTimeMillis(),
                        colorArgb = uiState.value.habits.firstOrNull { it.id == id }?.colorArgb ?: 0xFF4F46E5
                    )
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { deleteHabit(id) }
    }

    fun setDoneToday(habitId: Long, done: Boolean, todayEpochDay: Long) {
        viewModelScope.launch { setCompletion(habitId, todayEpochDay, done) }
    }
}
