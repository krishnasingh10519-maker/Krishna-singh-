package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.OxygenState
import com.example.data.calcHabitStreak
import com.example.data.lastNDays
import com.example.data.todayStr
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenOk

@Composable
fun HabitsScreen(
    state: OxygenState,
    onAddHabit: (String) -> Unit,
    onToggleHabitToday: (String) -> Unit,
    onDeleteHabit: (String) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val today = todayStr()
    val week = remember(today) { lastNDays(7) }
    var newHabit by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        ScreenHeader(title = "Habits", subtitle = "Consistency over intensity.")
        OxygenCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newHabit,
                    onValueChange = { newHabit = it },
                    placeholder = { Text("New habit…") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("habit_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                OxygenPrimaryButton(
                    text = "+ Add",
                    onClick = {
                        if (newHabit.isNotBlank()) {
                            onAddHabit(newHabit)
                            newHabit = ""
                        }
                    },
                    modifier = Modifier.testTag("habit_add_button"),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            if (state.habits.isEmpty()) {
                Text(
                    text = "No habits yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                state.habits.forEachIndexed { idx, habit ->
                    val doneToday = (habit.log[today] ?: 0) > 0
                    val streak = calcHabitStreak(habit)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.n,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "🔥 $streak-day streak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (doneToday) {
                                OxygenPrimaryButton(
                                    text = "Done ✓",
                                    onClick = { onToggleHabitToday(habit.id) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                )
                            } else {
                                OxygenSecondaryButton(
                                    text = "Mark done",
                                    onClick = { onToggleHabitToday(habit.id) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                            IconButton(onClick = { onDeleteHabit(habit.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Delete ${habit.n}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        // 7-day dot matrix
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            week.forEach { d ->
                                val logged = (habit.log[d] ?: 0) > 0
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (logged) OxygenOk
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                                        ),
                                )
                            }
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = "Last 7 days",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (idx < state.habits.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
