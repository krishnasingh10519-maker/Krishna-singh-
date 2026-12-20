package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ANIMATION_STYLES
import com.example.data.CARD_STYLES
import com.example.data.OXYGEN_PALETTES
import com.example.data.OxygenState
import com.example.data.TASK_CATEGORIES
import com.example.data.TASK_PRIORITIES
import com.example.data.THEME_MODES
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenDropdownField
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenBad

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: OxygenState,
    snapshotCount: Int,
    confirmKey: String?,
    onSetName: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSetPalette: (String) -> Unit,
    onSetAnimStyle: (String) -> Unit,
    onSetCardStyle: (String) -> Unit,
    onSetCelebrations: (Boolean) -> Unit,
    onReplayAnimations: () -> Unit,
    onSetWorkoutGoal: (Int) -> Unit,
    onSetPhoneGoal: (Int) -> Unit,
    onSetDefaultCategory: (String) -> Unit,
    onSetDefaultPriority: (String) -> Unit,
    onExportFile: () -> Unit,
    onClearCompleted: () -> Unit,
    onEraseAll: () -> Unit,
) {
    val style = LocalOxygenStyle.current
    var nameDraft by remember(state.name) { mutableStateOf(state.name) }
    var wGoalDraft by remember(state.wgoal) { mutableStateOf(state.wgoal.toString()) }
    var pGoalDraft by remember(state.goal) { mutableStateOf(state.goal.toString()) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Settings",
            subtitle = "Change how Oxygen OS looks and works. Changes save automatically.",
        )

        // Profile
        OxygenCard {
            Text("Profile", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            SettingsRow("Your name", "Shown in the dashboard greeting") {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it.take(30)
                        onSetName(nameDraft)
                    },
                    placeholder = { Text("Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.width(150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }
        }

        // Appearance
        OxygenCard {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            SettingsRow("Mode", "Auto follows your phone") {
                OxygenDropdownField(
                    label = "",
                    options = THEME_MODES.map { it.replaceFirstChar(Char::uppercase) },
                    selected = (state.theme ?: "auto").replaceFirstChar(Char::uppercase),
                    onSelect = { onSetThemeMode(it.lowercase()) },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Animation style", "How screens and charts move") {
                OxygenDropdownField(
                    label = "",
                    options = ANIMATION_STYLES,
                    selected = state.anim.replaceFirstChar(Char::uppercase),
                    onSelect = onSetAnimStyle,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Card style", "Soft, Glass, Flat or Outline") {
                OxygenDropdownField(
                    label = "",
                    options = CARD_STYLES,
                    selected = state.card.replaceFirstChar(Char::uppercase),
                    onSelect = onSetCardStyle,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Celebrations", "Confetti when you finish things") {
                OxygenDropdownField(
                    label = "",
                    options = listOf("On", "Off"),
                    selected = if (state.conf) "On" else "Off",
                    onSelect = { onSetCelebrations(it == "On") },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Preview", "Replay the animations") {
                OxygenSecondaryButton("▶ Play", onClick = onReplayAnimations)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Color theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val activePal = state.pal ?: "Maroon"
                OXYGEN_PALETTES.forEach { pal ->
                    val isSel = pal.name.equals(activePal, ignoreCase = true)
                    val swatchColor = if (style.isDark) pal.primaryDark else pal.primaryLight
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(swatchColor.copy(alpha = if (isSel) 0.24f else 0.10f))
                            .border(if (isSel) 2.dp else 1.dp, if (isSel) swatchColor else MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                            .clickable { onSetPalette(pal.name) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(swatchColor),
                        )
                        Text(
                            text = pal.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Goals
        OxygenCard {
            Text("Goals", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            SettingsRow("Workouts per week", "Between 1 and 7") {
                OutlinedTextField(
                    value = wGoalDraft,
                    onValueChange = {
                        val d = it.filter(Char::isDigit).take(1)
                        wGoalDraft = d
                        d.toIntOrNull()?.let(onSetWorkoutGoal)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.width(84.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Phone limit per day", "In minutes") {
                OutlinedTextField(
                    value = pGoalDraft,
                    onValueChange = {
                        val d = it.filter(Char::isDigit).take(4)
                        pGoalDraft = d
                        d.toIntOrNull()?.let(onSetPhoneGoal)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.width(96.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }
        }

        // New task defaults
        OxygenCard {
            Text("New task defaults", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            SettingsRow("Category", "Pre-selected when adding a task") {
                OxygenDropdownField("", TASK_CATEGORIES, state.defCat, onSetDefaultCategory)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Priority", "Pre-selected when adding a task") {
                OxygenDropdownField("", TASK_PRIORITIES, state.defPri, onSetDefaultPriority)
            }
        }

        // Data management
        OxygenCard {
            Text("Your data", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            SettingsRow("Backup file", "Download everything to keep it safe") {
                OxygenPrimaryButton("⬇ Download", onClick = onExportFile)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow("Clear completed tasks", "Removes tasks you have ticked off") {
                OxygenSecondaryButton("Clear", onClick = onClearCompleted)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsRow(
                "Erase all data",
                "Deletes tasks, habits, journal, workouts and more. Download a backup first.",
            ) {
                OxygenPrimaryButton(
                    text = if (confirmKey == "reset") "Tap to erase" else "Erase",
                    containerColor = OxygenBad,
                    onClick = onEraseAll,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "$snapshotCount saved snapshots · Oxygen OS v5",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        control()
    }
}
