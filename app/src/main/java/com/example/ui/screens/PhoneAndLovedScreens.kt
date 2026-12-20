package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.OxygenState
import com.example.data.daysSinceLast
import com.example.data.lastNDays
import com.example.data.shortDayLabel
import com.example.data.todayStr
import com.example.ui.components.OxygenBarChart
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle

@Composable
fun PhoneUsageScreen(
    state: OxygenState,
    onSavePhone: (minutes: Int?, goal: Int?) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val today = todayStr()
    val week = remember(today) { lastNDays(7) }
    val loggedValues = week.mapNotNull { state.phone[it] }
    val avg = if (loggedValues.isNotEmpty()) loggedValues.average().toInt() else 0

    var minInput by remember(state.phone[today]) {
        mutableStateOf(state.phone[today]?.toString().orEmpty())
    }
    var goalInput by remember(state.goal) {
        mutableStateOf(state.goal.toString())
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Phone usage",
            subtitle = "Enter your daily screen time from your phone’s Digital Wellbeing settings.",
        )

        OxygenCard {
            Text(
                text = "Today",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = minInput,
                    onValueChange = { minInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Minutes today") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("phone_minutes_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Daily goal") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.width(108.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OxygenPrimaryButton(
                text = "Save",
                onClick = { onSavePhone(minInput.toIntOrNull(), goalInput.toIntOrNull()) },
                modifier = Modifier.testTag("phone_save_button"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            val status = if (avg > state.goal) "(above goal)" else "(within goal)"
            Text(
                text = "7-day average: $avg min $status",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        OxygenCard {
            Text(
                text = "Last 7 days (min)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OxygenBarChart(
                values = week.map { state.phone[it] ?: 0 },
                labels = week.map { shortDayLabel(it) },
                barColor = style.accent,
            )
        }
    }
}

@Composable
fun LovedOnesScreen(
    state: OxygenState,
    onAddLovedOne: (String) -> Unit,
    onLogTime: (String, Int) -> Unit,
    onDeleteLovedOne: (String) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val currentMonth = todayStr().take(7)
    var nameInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Loved ones",
            subtitle = "Quality time with the people who matter.",
        )

        OxygenCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = { Text("Name (e.g. Mom)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("loved_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                OxygenPrimaryButton(
                    text = "+ Add",
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onAddLovedOne(nameInput)
                            nameInput = ""
                        }
                    },
                    modifier = Modifier.testTag("loved_add_button"),
                )
            }
        }

        if (state.loved.isEmpty()) {
            OxygenCard {
                Text(
                    text = "Add family or close friends to track quality time together.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            state.loved.forEach { person ->
                val days = daysSinceLast(person)
                val monthMinutes = person.log.filter { it.d.take(7) == currentMonth }.sumOf { it.m }
                var minDraft by remember(person.id) { mutableStateOf("30") }

                OxygenCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = person.n,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { onDeleteLovedOne(person.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Delete ${person.n}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = when (days) {
                            null -> "No time logged yet"
                            0 -> "Spent time today"
                            else -> "$days days since last time together"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$monthMinutes min this month",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = minDraft,
                            onValueChange = { minDraft = it.filter { c -> c.isDigit() } },
                            label = { Text("Min") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.width(96.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = style.accent,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            ),
                        )
                        OxygenPrimaryButton(
                            text = "Log time",
                            onClick = {
                                val m = minDraft.toIntOrNull() ?: 0
                                if (m > 0) onLogTime(person.id, m)
                            },
                        )
                    }
                }
            }
        }
    }
}
