package com.example.taskmanager.tasks.presentation.state

sealed interface TaskUiEvent {
    data class ShowMessage(
        val message: String
    ) : TaskUiEvent
}