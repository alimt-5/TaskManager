package com.example.taskmanager.tasks.presentation.component

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.taskmanager.tasks.domain.model.Task
import com.example.taskmanager.tasks.presentation.state.TaskEditorData
import java.util.Calendar

@Composable
fun AddEditTaskDialog(
    task: Task?,
    onDismiss: () -> Unit,
    onSave: (TaskEditorData) -> Unit
) {

    val context = LocalContext.current

    var title by rememberSaveable(task?.id) {
        mutableStateOf(task?.title.orEmpty())
    }

    var category by rememberSaveable(task?.id) {
        mutableStateOf(task?.category ?: "Personal")
    }

    var priority by rememberSaveable(task?.id) {
        mutableStateOf(task?.priority ?: "Medium")
    }

    var dueDate by rememberSaveable(task?.id) {
        mutableStateOf(task?.dueDate)
    }

    var reminderAt by rememberSaveable(task?.id) {
        mutableStateOf(task?.reminderAt)
    }
    val reminderChanged = reminderAt != task?.reminderAt
    val validationError = when {

        reminderChanged && reminderAt != null && reminderAt!! <= System.currentTimeMillis() -> {
            "Reminder must be in the future."
        }

        reminderAt != null &&
                dueDate != null &&
                reminderAt!! > dueDate!! -> {
            "Reminder must be before the due date."
        }

        else -> null
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(
                text = if (task == null) {
                    "Add New Task"
                } else {
                    "Edit Task"
                }
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Task Title")
                    },
                    placeholder = {
                        Text("Enter task title")
                    },
                    singleLine = true
                )

                SelectionDropdown(
                    label = "Category",
                    selected = category,
                    options = listOf(
                        "Personal",
                        "Work",
                        "Study",
                        "Shopping"
                    ),
                    onSelected = {
                        category = it
                    }
                )

                SelectionDropdown(
                    label = "Priority",
                    selected = priority,
                    options = listOf(
                        "Low",
                        "Medium",
                        "High"
                    ),
                    onSelected = {
                        priority = it
                    }
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    OutlinedButton(
                        onClick = {
                            showDueDatePicker(
                                context = context,
                                currentDate = dueDate,
                                onDateSelected = {
                                    dueDate = it
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = dueDate?.let {
                                "Due Date: ${TaskDateFormatter.formatDate(it)}"
                            } ?: "Set Due Date"
                        )
                    }

                    if (dueDate != null) {

                        TextButton(
                            onClick = {
                                dueDate = null
                            }
                        ) {
                            Text("Clear Due Date")
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    OutlinedButton(
                        onClick = {
                            showReminderPicker(
                                context = context,
                                currentReminder = reminderAt,
                                onDateTimeSelected = {
                                    reminderAt = it
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = reminderAt?.let {
                                "Reminder: ${TaskDateFormatter.formatDateTime(it)}"
                            } ?: "Set Reminder"
                        )
                    }

                    if (reminderAt != null) {

                        TextButton(
                            onClick = {
                                reminderAt = null
                            }
                        ) {
                            Text("Clear Reminder")
                        }
                    }
                }

                if (validationError != null) {

                    Text(
                        text = validationError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = {

                    onSave(
                        TaskEditorData(
                            title = title.trim(),
                            category = category,
                            priority = priority,
                            dueDate = dueDate,
                            reminderAt = reminderAt
                        )
                    )
                },
                enabled = title.isNotBlank() && validationError == null
            ) {
                Text("Save")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SelectionDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {

    var expanded by remember(label) {
        mutableStateOf(false)
    }

    Box {

        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("$label: $selected")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            options.forEach { option ->

                DropdownMenuItem(

                    text = {
                        Text(option)
                    },

                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun showDueDatePicker(
    context: Context,
    currentDate: Long?,
    onDateSelected: (Long) -> Unit
) {

    val calendar = Calendar.getInstance().apply {

        if (currentDate != null) {
            timeInMillis = currentDate
        }
    }

    DatePickerDialog(

        context,

        { _, year, month, day ->

            val selectedDate = Calendar.getInstance().apply {

                set(year, month, day, 23, 59, 59)

                set(Calendar.MILLISECOND, 999)
            }

            onDateSelected(selectedDate.timeInMillis)
        },

        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)

    ).show()
}

private fun showReminderPicker(
    context: Context,
    currentReminder: Long?,
    onDateTimeSelected: (Long) -> Unit
) {

    val calendar = Calendar.getInstance().apply {

        if (currentReminder != null) {
            timeInMillis = currentReminder
        }
    }

    DatePickerDialog(

        context,

        { _, year, month, day ->

            val selectedCalendar = Calendar.getInstance().apply {

                set(year, month, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }

            TimePickerDialog(

                context,

                { _, hour, minute ->

                    selectedCalendar.set(
                        Calendar.HOUR_OF_DAY,
                        hour
                    )

                    selectedCalendar.set(
                        Calendar.MINUTE,
                        minute
                    )

                    selectedCalendar.set(
                        Calendar.SECOND,
                        0
                    )

                    onDateTimeSelected(
                        selectedCalendar.timeInMillis
                    )
                },

                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true

            ).show()
        },

        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)

    ).show()
}