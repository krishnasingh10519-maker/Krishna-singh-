package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OxygenState
import com.example.data.daysBetween
import com.example.data.displayTodayHeader
import com.example.data.lastNDays
import com.example.data.shortDayLabel
import com.example.data.todayStr
import com.example.ui.components.OxygenBarChart
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenProgressRing
import com.example.ui.components.OxygenStatCard
import com.example.ui.theme.LocalOxygenStyle
import com.example.viewmodel.OxygenRoute
import java.util.Calendar

@Composable
fun DashboardScreen(
    state: OxygenState,
    onQuickAddTask: (String) -> Unit,
    onNavigate: (OxygenRoute) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val today = todayStr()
    val week = remember(today) { lastNDays(7) }
    val weekSet = remember(week) { week.toSet() }

    val openCount = state.tasks.count { !it.done }
    val doneCount = state.tasks.size - openCount
    val habitsDone = state.habits.count { (it.log[today] ?: 0) > 0 }
    val habitsTotal = state.habits.size

    val parts = (if (state.tasks.isNotEmpty()) 1 else 0) + (if (habitsTotal > 0) 1 else 0)
    val taskRatio = if (state.tasks.isNotEmpty()) doneCount.toFloat() / state.tasks.size else 0f
    val habitRatio = if (habitsTotal > 0) habitsDone.toFloat() / habitsTotal else 0f
    val progressScore = (((taskRatio + habitRatio) / parts.coerceAtLeast(1)) * 100f).toInt()

    val weekSessions = state.workouts.filter { it.d in weekSet }.map { it.d }.toSet().size
    val phoneToday = state.phone[today]
    val upcomingEvents = state.events
        .filter { it.d >= today }
        .sortedBy { it.d }
        .take(5)

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    val greetingTitle = if (state.name.isNotBlank()) "$greeting, ${state.name}" else greeting

    val needsBackup = state.hasUserData() && (
        state.lastBackup.isNullOrBlank() || daysBetween(state.lastBackup, today) > 7
    )

    var quickTask by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero card with gradient and conic progress ring
        val heroShape = RoundedCornerShape(20.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(heroShape)
                .background(Brush.linearGradient(listOf(style.accent, style.accentDeep)))
                .border(1.dp, Color.White.copy(alpha = 0.25f), heroShape)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OxygenProgressRing(percent = progressScore)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greetingTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayTodayHeader(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.92f),
                )
                Text(
                    text = "Today’s progress across tasks and habits",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.80f),
                )
            }
        }

        // Backup reminder banner
        if (needsBackup) {
            val bannerShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bannerShape)
                    .background(style.accent.copy(alpha = 0.16f))
                    .border(1.dp, style.accent.copy(alpha = 0.6f), bannerShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Backup,
                    contentDescription = "Backup reminder",
                    tint = style.accent,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Time for a backup file to keep your progress safe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                OxygenPrimaryButton(
                    text = "Back up",
                    onClick = { onNavigate(OxygenRoute.ANALYTICS) },
                    modifier = Modifier.testTag("dashboard_backup_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        // Quick add task bar
        OxygenCard(contentPadding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = quickTask,
                    onValueChange = { quickTask = it },
                    placeholder = { Text("Quick add a task for today…") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_task_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                OxygenPrimaryButton(
                    text = "+ Add",
                    onClick = {
                        if (quickTask.isNotBlank()) {
                            onQuickAddTask(quickTask)
                            quickTask = ""
                        }
                    },
                    modifier = Modifier.testTag("quick_task_add_button"),
                )
            }
        }

        // 4 KPI Cards (2x2 grid on mobile)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OxygenStatCard(
                title = "Tasks done",
                value = "$doneCount/${state.tasks.size}",
                progressPercent = if (state.tasks.isNotEmpty()) doneCount * 100f / state.tasks.size else 0f,
                modifier = Modifier.weight(1f),
            )
            OxygenStatCard(
                title = "Habits today",
                value = "$habitsDone/$habitsTotal",
                progressPercent = if (habitsTotal > 0) habitsDone * 100f / habitsTotal else 0f,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OxygenStatCard(
                title = "Workouts this week",
                value = "$weekSessions/${state.wgoal}",
                progressPercent = weekSessions * 100f / state.wgoal.coerceAtLeast(1),
                modifier = Modifier.weight(1f),
            )
            OxygenStatCard(
                title = "Phone today",
                value = if (phoneToday != null) "$phoneToday min" else "–",
                subtitle = "Goal ${state.goal} min",
                modifier = Modifier.weight(1f),
            )
        }

        // 7-day tasks completed chart
        OxygenCard {
            Text(
                text = "Tasks completed, last 7 days",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))
            val chartValues = week.map { day -> state.tasks.count { it.doneOn == day } }
            OxygenBarChart(
                values = chartValues,
                labels = week.map { shortDayLabel(it) },
                barColor = style.accent,
            )
        }

        // Upcoming events card
        OxygenCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Event,
                    contentDescription = "Upcoming events",
                    tint = style.accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Upcoming events",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (upcomingEvents.isEmpty()) {
                Text(
                    text = "Nothing scheduled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                upcomingEvents.forEachIndexed { idx, ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = ev.t,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ev.d,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (idx < upcomingEvents.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${state.journal.size} journal entries · ${state.loved.size} loved ones tracked",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
