package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CALISTHENICS_SKILLS
import com.example.data.CalisthenicsRoutine
import com.example.data.MUSCLE_AREAS
import com.example.data.OxygenState
import com.example.data.WEEK_DAYS
import com.example.ui.components.AnimatedExerciseDemo
import com.example.ui.components.EXERCISE_ANIMS
import com.example.ui.components.HorizontalBarItem
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenCheckbox
import com.example.ui.components.OxygenDropdownField
import com.example.ui.components.OxygenHorizontalBars
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenProgressBar
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.REFERENCE_ARTS
import com.example.ui.components.ReferenceFormCanvas
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalisthenicsScreen(
    state: OxygenState,
    onToggleSkillStep: (String, Int) -> Unit,
    onSelectWeek: (Int) -> Unit,
    onAddWeek: (copy: Boolean) -> Unit,
    onRenameWeek: (String) -> Unit,
    onDeleteWeek: () -> Unit,
    onSetPlanDayText: (Int, String) -> Unit,
    onTogglePlanDayDone: (Int) -> Unit,
    onAddRoutine: () -> Unit,
    onUpdateRoutine: (id: String, name: String?, minutes: Int?, area: String?) -> Unit,
    onAddRoutineItem: (String, String) -> Unit,
    onDeleteRoutineItem: (String, Int) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onLogRoutine: (CalisthenicsRoutine) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val totalSteps = CALISTHENICS_SKILLS.sumOf { it.steps.size }
    val unlockedSteps = CALISTHENICS_SKILLS.sumOf { (state.cal[it.name] ?: 0).coerceIn(0, it.steps.size) }
    val activeWeek = state.plan.getOrNull(state.pw.coerceIn(0, (state.plan.size - 1).coerceAtLeast(0)))

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Calisthenics",
            subtitle = "Tap a step to mark it unlocked. Tap the last unlocked step again to undo it.",
        )

        // Overall skill chart
        OxygenCard {
            Text(
                text = "Skill chart · $unlockedSteps/$totalSteps steps",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OxygenProgressBar(percent = if (totalSteps > 0) unlockedSteps * 100f / totalSteps else 0f)
            Spacer(modifier = Modifier.height(12.dp))
            val bars = CALISTHENICS_SKILLS.map { skill ->
                val lv = (state.cal[skill.name] ?: 0).coerceIn(0, skill.steps.size)
                val pct = (lv * 100f / skill.steps.size)
                HorizontalBarItem(skill.name, pct, "${pct.toInt()}%")
            }
            OxygenHorizontalBars(items = bars, barColor = style.accent)
        }

        // Progressions
        OxygenCard {
            Text(
                text = "Progressions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CALISTHENICS_SKILLS.forEachIndexed { idx, skill ->
                val lv = state.cal[skill.name] ?: 0
                val pct = (lv * 100f / skill.steps.size).toInt()
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = skill.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        skill.steps.forEachIndexed { stepIdx, stepName ->
                            val unlocked = stepIdx < lv
                            if (unlocked) {
                                OxygenPrimaryButton(
                                    text = stepName,
                                    onClick = { onToggleSkillStep(skill.name, stepIdx) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                )
                            } else {
                                OxygenSecondaryButton(
                                    text = stepName,
                                    onClick = { onToggleSkillStep(skill.name, stepIdx) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
                if (idx < CALISTHENICS_SKILLS.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                }
            }
        }

        // Weekly schedule planner
        OxygenCard {
            Text(
                text = "Weekly schedule",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                state.plan.forEachIndexed { idx, w ->
                    if (idx == state.pw) {
                        OxygenPrimaryButton(
                            text = w.n,
                            onClick = { onSelectWeek(idx) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        )
                    } else {
                        OxygenSecondaryButton(
                            text = w.n,
                            onClick = { onSelectWeek(idx) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
                OxygenSecondaryButton(
                    text = "+ Week",
                    onClick = { onAddWeek(false) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                )
            }
            if (activeWeek != null) {
                Spacer(modifier = Modifier.height(10.dp))
                var weekNameDraft by remember(activeWeek.id, activeWeek.n) { mutableStateOf(activeWeek.n) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = weekNameDraft,
                        onValueChange = {
                            weekNameDraft = it
                            onRenameWeek(it)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = style.accent,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    )
                    OxygenSecondaryButton("Copy", onClick = { onAddWeek(true) })
                    OxygenSecondaryButton("Delete", onClick = onDeleteWeek)
                }
                Spacer(modifier = Modifier.height(10.dp))
                val pickOptions = state.routines.map { it.n } + "Rest"
                WEEK_DAYS.forEachIndexed { dayIdx, dayName ->
                    val currentText = activeWeek.days.getOrElse(dayIdx) { "" }
                    val isDone = activeWeek.done.getOrElse(dayIdx) { false }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(38.dp),
                        )
                        OutlinedTextField(
                            value = currentText,
                            onValueChange = { onSetPlanDayText(dayIdx, it) },
                            placeholder = { Text("Rest or routine") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = style.accent,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            ),
                        )
                        OxygenDropdownField(
                            label = "",
                            options = pickOptions,
                            selected = "Pick",
                            onSelect = { onSetPlanDayText(dayIdx, it) },
                        )
                        OxygenCheckbox(
                            checked = isDone,
                            onToggle = { onTogglePlanDayDone(dayIdx) },
                            contentDescription = "Mark $dayName complete",
                        )
                    }
                }
            }
        }

        // Animated Exercise Demos
        Text(
            text = "Exercise demos (tap to pause)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
        )
        EXERCISE_ANIMS.forEach { spec ->
            OxygenCard {
                AnimatedExerciseDemo(spec = spec)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = spec.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = spec.cue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Reference Drawings
        Text(
            text = "Reference drawings",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
        )
        REFERENCE_ARTS.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { ref ->
                    OxygenCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                        ReferenceFormCanvas(kind = ref.kind)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ref.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ref.cue,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // My routines
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "My routines",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            OxygenPrimaryButton(text = "+ New routine", onClick = onAddRoutine)
        }

        state.routines.forEach { routine ->
            var rName by remember(routine.id, routine.n) { mutableStateOf(routine.n) }
            var rMin by remember(routine.id, routine.m) { mutableStateOf(routine.m.toString()) }
            var newItem by remember(routine.id) { mutableStateOf("") }

            OxygenCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = rName,
                        onValueChange = {
                            rName = it
                            onUpdateRoutine(routine.id, it, null, null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.3f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = style.accent,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    )
                    OutlinedTextField(
                        value = rMin,
                        onValueChange = {
                            val d = it.filter { ch -> ch.isDigit() }
                            rMin = d
                            d.toIntOrNull()?.let { m -> onUpdateRoutine(routine.id, null, m, null) }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.width(68.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = style.accent,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    )
                    OxygenDropdownField(
                        label = "Area",
                        options = MUSCLE_AREAS,
                        selected = routine.a,
                        onSelect = { onUpdateRoutine(routine.id, null, null, it) },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (routine.items.isEmpty()) {
                    Text(
                        text = "No exercises yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    routine.items.forEachIndexed { idx, ex ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = ex,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { onDeleteRoutineItem(routine.id, idx) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove $ex",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (idx < routine.items.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newItem,
                        onValueChange = { newItem = it },
                        placeholder = { Text("Add exercise, e.g. Pull-ups 3×6") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = style.accent,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    )
                    OxygenSecondaryButton(
                        text = "+ Add",
                        onClick = {
                            if (newItem.isNotBlank()) {
                                onAddRoutineItem(routine.id, newItem)
                                newItem = ""
                            }
                        },
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OxygenPrimaryButton(
                        text = "✓ Log routine",
                        onClick = { onLogRoutine(routine) },
                        modifier = Modifier.weight(1f),
                    )
                    OxygenSecondaryButton(
                        text = "Remove routine",
                        onClick = { onDeleteRoutine(routine.id) },
                    )
                }
            }
        }
    }
}
