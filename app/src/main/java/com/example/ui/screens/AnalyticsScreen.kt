package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.MUSCLE_AREAS
import com.example.data.OxygenState
import com.example.data.dayOfWeekIndex
import com.example.data.hitArea
import com.example.data.lastNDays
import com.example.data.monthDayLabel
import com.example.data.shortDayLabel
import com.example.ui.components.HorizontalBarItem
import com.example.ui.components.OxygenActivityHeatmap
import com.example.ui.components.OxygenBarChart
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenHorizontalBars
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.OxygenStatCard
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenAmber
import com.example.ui.theme.OxygenOk
import com.example.ui.theme.OxygenOrange
import com.example.ui.theme.OxygenRoseChart
import com.example.ui.theme.OxygenSky

@Composable
fun AnalyticsScreen(
    state: OxygenState,
    backupMessage: String,
    onSetRange: (Int) -> Unit,
    onExportFile: () -> Unit,
    onImportFile: () -> Unit,
    onRestoreText: (String) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val range = state.rng
    val days = remember(range) { lastNDays(range) }
    val daySet = remember(days) { days.toSet() }
    val labels = remember(days) { if (range > 14) days.map { monthDayLabel(it) } else days.map { shortDayLabel(it) } }

    fun tDone(d: String) = state.tasks.count { it.doneOn == d }
    fun hDone(d: String) = state.habits.count { (it.log[d] ?: 0) > 0 }
    fun wMin(d: String) = state.workouts.filter { it.d == d }.sumOf { it.m }

    val tasksDone = days.sumOf(::tDone)
    val habitCheckIns = days.sumOf(::hDone)
    val habitPct = if (state.habits.isNotEmpty()) (habitCheckIns * 100f / (state.habits.size * range)).toInt() else 0
    val workoutMins = days.sumOf(::wMin)
    val workoutSessions = state.workouts.filter { it.d in daySet }.map { it.d }.toSet().size
    val phoneLogs = days.mapNotNull { state.phone[it] }
    val avgPhone = if (phoneLogs.isNotEmpty()) phoneLogs.average().toInt() else 0
    val journalDays = days.count { !state.journal[it].isNullOrBlank() }
    val moodLogs = days.mapNotNull { state.mood[it] }
    val avgMood = if (moodLogs.isNotEmpty()) "%.1f".format(moodLogs.average()) else "–"
    val lovedMins = state.loved.sumOf { p -> p.log.filter { it.d in daySet }.sumOf { it.m } }
    val lovedHours = "%.1f h".format(lovedMins / 60f)

    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val dowScores = IntArray(7)
    days.forEach { d -> dowScores[dayOfWeekIndex(d)] += tDone(d) + hDone(d) }
    val maxDow = dowScores.maxOrNull() ?: 0
    val mostActiveDay = if (maxDow > 0) dayNames[dowScores.indexOf(maxDow)] else "–"

    val areaBars = MUSCLE_AREAS.mapNotNull { area ->
        val mins = state.workouts.filter { hitArea(it.a, area) && it.d in daySet }.sumOf { it.m }
        if (mins > 0) HorizontalBarItem(area, mins.toFloat(), "$mins min") else null
    }.sortedByDescending { it.value }

    val categoryMap = mutableMapOf<String, IntArray>()
    state.tasks.forEach { task ->
        val arr = categoryMap.getOrPut(task.cat) { intArrayOf(0, 0) }
        arr[1]++
        if (task.done) arr[0]++
    }
    val categoryBars = categoryMap.entries.map { (k, v) ->
        val pct = if (v[1] > 0) v[0] * 100f / v[1] else 0f
        HorizontalBarItem(k, pct, "${v[0]}/${v[1]}")
    }

    val habitBars = state.habits.map { h ->
        val c = days.count { (h.log[it] ?: 0) > 0 }
        val pct = c * 100f / range
        HorizontalBarItem(h.n, pct, "${pct.toInt()}%")
    }

    val heatmapScores = remember(state.tasks, state.habits, state.workouts, state.journal) {
        lastNDays(84).map { d ->
            tDone(d) + hDone(d) + (if (wMin(d) > 0) 1 else 0) + (if (!state.journal[d].isNullOrBlank()) 1 else 0)
        }
    }

    var pasteJson by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(title = "Analytics", subtitle = "Real numbers from what you’ve logged.")

        // Range buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 30, 90).forEach { n ->
                if (n == range) {
                    OxygenPrimaryButton("$n days", onClick = { onSetRange(n) })
                } else {
                    OxygenSecondaryButton("$n days", onClick = { onSetRange(n) })
                }
            }
        }

        // 8 KPI cards (4 rows of 2)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OxygenStatCard("Tasks done", "$tasksDone", "in $range days", modifier = Modifier.weight(1f))
            OxygenStatCard("Habit consistency", "$habitPct%", "$habitCheckIns check-ins", modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OxygenStatCard("Workouts", "$workoutSessions", "$workoutMins min", modifier = Modifier.weight(1f))
            OxygenStatCard("Avg phone", "$avgPhone min", "goal ${state.goal}", modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OxygenStatCard("Journal days", "$journalDays", "of $range", modifier = Modifier.weight(1f))
            OxygenStatCard("Avg mood", avgMood, "1 to 5", modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OxygenStatCard("Time with loved ones", lovedHours, modifier = Modifier.weight(1f))
            OxygenStatCard("Most active day", mostActiveDay, "tasks + habits", modifier = Modifier.weight(1f))
        }

        // 5 Bar Charts
        OxygenCard {
            Text("Tasks completed", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenBarChart(days.map(::tDone), labels, style.accent)
        }
        OxygenCard {
            Text("Habits completed", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenBarChart(days.map(::hDone), labels, OxygenOk)
        }
        OxygenCard {
            Text("Workout minutes", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenBarChart(days.map(::wMin), labels, OxygenOrange)
        }
        OxygenCard {
            Text("Phone minutes", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenBarChart(days.map { state.phone[it] ?: 0 }, labels, OxygenRoseChart)
        }
        OxygenCard {
            Text("Mood", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenBarChart(days.map { state.mood[it] ?: 0 }, labels, OxygenAmber)
        }

        // 3 Horizontal comparison charts
        OxygenCard {
            Text("Workout minutes by body area", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenHorizontalBars(areaBars, OxygenOrange)
        }
        OxygenCard {
            Text("Tasks by category (done / total)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenHorizontalBars(categoryBars, OxygenSky)
        }
        OxygenCard {
            Text("Habit consistency", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenHorizontalBars(habitBars, OxygenOk)
        }

        // 12-week heatmap
        OxygenCard {
            Text("Activity, last 12 weeks", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            OxygenActivityHeatmap(scores = heatmapScores)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Each square is a day. Darker means more done.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Backup & Restore
        OxygenCard {
            Text("Backup", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your data is stored on this device (two copies, for safety). Download a backup file now and then.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OxygenPrimaryButton("⬇ Export JSON", onClick = onExportFile, modifier = Modifier.weight(1f))
                OxygenSecondaryButton("⬆ Import file", onClick = onImportFile, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = pasteJson,
                onValueChange = { pasteJson = it },
                placeholder = { Text("Or paste backup JSON here to restore…") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = style.accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OxygenSecondaryButton(
                text = "Restore from text",
                onClick = {
                    if (pasteJson.isNotBlank()) {
                        onRestoreText(pasteJson)
                    }
                },
            )
            if (backupMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = backupMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = style.accent,
                )
            }
        }
    }
}
