package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.ChapterRevisionNote
import com.example.data.content.ChapterRevisionNotesCatalog
import com.example.data.content.FormulaItem
import com.example.ui.components.PillTag
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudyPalette

private enum class NotesViewMode(val label: String, val testTag: String) {
    NOTES("Full Notes", "notes_mode_full"),
    FORMULAS("Formula Sheet", "notes_mode_formulas"),
}

@Composable
fun RevisionNotesContent(
    studentClass: String = "AHSEC Board",
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeClassBucket by remember(studentClass) {
        mutableStateOf(ChapterRevisionNotesCatalog.resolveNoteBucketForClass(studentClass))
    }
    var selectedSubject by remember(activeClassBucket) { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var viewMode by remember { mutableStateOf(NotesViewMode.NOTES) }
    var expandedIds by remember(activeClassBucket) {
        val firstId = ChapterRevisionNotesCatalog.notesForClass(activeClassBucket).firstOrNull()?.id
        mutableStateOf(if (firstId != null) setOf(firstId) else emptySet())
    }

    val subjectFilters = remember(activeClassBucket) {
        ChapterRevisionNotesCatalog.subjectFiltersForClass(activeClassBucket)
    }

    val subjectNotes = remember(activeClassBucket, selectedSubject) {
        ChapterRevisionNotesCatalog.notesForClassAndSubject(activeClassBucket, selectedSubject)
    }

    val filteredNotes = remember(subjectNotes, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            subjectNotes
        } else {
            subjectNotes.filter { note ->
                note.chapterTitle.contains(q, ignoreCase = true) ||
                    note.subject.contains(q, ignoreCase = true) ||
                    note.revisionSummary.any { it.contains(q, ignoreCase = true) } ||
                    note.formulas.any {
                        it.label.contains(q, ignoreCase = true) ||
                            it.expression.contains(q, ignoreCase = true) ||
                            it.note.contains(q, ignoreCase = true)
                    } ||
                    note.keyTermsOrLaws.any { it.contains(q, ignoreCase = true) }
            }
        }
    }

    val totalFormulasShown = remember(filteredNotes) {
        filteredNotes.sumOf { it.formulas.size }
    }
    val allExpanded = filteredNotes.isNotEmpty() && filteredNotes.all { it.id in expandedIds }

    val heroAccent = if (selectedSubject == "All") {
        MaterialTheme.colorScheme.primary
    } else {
        StudyPalette.forSubject(selectedSubject)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("revision_notes_section"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero Banner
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
                                heroAccent,
                                heroAccent.copy(alpha = 0.85f),
                                StudyPalette.DeepNavy,
                            )
                        )
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PillTag(
                            text = "${activeClassBucket.uppercase()} • ${if (selectedSubject == "All") "ALL" else selectedSubject.uppercase()}",
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = "${filteredNotes.size} Ch • $totalFormulasShown eq.",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = StudyPalette.SunGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    Text(
                        text = if (selectedSubject == "All") {
                            "$activeClassBucket Notes & Formula Sheets"
                        } else {
                            "${ChapterRevisionNotesCatalog.displayLabel(selectedSubject)} Notes & Formulas"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        text = if (activeClassBucket == "AHSEC Board") {
                            "Every chapter of Physics, Chemistry, Math & Biology distilled into rapid notes, key equations, and exam traps."
                        } else {
                            "Matched $activeClassBucket Science & Maths revision notes, key formulas, and exam traps."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }
        }

        // Search Input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Search chapter, formula, law or reaction...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = heroAccent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("revision_notes_search"),
            )
        }

        // Class Bucket Switcher Pills (Class 6, 7, 8, 9, 10, Class 12/AHSEC)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ChapterRevisionNotesCatalog.classBuckets.forEach { bucket ->
                    val selected = activeClassBucket == bucket
                    val label = if (bucket == "AHSEC Board") "Class 12 / AHSEC" else bucket
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) StudyPalette.DeepNavy else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeClassBucket = bucket }
                            .testTag("notes_class_${bucket.replace(" ", "_").lowercase()}"),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Subject Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                subjectFilters.forEach { subj ->
                    val selected = selectedSubject == subj
                    val count = ChapterRevisionNotesCatalog.countForClassAndSubject(activeClassBucket, subj)
                    val label = ChapterRevisionNotesCatalog.displayLabel(subj)
                    val chipColor = if (subj == "All") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        StudyPalette.forSubject(subj)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) chipColor else MaterialTheme.colorScheme.surface,
                        shadowElevation = if (selected) 3.dp else 1.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedSubject = subj
                                val firstId = ChapterRevisionNotesCatalog.notesForClassAndSubject(activeClassBucket, subj).firstOrNull()?.id
                                expandedIds = if (firstId != null) setOf(firstId) else emptySet()
                            }
                            .testTag("notes_subject_${label.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White.copy(alpha = 0.88f) else chipColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Mode Toggle: Full Notes | Formula Sheet + Expand/Collapse All
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    NotesViewMode.entries.forEach { mode ->
                        val selected = viewMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) heroAccent else Color.Transparent)
                                .clickable { viewMode = mode }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag(mode.testTag),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (mode == NotesViewMode.NOTES) Icons.Default.MenuBook else Icons.Default.Functions,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                if (viewMode == NotesViewMode.NOTES && filteredNotes.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            expandedIds = if (allExpanded) {
                                emptySet()
                            } else {
                                filteredNotes.map { it.id }.toSet()
                            }
                        },
                        modifier = Modifier.testTag("notes_expand_all_btn"),
                    ) {
                        Icon(
                            imageVector = if (allExpanded) Icons.Default.UnfoldLess else Icons.Default.UnfoldMore,
                            contentDescription = if (allExpanded) "Collapse all chapters" else "Expand all chapters",
                            tint = heroAccent,
                        )
                    }
                }
            }
        }

        if (filteredNotes.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "No chapters match \"$searchQuery\"",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Try searching for Gauss, Nernst, Integrals, DNA, or switch subjects above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = { searchQuery = "" },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Clear Search")
                        }
                    }
                }
            }
        } else {
            val grouped = filteredNotes.groupBy { it.subject }
            grouped.forEach { (subjectName, chapters) ->
                if (selectedSubject == "All") {
                    item(key = "notes_header_${viewMode.name}_$subjectName") {
                        val accent = StudyPalette.forSubject(subjectName)
                        val soft = StudyPalette.softForSubject(subjectName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Text(
                                    text = subjectName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent,
                                )
                            }
                            PillTag(
                                text = "${chapters.size} chapters",
                                containerColor = soft,
                                contentColor = accent,
                            )
                        }
                    }
                }

                items(
                    items = chapters,
                    key = { "${viewMode.name}_${it.id}" },
                ) { note ->
                    if (viewMode == NotesViewMode.NOTES) {
                        ExpandableChapterNoteCard(
                            note = note,
                            expanded = note.id in expandedIds || searchQuery.isNotBlank(),
                            onToggle = {
                                expandedIds = if (note.id in expandedIds) {
                                    expandedIds - note.id
                                } else {
                                    expandedIds + note.id
                                }
                            },
                            onCopy = { copyChapterNote(context, note) },
                            onShare = { shareChapterNote(context, note) },
                        )
                    } else {
                        CompactFormulaSheetCard(
                            note = note,
                            onCopy = { copyChapterNote(context, note) },
                            onShare = { shareChapterNote(context, note) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableChapterNoteCard(
    note: ChapterRevisionNote,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    val accent = StudyPalette.forSubject(note.subject)
    val soft = StudyPalette.softForSubject(note.subject)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (expanded) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = accent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(22.dp),
                    )
                } else {
                    Modifier
                }
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row (always clickable)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("chapter_note_header_${note.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(soft),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = note.chapterNumber.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = note.chapterTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PillTag(
                            text = "${note.weightage} Yield",
                            containerColor = soft,
                            contentColor = accent,
                        )
                        Text(
                            text = "${note.formulas.size} formulas • ${note.revisionSummary.size} points",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse ${note.chapterTitle}" else "Expand ${note.chapterTitle}",
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMedium)) + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Concise Revision Summary Bullets
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "KEY REVISION NOTES",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                        )
                        note.revisionSummary.forEach { bullet ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    // Formula & Key Equations Sheet
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "FORMULA & EQUATION SHEET",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                        )
                        note.formulas.forEach { formula ->
                            FormulaEntryBox(formula = formula, accent = accent)
                        }
                    }

                    // Key Laws / NCERT Facts
                    if (note.keyTermsOrLaws.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = StudyPalette.EnglishAmber,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Must-Know Highlights",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                note.keyTermsOrLaws.forEach { fact ->
                                    Text(
                                        text = "• $fact",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    // Exam Traps Warning Box
                    if (note.examTraps.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudyPalette.BiologySoft.copy(alpha = 0.78f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = StudyPalette.BiologyRose,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Exam Traps to Avoid",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF881337),
                                    )
                                }
                                note.examTraps.forEach { trap ->
                                    Text(
                                        text = "• $trap",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF881337),
                                    )
                                }
                            }
                        }
                    }

                    // Action Row: Copy & Share Chapter Sheet
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.testTag("copy_note_${note.id}"),
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copy ${note.chapterTitle} notes and formulas",
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("share_note_${note.id}"),
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share ${note.chapterTitle} notes and formulas",
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFormulaSheetCard(
    note: ChapterRevisionNote,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    val accent = StudyPalette.forSubject(note.subject)
    val soft = StudyPalette.softForSubject(note.subject)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PillTag(
                        text = "Ch ${note.chapterNumber}",
                        containerColor = soft,
                        contentColor = accent,
                    )
                    Text(
                        text = note.chapterTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCopy) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy ${note.chapterTitle} formulas",
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share ${note.chapterTitle} formulas",
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            note.formulas.forEach { formula ->
                FormulaEntryBox(formula = formula, accent = accent)
            }
        }
    }
}

@Composable
private fun FormulaEntryBox(
    formula: FormulaItem,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formula.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (formula.note.isNotBlank()) {
                    Text(
                        text = formula.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = formula.expression,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
        }
    }
}

private fun copyChapterNote(context: Context, note: ChapterRevisionNote) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(note.chapterTitle, note.toShareableText()))
    Toast.makeText(context, "Copied Ch ${note.chapterNumber}: ${note.chapterTitle}", Toast.LENGTH_SHORT).show()
}

private fun shareChapterNote(context: Context, note: ChapterRevisionNote) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${note.subject} Ch ${note.chapterNumber}: ${note.chapterTitle}")
        putExtra(Intent.EXTRA_TEXT, note.toShareableText())
    }
    context.startActivity(Intent.createChooser(intent, "Share Revision Sheet"))
}
