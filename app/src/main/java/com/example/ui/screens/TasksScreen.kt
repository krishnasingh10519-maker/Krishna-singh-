package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.OxygenState
import com.example.data.OxygenTask
import com.example.data.TASK_CATEGORIES
import com.example.data.TASK_PRIORITIES
import com.example.data.formatDate
import com.example.data.parseDate
import com.example.data.todayStr
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenCheckbox
import com.example.ui.components.OxygenDropdownField
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenBad
import java.util.Calendar

@Composable
fun TasksScreen(
    state: OxygenState,
    onAddTask: (title: String, date: String, category: String, priority: String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val context = LocalContext.current
    val today = todayStr()

    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today) }
    var category by remember(state.defCat) { mutableStateOf(state.defCat) }
    var priority by remember(state.defPri) { mutableStateOf(state.defPri) }

    val openTasks = state.tasks
        .filter { !it.done }
        .sortedBy { it.d.ifBlank { "9999-99-99" } }
    val completedTasks = state.tasks.filter { it.done }

    fun pickDate() {
        val cal = Calendar.getInstance()
        parseDate(date)?.let { cal.time = it }
        DatePickerDialog(
            context,
            { _, y, m, d ->
                cal.set(y, m, d)
                date = formatDate(cal.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        ScreenHeader(title = "Tasks", subtitle = "Daily tasks and study planning.")
        OxygenCard {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("New task…") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = style.accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OxygenSecondaryButton(
                    text = date,
                    onClick = ::pickDate,
                    modifier = Modifier.testTag("task_date_button"),
                )
                OxygenDropdownField(
                    label = "Category",
                    options = TASK_CATEGORIES,
                    selected = category,
                    onSelect = { category = it },
                    modifier = Modifier.weight(1f),
                )
                OxygenDropdownField(
                    label = "Priority",
                    options = TASK_PRIORITIES,
                    selected = priority,
                    onSelect = { priority = it },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OxygenPrimaryButton(
                text = "+ Add task",
                onClick = {
                    if (title.isNotBlank()) {
                        onAddTask(title, date, category, priority)
                        title = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_add_button"),
            )

            Spacer(modifier = Modifier.height(16.dp))
            if (openTasks.isEmpty()) {
                Text(
                    text = "No open tasks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                openTasks.forEachIndexed { idx, task ->
                    TaskRow(
                        task = task,
                        today = today,
                        onToggle = { onToggleTask(task.id) },
                        onDelete = { onDeleteTask(task.id) },
                    )
                    if (idx < openTasks.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }

            if (completedTasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Completed (${completedTasks.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                completedTasks.forEachIndexed { idx, task ->
                    TaskRow(
                        task = task,
                        today = today,
                        onToggle = { onToggleTask(task.id) },
                        onDelete = { onDeleteTask(task.id) },
                    )
                    if (idx < completedTasks.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: OxygenTask,
    today: String,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val isOverdue = !task.done && task.d.isNotBlank() && task.d < today
    val priorityPrefix = when (task.p) {
        "High" -> "🔴 "
        "Low" -> "🟢 "
        else -> ""
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OxygenCheckbox(
            checked = task.done,
            onToggle = onToggle,
            contentDescription = if (task.done) "Mark ${task.t} incomplete" else "Mark ${task.t} complete",
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                text = task.t,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                ),
                color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            val meta = buildString {
                append(priorityPrefix)
                append(task.cat)
                if (task.d.isNotBlank()) append(" · ${task.d}")
                if (isOverdue) append(" · overdue")
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = if (isOverdue) OxygenBad else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Delete ${task.t}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
