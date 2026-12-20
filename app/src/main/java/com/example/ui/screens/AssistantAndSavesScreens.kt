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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OxygenState
import com.example.data.ProgressSnapshot
import com.example.data.formatDateTime
import com.example.data.generateAssistantTips
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenBad

@Composable
fun AssistantScreen(state: OxygenState) {
    val style = LocalOxygenStyle.current
    val tips = remember(state) { generateAssistantTips(state) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Assistant",
            subtitle = "Smart suggestions computed directly from your tasks, habits, workouts, and journal.",
        )

        OxygenCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                tips.forEach { tip ->
                    val stripeColor = if (tip.isWarning) OxygenBad else style.accent
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(42.dp)
                                .background(stripeColor, RoundedCornerShape(99.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tip.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = stripeColor,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tip.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavesScreen(
    snapshots: List<ProgressSnapshot>,
    confirmKey: String?,
    summaryFor: (String) -> String,
    onSaveSnapshot: (String) -> Unit,
    onRestoreSnapshot: (ProgressSnapshot) -> Unit,
    onDeleteSnapshot: (String) -> Unit,
) {
    val style = LocalOxygenStyle.current
    var labelInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = "Saved progress",
            subtitle = "Each save is a snapshot you can go back to. The last 20 are kept, with an automatic daily save.",
        )

        OxygenCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { labelInput = it },
                    placeholder = { Text("Name this save (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
                OxygenPrimaryButton(
                    text = "Save now",
                    onClick = {
                        onSaveSnapshot(labelInput)
                        labelInput = ""
                    },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            if (snapshots.isEmpty()) {
                Text(
                    text = "No saves yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                snapshots.forEachIndexed { idx, snap ->
                    val isConfirming = confirmKey == "snap_${snap.id}"
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = snap.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${formatDateTime(snap.at)} · ${summaryFor(snap.data)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            OxygenSecondaryButton(
                                text = if (isConfirming) "Tap to confirm" else "Restore",
                                selected = isConfirming,
                                onClick = { onRestoreSnapshot(snap) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            )
                            IconButton(onClick = { onDeleteSnapshot(snap.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Delete ${snap.label}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    if (idx < snapshots.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
