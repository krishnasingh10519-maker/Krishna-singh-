package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EXERCISES_BY_AREA
import com.example.data.MUSCLE_AREAS
import com.example.data.OxygenState
import com.example.data.WORKOUT_TYPES
import com.example.data.calcWorkoutStreak
import com.example.data.daysBetween
import com.example.data.formatDate
import com.example.data.hitArea
import com.example.data.lastNDays
import com.example.data.parseDate
import com.example.data.shortDayLabel
import com.example.data.todayStr
import com.example.ui.components.HorizontalBarItem
import com.example.ui.components.InteractiveMuscleMap
import com.example.ui.components.OxygenBarChart
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenDropdownField
import com.example.ui.components.OxygenHorizontalBars
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.OxygenStatCard
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenOrange
import com.example.ui.theme.OxygenSky
import com.example.viewmodel.RestTimerState
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FitnessScreen(
    state: OxygenState,
    selectedArea: String,
    bodyView: String,
    flexMuscle: String?,
    restTimer: RestTimerState,
    onSelectArea: (String) -> Unit,
    onSetBodyView: (String) -> Unit,
    onSetWorkoutGoal: (Int) -> Unit,
    onAddWorkout: (name: String, minutes: Int, area: String, type: String, sets: Int, reps: Int, kg: Double, date: String) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onStartTimer: (Int) -> Unit,
    onStopTimer: () -> Unit,
) {
    val style = LocalOxygenStyle.current
    val context = LocalContext.current
    val today = todayStr()
    val w7 = remember(today) { lastNDays(7) }
    val w14 = remember(today) { lastNDays(14) }
    val w30 = remember(today) { lastNDays(30) }
    val w7Set = remember(w7) { w7.toSet() }
    val w30Set = remember(w30) { w30.toSet() }

    fun count30(area: String) = state.workouts.count { hitArea(it.a, area) && it.d in w30Set }
    fun heat(area: String): Float = (0.07f + (count30(area) * 0.2f).coerceAtMost(0.93f))

    val weekWorkouts = state.workouts.filter { it.d in w7Set }
    val weekSessions = weekWorkouts.map { it.d }.toSet().size
    val weekMinutes = weekWorkouts.sumOf { it.m }
    val weekVolume = weekWorkouts.sumOf { (it.s * it.r * it.k).toInt() }
    val streak = calcWorkoutStreak(state.workouts)

    val areaHistory = state.workouts.filter { hitArea(it.a, selectedArea) }
    val lastDate = areaHistory.maxOfOrNull { it.d }
    val daysAgo = lastDate?.let { daysBetween(it, today).coerceAtLeast(0) }
    val statusText = when {
        daysAgo == null -> "Not trained yet"
        daysAgo == 0 -> "Worked today 🔥"
        daysAgo < 3 -> "Recovering · ${daysAgo}d ago"
        else -> "Ready · rested ${daysAgo}d"
    }
    val bestKg = areaHistory.maxOfOrNull { it.k } ?: 0.0
    val areaMins30 = areaHistory.filter { it.d in w30Set }.sumOf { it.m }

    // PRs
    val prMap = mutableMapOf<String, Double>()
    state.workouts.forEach { w ->
        if (w.k > 0.0 && w.k > (prMap[w.n] ?: 0.0)) prMap[w.n] = w.k
    }
    val prs = prMap.entries.sortedByDescending { it.value }.take(5).map {
        HorizontalBarItem(it.key, it.value.toFloat(), "${it.value.let { v -> if (v % 1.0 == 0.0) v.toInt().toString() else "%.1f".format(v) }} kg")
    }

    // Time by type
    val typeMap = mutableMapOf<String, Int>()
    state.workouts.filter { it.d in w30Set }.forEach { w ->
        val t = w.t.ifBlank { "Strength" }
        typeMap[t] = (typeMap[t] ?: 0) + w.m
    }
    val typeBars = typeMap.entries.sortedByDescending { it.value }.map {
        HorizontalBarItem(it.key, it.value.toFloat(), "${it.value} min")
    }

    // Log form state
    var exName by remember { mutableStateOf("") }
    var exType by remember { mutableStateOf("Strength") }
    var setsText by remember { mutableStateOf("") }
    var repsText by remember { mutableStateOf("") }
    var kgText by remember { mutableStateOf("") }
    var minText by remember { mutableStateOf("") }
    var workoutDate by remember { mutableStateOf(today) }

    fun pickDate() {
        val cal = Calendar.getInstance()
        parseDate(workoutDate)?.let { cal.time = it }
        DatePickerDialog(
            context,
            { _, y, m, d ->
                cal.set(y, m, d)
                workoutDate = formatDate(cal.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Fitness",
            subtitle = "Tap a muscle to select it. Colour shows how much you trained it in the last 30 days.",
        )

        // 4 KPI Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OxygenStatCard(
                title = "Sessions this week",
                value = "$weekSessions/${state.wgoal}",
                progressPercent = weekSessions * 100f / state.wgoal.coerceAtLeast(1),
                subtitle = "Goal ${state.wgoal}/week",
                modifier = Modifier.weight(1f),
            )
            OxygenStatCard(
                title = "Minutes (7d)",
                value = "$weekMinutes",
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OxygenStatCard(
                title = "Volume (7d)",
                value = "$weekVolume kg",
                subtitle = "sets × reps × kg",
                modifier = Modifier.weight(1f),
            )
            OxygenStatCard(
                title = "Workout streak",
                value = "$streak days",
                modifier = Modifier.weight(1f),
            )
        }

        // Interactive Front/Back Muscle Map
        OxygenCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (bodyView == "front") {
                    OxygenPrimaryButton("Front", onClick = { onSetBodyView("front") })
                } else {
                    OxygenSecondaryButton("Front", onClick = { onSetBodyView("front") })
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (bodyView == "back") {
                    OxygenPrimaryButton("Back", onClick = { onSetBodyView("back") })
                } else {
                    OxygenSecondaryButton("Back", onClick = { onSetBodyView("back") })
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            InteractiveMuscleMap(
                bodyView = bodyView,
                selectedArea = selectedArea,
                flexMuscle = flexMuscle,
                heatForArea = ::heat,
                onSelectArea = onSelectArea,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = selectedArea,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = style.accent,
                )
                val bestStr = if (bestKg > 0) " · best ${if (bestKg % 1.0 == 0.0) bestKg.toInt() else bestKg} kg" else ""
                Text(
                    text = "${count30(selectedArea)} sessions · $areaMins30 min (30 days)$bestStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Log workout card
        OxygenCard {
            Text(
                text = "Log workout ($selectedArea)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EXERCISES_BY_AREA[selectedArea].orEmpty().forEach { ex ->
                    OxygenSecondaryButton(
                        text = ex,
                        onClick = { exName = ex },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = exName,
                    onValueChange = { exName = it },
                    placeholder = { Text("Exercise name") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("workout_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                OxygenDropdownField(
                    label = "Type",
                    options = WORKOUT_TYPES,
                    selected = exType,
                    onSelect = { exType = it },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                NumericInput(setsText, { setsText = it }, "Sets", Modifier.weight(1f))
                NumericInput(repsText, { repsText = it }, "Reps", Modifier.weight(1f))
                NumericInput(kgText, { kgText = it }, "Kg", Modifier.weight(1f), decimal = true)
                NumericInput(minText, { minText = it }, "Min*", Modifier.weight(1f).testTag("workout_min_input"))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OxygenSecondaryButton(text = workoutDate, onClick = ::pickDate)
                OxygenPrimaryButton(
                    text = "+ Log workout",
                    onClick = {
                        val m = minText.toIntOrNull() ?: 0
                        if (exName.isNotBlank() && m > 0) {
                            onAddWorkout(
                                exName,
                                m,
                                selectedArea,
                                exType,
                                setsText.toIntOrNull() ?: 0,
                                repsText.toIntOrNull() ?: 0,
                                kgText.toDoubleOrNull() ?: 0.0,
                                workoutDate,
                            )
                            exName = ""
                            setsText = ""
                            repsText = ""
                            kgText = ""
                            minText = ""
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("workout_log_button"),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "*Minutes required. Sets, reps and kg are optional.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // All muscles chip grid
        OxygenCard {
            Text(
                text = "All muscles",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MUSCLE_AREAS.forEach { area ->
                    val isSel = area == selectedArea
                    val c = count30(area)
                    OxygenSecondaryButton(
                        text = "$area $c",
                        selected = isSel,
                        onClick = { onSelectArea(area) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // 14-day workout minutes chart
        OxygenCard {
            Text(
                text = "Minutes, last 14 days",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            val mins14 = w14.map { d -> state.workouts.filter { it.d == d }.sumOf { it.m } }
            OxygenBarChart(
                values = mins14,
                labels = w14.map { shortDayLabel(it) },
                barColor = OxygenOrange,
            )
        }

        // Personal Records & Rest Timer
        OxygenCard {
            Text(
                text = "Personal records",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            OxygenHorizontalBars(items = prs, barColor = OxygenOrange)
            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Rest timer",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val timerText = when {
                restTimer.running -> "${restTimer.secondsLeft / 60}:${(restTimer.secondsLeft % 60).toString().padStart(2, '0')}"
                restTimer.finished -> "Go! 💪"
                else -> "–"
            }
            Text(
                text = timerText,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                color = if (restTimer.finished) style.accent else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                listOf(30, 60, 90, 120).forEach { sec ->
                    OxygenSecondaryButton(
                        text = "${sec}s",
                        onClick = { onStartTimer(sec) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (restTimer.running) {
                    OxygenSecondaryButton(
                        text = "Stop",
                        onClick = onStopTimer,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    )
                }
            }
        }

        // Time by type
        OxygenCard {
            Text(
                text = "Time by type (30 days)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            OxygenHorizontalBars(items = typeBars, barColor = OxygenSky)
        }

        // Recent workouts
        OxygenCard {
            Text(
                text = "Recent workouts",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            val recent = state.workouts.reversed().take(10)
            if (recent.isEmpty()) {
                Text(
                    text = "No workouts yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                recent.forEachIndexed { idx, w ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = w.n,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            val meta = buildString {
                                append("${w.a} · ${w.t.ifBlank { "Strength" }} · ${w.m} min")
                                if (w.s > 0) append(" · ${w.s}×${w.r}")
                                if (w.k > 0.0) append(" @ ${if (w.k % 1.0 == 0.0) w.k.toInt() else w.k} kg")
                                append(" · ${w.d}")
                            }
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDeleteWorkout(w.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Delete ${w.n}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    if (idx < recent.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    decimal: Boolean = false,
) {
    val style = LocalOxygenStyle.current
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            val filtered = if (decimal) next.filter { it.isDigit() || it == '.' } else next.filter { it.isDigit() }
            onValueChange(filtered)
        },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = style.accent,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
    )
}
