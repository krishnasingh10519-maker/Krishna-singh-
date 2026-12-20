package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MOOD_EMOJIS
import com.example.data.OxygenState
import com.example.data.todayStr
import com.example.ui.components.OxygenCard
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSecondaryButton
import com.example.ui.components.ScreenHeader
import com.example.ui.theme.LocalOxygenStyle

@Composable
fun JournalScreen(
    state: OxygenState,
    journalDate: String,
    onOpenDate: (String) -> Unit,
    onSetMood: (Int, String) -> Unit,
    onSaveJournal: (String) -> Unit,
) {
    val style = LocalOxygenStyle.current
    val today = todayStr()
    var draft by remember(journalDate, state.journal[journalDate]) {
        mutableStateOf(state.journal[journalDate].orEmpty())
    }
    LaunchedEffect(journalDate) {
        draft = state.journal[journalDate].orEmpty()
    }
    val selectedMood = state.mood[journalDate] ?: 0
    val pastKeys = state.journal.keys.sortedDescending()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(title = "Journal", subtitle = "Thoughts, ideas and reflections.")

        OxygenCard {
            Text(
                text = journalDate + if (journalDate == today) " (today)" else "",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MOOD_EMOJIS.forEachIndexed { idx, emoji ->
                    val moodVal = idx + 1
                    OxygenSecondaryButton(
                        text = emoji,
                        selected = selectedMood == moodVal,
                        onClick = { onSetMood(moodVal, draft) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("What did you learn today?") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp)
                    .testTag("journal_text_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = style.accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OxygenPrimaryButton(
                    text = "Save entry",
                    onClick = { onSaveJournal(draft) },
                    modifier = Modifier.testTag("journal_save_button"),
                )
                if (journalDate != today) {
                    OxygenSecondaryButton(
                        text = "Back to today",
                        onClick = { onOpenDate(today) },
                    )
                }
            }
        }

        OxygenCard {
            Text(
                text = "Past entries",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (pastKeys.isEmpty()) {
                Text(
                    text = "No entries yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                pastKeys.forEachIndexed { idx, k ->
                    val preview = state.journal[k].orEmpty().replace('\n', ' ')
                    val mEmoji = state.mood[k]?.let { MOOD_EMOJIS.getOrNull(it - 1) }?.plus(" ") ?: ""
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$mEmoji$k",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = preview,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OxygenSecondaryButton(
                            text = "Open",
                            onClick = { onOpenDate(k) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    if (idx < pastKeys.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
