package com.example.taskmanager.tasks.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.tasks.data.backup.DatabaseBackupManager
import com.example.taskmanager.tasks.data.backup.BackupSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BackupUiState(
    val isWorking: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupManager: DatabaseBackupManager
) : ViewModel() {
    private val _state = MutableStateFlow(BackupUiState())
    val state = _state.asStateFlow()

    fun export(uri: Uri) = runBackup {
        val result = backupManager.exportTo(uri)
        "Backup exported: ${result.tasks} tasks, ${result.habits} habits, ${result.habitCheckIns} check-ins."
    }

    fun restore(uri: Uri) = runBackup {
        val result = backupManager.restoreFrom(uri)
        "Backup restored: ${result.tasks} tasks, ${result.habits} habits, ${result.habitCheckIns} check-ins."
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }

    private fun runBackup(block: suspend () -> String) {
        viewModelScope.launch {
            _state.value = BackupUiState(isWorking = true)
            val message = try {
                block()
            } catch (e: Exception) {
                "Operation failed: ${e.message ?: "Unknown error"}"
            }
            _state.value = BackupUiState(message = message)
        }
    }
}
