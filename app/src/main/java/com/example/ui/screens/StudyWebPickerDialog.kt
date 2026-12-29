package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.PillTag
import com.example.ui.components.StudySyllabusCatalog
import com.example.ui.theme.StudyPalette

@Composable
fun StudyWebPickerDialog(
    studentClass: String,
    initialGoogleMode: Boolean = false,
    onDismiss: () -> Unit,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit,
) {
    val syllabus = remember(studentClass) {
        StudySyllabusCatalog.subjectsForClass(studentClass)
    }
    var selectedSubjectIndex by remember(studentClass) { mutableIntStateOf(0) }
    val activeSubject = syllabus.getOrElse(selectedSubjectIndex) { syllabus.first() }
    var selectedChapter by remember(activeSubject.subject) {
        mutableStateOf(activeSubject.chapters.first())
    }
    var isGoogleMode by remember(initialGoogleMode) { mutableStateOf(initialGoogleMode) }
    var selectedResourceType by remember { mutableStateOf(StudySyllabusCatalog.googleResourceTypes.first()) }
    var selectedLectureType by remember { mutableStateOf("One-Shot") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        PillTag(
                            text = studentClass,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = if (isGoogleMode) "Google Study Material" else "Study Web Mode",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }

                Text(
                    text = "Choose your subject and chapter first — no random direct videos, only what you want to study.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Mode Switch: YouTube Lectures vs Google Study Material
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(false to "YouTube Lectures", true to "Google Notes & PDFs").forEach { (googleTab, label) ->
                        val active = isGoogleMode == googleTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) {
                                        if (googleTab) Color(0xFF0F766E) else Color(0xFFDC2626)
                                    } else Color.Transparent
                                )
                                .clickable { isGoogleMode = googleTab }
                                .padding(vertical = 10.dp)
                                .testTag(if (googleTab) "study_web_mode_google" else "study_web_mode_youtube"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Step 1: Subject Picker
                Text(
                    text = "1. Select Subject",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    syllabus.forEachIndexed { index, item ->
                        val selected = index == selectedSubjectIndex
                        val color = StudyPalette.forSubject(item.subject)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) color else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedSubjectIndex = index }
                                .testTag("study_web_subject_${item.subject}"),
                        ) {
                            Text(
                                text = item.subject,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                // Step 2: Chapter Picker
                Text(
                    text = "2. Select Chapter (${activeSubject.subject})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeSubject.chapters.chunked(1).forEach { row ->
                        val chapter = row.first()
                        val selected = chapter == selectedChapter
                        val accent = StudyPalette.forSubject(activeSubject.subject)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accent else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { selectedChapter = chapter },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = chapter,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selected) {
                                    PillTag(
                                        text = "Selected",
                                        containerColor = accent,
                                        contentColor = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                // Step 3: Resource Type / Lecture Type
                if (isGoogleMode) {
                    Text(
                        text = "3. Google Material Type",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StudySyllabusCatalog.googleResourceTypes.forEach { type ->
                            val selected = selectedResourceType == type
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) Color(0xFF0F766E) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedResourceType = type },
                            ) {
                                Text(
                                    text = type,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "3. Lecture Format",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("One-Shot", "Revision", "PYQ Solution", "Full Lecture").forEach { format ->
                            val selected = selectedLectureType == format
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) Color(0xFF18181B) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedLectureType = format },
                            ) {
                                Text(
                                    text = format,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }

                // Launch Action
                Button(
                    onClick = {
                        val url = if (isGoogleMode) {
                            StudySyllabusCatalog.buildGoogleStudyMaterialUrl(
                                studentClass = studentClass,
                                subject = activeSubject.subject,
                                chapter = selectedChapter,
                                resourceType = selectedResourceType,
                            )
                        } else {
                            StudySyllabusCatalog.buildYouTubeSearchUrl(
                                studentClass = studentClass,
                                subject = activeSubject.subject,
                                chapter = selectedChapter,
                                lectureType = selectedLectureType,
                            )
                        }
                        onDismiss()
                        onOpenInAppMedia(
                            InAppMediaRequest(
                                title = if (isGoogleMode) "$selectedChapter • $selectedResourceType" else "$selectedChapter • $selectedLectureType",
                                subtitle = "$studentClass • ${activeSubject.subject}",
                                url = url,
                                forceWebMode = true,
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isGoogleMode) Color(0xFF0F766E) else Color(0xFFDC2626),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("launch_study_web_btn"),
                ) {
                    Icon(
                        imageVector = if (isGoogleMode) Icons.Default.Search else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isGoogleMode) "Find on Google in EasyPass" else "Find Chapter Videos",
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
fun GoogleStudyMaterialCard(
    studentClass: String,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit,
) {
    val syllabus = remember(studentClass) { StudySyllabusCatalog.subjectsForClass(studentClass) }
    var selectedSubjectIndex by remember(studentClass) { mutableIntStateOf(0) }
    val activeSubject = syllabus.getOrElse(selectedSubjectIndex) { syllabus.first() }
    var selectedChapter by remember(activeSubject.subject) { mutableStateOf(activeSubject.chapters.first()) }
    var selectedType by remember { mutableStateOf(StudySyllabusCatalog.googleResourceTypes.first()) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0F766E), Color(0xFF0369A1))
                )
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Study Material from Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
                PillTag(
                    text = studentClass,
                    containerColor = Color.White.copy(alpha = 0.22f),
                    contentColor = Color.White,
                )
            }
            Text(
                text = "Pick subject, chapter & material type to find notes PDFs, PYQs, NCERT solutions & formula sheets inside EasyPass.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f),
            )

            // Subject Chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                syllabus.forEachIndexed { idx, subj ->
                    val selected = idx == selectedSubjectIndex
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedSubjectIndex = idx },
                    ) {
                        Text(
                            text = subj.subject,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color(0xFF0F766E) else Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            // Chapter Chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                activeSubject.chapters.forEach { chapter ->
                    val selected = chapter == selectedChapter
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Color(0xFF18181B) else Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedChapter = chapter },
                    ) {
                        Text(
                            text = chapter,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Material Type Chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StudySyllabusCatalog.googleResourceTypes.forEach { type ->
                    val selected = type == selectedType
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) StudyPalette.SunGold else Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedType = type },
                    ) {
                        Text(
                            text = type,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color(0xFF1E1B4B) else Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val url = StudySyllabusCatalog.buildGoogleStudyMaterialUrl(
                        studentClass = studentClass,
                        subject = activeSubject.subject,
                        chapter = selectedChapter,
                        resourceType = selectedType,
                    )
                    onOpenInAppMedia(
                        InAppMediaRequest(
                            title = "$selectedChapter • $selectedType",
                            subtitle = "Google • $studentClass • ${activeSubject.subject}",
                            url = url,
                            forceWebMode = true,
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF0F766E),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("google_study_material_search_btn"),
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Search $selectedType on Google", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
