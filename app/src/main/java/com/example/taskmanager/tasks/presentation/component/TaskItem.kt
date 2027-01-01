package com.example.taskmanager.tasks.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.taskmanager.tasks.domain.model.Task


@Composable
fun TaskItem(
    task: Task,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onMoveUp: (Task) -> Unit,
    onMoveDown: (Task) -> Unit,
    showMoveControls: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isOverdue: Boolean = false
) {
    val priorityColor = when (task.priority) {
        "High" -> MaterialTheme.colorScheme.error
        "Medium" -> Color(0xFFD59A38)
        else -> MaterialTheme.colorScheme.secondary
    }
    val dateColor = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.width(4.dp).height(64.dp).clip(CircleShape).background(priorityColor)
            ) {}
            Checkbox(checked = task.isCompleted, onCheckedChange = { onToggle(task) })
            Column(Modifier.weight(1f).padding(start = 5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SmallTag(task.category, MaterialTheme.colorScheme.secondaryContainer)
                    SmallTag(task.priority, priorityColor.copy(alpha = 0.14f), priorityColor)
                }
                if (task.dueDate != null || task.reminderAt != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        task.dueDate?.let {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(13.dp), tint = dateColor)
                                Text(
                                    text = (if (isOverdue) "Overdue · " else "Due · ") + TaskDateFormatter.formatDate(it),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = dateColor
                                )
                            }
                        }
                        task.reminderAt?.let {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.NotificationsNone, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(TaskDateFormatter.formatDateTime(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Text(
                    if (task.isCompleted) "Completed" else "In progress",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = { onEdit(task) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, "Edit task", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onDelete(task) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.DeleteOutline, "Delete task", modifier = Modifier.size(19.dp), tint = MaterialTheme.colorScheme.error)
                }
                if (showMoveControls) {
                    IconButton(onClick = { onMoveUp(task) }, enabled = canMoveUp, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ArrowUpward, "Move up", modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = { onMoveDown(task) }, enabled = canMoveDown, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ArrowDownward, "Move down", modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallTag(text: String, background: Color, foreground: Color? = null) {
    val resolvedForeground = foreground ?: MaterialTheme.colorScheme.onSecondaryContainer
    Surface(color = background, contentColor = resolvedForeground, shape = RoundedCornerShape(50)) {
        Text(text, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}
