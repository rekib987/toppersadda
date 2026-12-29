package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MistakeNoteEntity
import com.example.ui.components.PillTag
import com.example.ui.components.formatExamDateShort
import com.example.ui.theme.StudyPalette

private enum class MistakeFilter(val label: String) {
    TO_REVIEW("To Review"),
    MASTERED("Mastered"),
    ALL("All"),
}

@Composable
fun MistakeNotebookScreen(
    mistakes: List<MistakeNoteEntity>,
    onToggleMastered: (Long, Boolean) -> Unit,
    onSavePersonalNote: (Long, String) -> Unit,
    onDeleteMistake: (Long) -> Unit,
    onClearMastered: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    var statusFilter by remember { mutableStateOf(MistakeFilter.TO_REVIEW) }
    var selectedSubject by remember { mutableStateOf("All") }
    var noteTarget by remember { mutableStateOf<MistakeNoteEntity?>(null) }

    val subjects = remember(mistakes) {
        listOf("All") + mistakes.map { it.subject }.distinct().sorted()
    }
    val toReviewCount = remember(mistakes) { mistakes.count { !it.isMastered } }
    val masteredCount = remember(mistakes) { mistakes.count { it.isMastered } }
    val masteryProgress = if (mistakes.isEmpty()) 0f else masteredCount.toFloat() / mistakes.size.toFloat()

    val filteredMistakes = remember(mistakes, statusFilter, selectedSubject) {
        mistakes.filter { item ->
            val matchesStatus = when (statusFilter) {
                MistakeFilter.TO_REVIEW -> !item.isMastered
                MistakeFilter.MASTERED -> item.isMastered
                MistakeFilter.ALL -> true
            }
            val matchesSubject = selectedSubject == "All" || item.subject == selectedSubject
            matchesStatus && matchesSubject
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("mistake_back_btn"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back from Mistake Notebook",
                            )
                        }
                        Column {
                            Text(
                                text = "Mistake Notebook",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Wrong answers from mocks, auto-saved for revision",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (masteredCount > 0) {
                        IconButton(
                            onClick = {
                                onClearMastered()
                                Toast.makeText(context, "Cleared mastered mistakes", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("mistake_clear_mastered_btn"),
                        ) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "Clear mastered mistakes",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            // Summary Progress Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF9F1239),
                                    Color(0xFFBE123C),
                                    Color(0xFF6D28D9),
                                )
                            )
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NotebookStatBox(
                                value = "$toReviewCount",
                                label = "To Review",
                                modifier = Modifier.weight(1f),
                            )
                            NotebookStatBox(
                                value = "$masteredCount",
                                label = "Mastered",
                                modifier = Modifier.weight(1f),
                            )
                            NotebookStatBox(
                                value = "${mistakes.size}",
                                label = "Total Saved",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (mistakes.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Mastery Progress",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f),
                                    )
                                    Text(
                                        text = "${(masteryProgress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = StudyPalette.SunGold,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { masteryProgress },
                                    color = StudyPalette.SunGold,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                )
                            }
                        }
                    }
                }
            }

            // Status Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MistakeFilter.entries.forEach { filter ->
                            val active = statusFilter == filter
                            val count = when (filter) {
                                MistakeFilter.TO_REVIEW -> toReviewCount
                                MistakeFilter.MASTERED -> masteredCount
                                MistakeFilter.ALL -> mistakes.size
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                shadowElevation = if (active) 2.dp else 1.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { statusFilter = filter }
                                    .testTag("mistake_filter_${filter.name.lowercase()}"),
                            ) {
                                Text(
                                    text = "${filter.label} ($count)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }

                    if (subjects.size > 2) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            subjects.forEach { subj ->
                                val active = selectedSubject == subj
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedSubject = subj },
                                ) {
                                    Text(
                                        text = subj,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) MaterialTheme.colorScheme.onSecondaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Empty State or Mistake Cards
            if (filteredMistakes.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (mistakes.isEmpty()) Icons.Default.AutoStories else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = when {
                                    mistakes.isEmpty() -> "No mistakes saved yet!"
                                    statusFilter == MistakeFilter.TO_REVIEW -> "All caught up — zero pending mistakes!"
                                    else -> "Nothing matches this filter yet."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (mistakes.isEmpty()) {
                                    "Take any timed mock test or AI quiz. Every wrong answer will automatically appear here with its solution so you never repeat it."
                                } else {
                                    "Switch filters above or take another mock test to keep sharpening weak spots."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(filteredMistakes, key = { it.id }) { mistake ->
                    MistakeNoteCard(
                        mistake = mistake,
                        onToggleMastered = {
                            onToggleMastered(mistake.id, !mistake.isMastered)
                        },
                        onEditNote = { noteTarget = mistake },
                        onDelete = {
                            onDeleteMistake(mistake.id)
                            Toast.makeText(context, "Removed from Mistake Notebook", Toast.LENGTH_SHORT).show()
                        },
                    )
                }
            }
        }
    }

    noteTarget?.let { target ->
        PersonalMistakeNoteDialog(
            mistake = target,
            onDismiss = { noteTarget = null },
            onSave = { updatedNote ->
                onSavePersonalNote(target.id, updatedNote)
                noteTarget = null
                Toast.makeText(context, "Revision note saved!", Toast.LENGTH_SHORT).show()
            },
        )
    }
}

@Composable
private fun NotebookStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MistakeNoteCard(
    mistake: MistakeNoteEntity,
    onToggleMastered: () -> Unit,
    onEditNote: () -> Unit,
    onDelete: () -> Unit,
) {
    val subjectColor = StudyPalette.forSubject(mistake.subject)
    val accentBorder = if (mistake.isMastered) StudyPalette.ChemistryGreen else StudyPalette.BiologyRose

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, accentBorder.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top badges + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    PillTag(
                        text = mistake.subject,
                        containerColor = StudyPalette.softForSubject(mistake.subject),
                        contentColor = subjectColor,
                    )
                    if (mistake.wrongCount > 1) {
                        PillTag(
                            text = "Missed ${mistake.wrongCount}×",
                            containerColor = StudyPalette.BiologySoft,
                            contentColor = StudyPalette.BiologyRose,
                        )
                    }
                    if (mistake.isMastered) {
                        PillTag(
                            text = "Mastered",
                            containerColor = StudyPalette.ChemistrySoft,
                            contentColor = StudyPalette.ChemistryGreen,
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete mistake",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Question + source
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = mistake.questionText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${mistake.testTitle} • ${formatExamDateShort(mistake.lastMissedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Wrong vs Correct answers
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudyPalette.BiologySoft.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Your pick: ${mistake.userAnswerText}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF9F1239),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudyPalette.ChemistrySoft.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Correct: ${mistake.correctAnswerText}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            // Explanation
            if (mistake.explanation.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = mistake.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Personal Memory Trick / Note
            if (mistake.personalNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "MY REVISION NOTE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = mistake.personalNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onEditNote,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (mistake.personalNote.isBlank()) "Add Note" else "Edit Note", maxLines = 1)
                }
                Button(
                    onClick = onToggleMastered,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mistake.isMastered) MaterialTheme.colorScheme.surfaceVariant
                        else StudyPalette.ChemistryGreen,
                        contentColor = if (mistake.isMastered) MaterialTheme.colorScheme.onSurfaceVariant
                        else Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (mistake.isMastered) Icons.Default.Replay else Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (mistake.isMastered) "Review Again" else "Mastered", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PersonalMistakeNoteDialog(
    mistake: MistakeNoteEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var noteText by remember(mistake.id) { mutableStateOf(mistake.personalNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Personal Revision Note", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Jot down why you missed this or a formula/trick to remember it forever.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("e.g. Check sign convention for concave mirror!") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mistake_personal_note_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteText) },
                modifier = Modifier.testTag("mistake_save_note_btn"),
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
