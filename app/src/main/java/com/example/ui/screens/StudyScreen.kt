package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.RevisionVideo
import com.example.data.content.RevisionVideosCatalog
import com.example.data.content.VideoCategory
import com.example.data.local.PreferencesManager.SavedDocEntry
import com.example.ui.components.CustomStudyVideo
import com.example.ui.components.PillTag
import com.example.ui.components.PlayAnyVideoBannerCard
import com.example.ui.components.PlayAnyVideoDialog
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.glassWidget

enum class StudyInitialTab {
    VIDEOS,
    DOCS,
    CARDS,
}

private enum class StudySubTab(val label: String, val testTag: String) {
    VIDEOS("Videos", "segment_videos"),
    DOCS("Docs", "segment_docs"),
    CARDS("Notes", "segment_flashcards"),
}

private enum class NotesOrCardsMode(val label: String, val testTag: String) {
    NOTES("Notes & Sheets", "subtab_notes_sheets"),
    CARDS("Flip Cards (30)", "subtab_flip_cards"),
}

@Composable
fun StudyScreen(
    studentClass: String,
    initialTab: StudyInitialTab = StudyInitialTab.VIDEOS,
    onResetInitialFlag: () -> Unit,
    routineCheckedIds: Set<String>,
    masteredFlashcardIds: Set<String>,
    recentCustomVideos: List<CustomStudyVideo> = emptyList(),
    recentDocuments: List<SavedDocEntry> = emptyList(),
    onToggleRoutine: (String, Boolean) -> Unit,
    onToggleFlashcardMastered: (String) -> Unit,
    onResetFlashcardsMastery: (Set<String>) -> Unit,
    onAddRecentCustomVideo: (String, String) -> Unit = { _, _ -> },
    onRemoveRecentCustomVideo: (String) -> Unit = {},
    onOpenDocument: (OpenedDocumentRequest) -> Unit = {},
    onRemoveRecentDocument: (String) -> Unit = {},
    onEditProfile: () -> Unit,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit,
) {
    var activeSubTab by remember(initialTab) {
        mutableStateOf(
            when (initialTab) {
                StudyInitialTab.VIDEOS -> StudySubTab.VIDEOS
                StudyInitialTab.DOCS -> StudySubTab.DOCS
                StudyInitialTab.CARDS -> StudySubTab.CARDS
            }
        )
    }
    if (initialTab != StudyInitialTab.VIDEOS) {
        onResetInitialFlag()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            // Header + 3-Way Glass Segmented Switch (Videos | Docs | Notes)
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (activeSubTab) {
                            StudySubTab.VIDEOS -> "Study Videos"
                            StudySubTab.DOCS -> "PDF & Documents"
                            StudySubTab.CARDS -> "Notes & Formulas"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    PillTag(
                        text = studentClass,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassWidget(shape = RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StudySubTab.entries.forEach { tab ->
                        val selected = activeSubTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { activeSubTab = tab }
                                .padding(vertical = 10.dp)
                                .testTag(tab.testTag),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            when (activeSubTab) {
                StudySubTab.VIDEOS -> RevisionAndOneShotVideosContent(
                    studentClass = studentClass,
                    recentCustomVideos = recentCustomVideos,
                    onAddRecentCustomVideo = onAddRecentCustomVideo,
                    onRemoveRecentCustomVideo = onRemoveRecentCustomVideo,
                    onEditProfile = onEditProfile,
                    onOpenInAppMedia = onOpenInAppMedia,
                )
                StudySubTab.DOCS -> DocumentsLibraryContent(
                    recentDocuments = recentDocuments,
                    onPickAndOpenDocument = onOpenDocument,
                    onOpenRecent = { entry ->
                        onOpenDocument(
                            OpenedDocumentRequest(
                                uri = entry.uri,
                                name = entry.name,
                                mimeType = entry.mimeType,
                                sizeBytes = entry.sizeBytes,
                            )
                        )
                    },
                    onRemoveRecent = onRemoveRecentDocument,
                    extraSectionSlot = {
                        GoogleStudyMaterialCard(
                            studentClass = studentClass,
                            onOpenInAppMedia = onOpenInAppMedia,
                        )
                    },
                )
                StudySubTab.CARDS -> {
                    var innerMode by remember { mutableStateOf(NotesOrCardsMode.NOTES) }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            NotesOrCardsMode.entries.forEach { mode ->
                                val selected = innerMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                        .clickable { innerMode = mode }
                                        .padding(vertical = 10.dp)
                                        .testTag(mode.testTag),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        when (innerMode) {
                            NotesOrCardsMode.NOTES -> RevisionNotesContent(studentClass = studentClass)
                            NotesOrCardsMode.CARDS -> FormulaFlashcardsContent(
                                masteredIds = masteredFlashcardIds,
                                onToggleMastered = onToggleFlashcardMastered,
                                onResetSubjectMastery = onResetFlashcardsMastery,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionAndOneShotVideosContent(
    studentClass: String,
    recentCustomVideos: List<CustomStudyVideo>,
    onAddRecentCustomVideo: (String, String) -> Unit,
    onRemoveRecentCustomVideo: (String) -> Unit,
    onEditProfile: () -> Unit,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(VideoCategory.REVISION) }
    var selectedSubject by remember { mutableStateOf("All") }
    var showPlayAnyDialog by remember { mutableStateOf(false) }

    val revisionCount = remember(selectedSubject) {
        RevisionVideosCatalog.countCombinedForCategory(VideoCategory.REVISION, selectedSubject)
    }
    val oneShotCount = remember(selectedSubject) {
        RevisionVideosCatalog.countCombinedForCategory(VideoCategory.ONE_SHOT, selectedSubject)
    }
    val groupedVideos = remember(studentClass, selectedSubject, selectedCategory) {
        RevisionVideosCatalog.groupedVideosForCategory(
            studentClass = studentClass,
            subjectFilter = selectedSubject,
            category = selectedCategory,
        )
    }
    val totalDisplayed = remember(groupedVideos) {
        groupedVideos.sumOf { it.second.size }
    }

    if (showPlayAnyDialog) {
        PlayAnyVideoDialog(
            studentClass = studentClass,
            onDismiss = { showPlayAnyDialog = false },
            onPlay = { request, saveEntry ->
                showPlayAnyDialog = false
                onAddRecentCustomVideo(saveEntry.title, saveEntry.url)
                onOpenInAppMedia(request)
            },
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero banner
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
                                Color(0xFF991B1B),
                                Color(0xFFDC2626),
                                Color(0xFF18181B),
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
                            text = if (selectedSubject == "All") "ALL SUBJECTS • $studentClass" else "${selectedSubject.uppercase()} • ALL",
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onEditProfile() }
                                .testTag("change_class_for_videos_btn"),
                        ) {
                            Text(
                                text = "Change Class",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                    Text(
                        text = if (selectedSubject == "All") {
                            "All YouTube Revision & One-Shot Videos"
                        } else {
                            "$selectedSubject ${selectedCategory.label} Videos"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        text = "Combined by Physics, Chemistry, Math & Biology — tap any subject to see every ${selectedCategory.label.lowercase()} video from YouTube.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }
        }

        // 2-Part Toggle: Revision vs One-Shot
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val parts = listOf(
                    Triple(VideoCategory.REVISION, "Revision ($revisionCount)", "video_part_revision"),
                    Triple(VideoCategory.ONE_SHOT, "One-Shot ($oneShotCount)", "video_part_oneshot"),
                )
                parts.forEach { (category, label, tag) ->
                    val selected = selectedCategory == category
                    val activeColor = if (category == VideoCategory.REVISION) {
                        Color(0xFFDC2626)
                    } else {
                        Color(0xFF18181B)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) activeColor else Color.Transparent)
                            .clickable { selectedCategory = category }
                            .padding(vertical = 12.dp)
                            .testTag(tag),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Subject Filter Chips (Combined by Subject across both Revision & One-Shot)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RevisionVideosCatalog.subjectFilters.forEach { subj ->
                    val count = remember(selectedCategory, subj) {
                        RevisionVideosCatalog.countCombinedForCategory(selectedCategory, subj)
                    }
                    if (subj == "All" || count > 0) {
                        val selected = selectedSubject == subj
                        val chipColor = when (subj) {
                            "All" -> MaterialTheme.colorScheme.primary
                            "Math" -> StudyPalette.forSubject("Mathematics")
                            else -> StudyPalette.forSubject(subj)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) chipColor else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (selected) 3.dp else 1.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedSubject = subj }
                                .testTag("video_subject_${subj.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Text(
                                    text = "$subj ($count)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Paste any study video link card
        item {
            PlayAnyVideoBannerCard(
                recentVideos = recentCustomVideos,
                onOpenDialog = { showPlayAnyDialog = true },
                onPlayRecent = { item ->
                    onAddRecentCustomVideo(item.title, item.url)
                    onOpenInAppMedia(
                        InAppMediaRequest(
                            title = item.title,
                            subtitle = "Distraction-Free • $studentClass",
                            url = item.url,
                            forceWebMode = true,
                        )
                    )
                },
                onRemoveRecent = onRemoveRecentCustomVideo,
            )
        }

        // Summary Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (selectedSubject == "All") {
                        if (selectedCategory == VideoCategory.REVISION) "All Revision Videos by Subject"
                        else "All One-Shot Videos by Subject"
                    } else {
                        "All $selectedSubject ${selectedCategory.label} Videos"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                PillTag(
                    text = "$totalDisplayed videos",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        // Grouped Subject Sections + Real YouTube Thumbnail Cards
        groupedVideos.forEach { (subjectName, subjectVideos) ->
            item(key = "section_${selectedCategory.name}_$subjectName") {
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
                        text = "${subjectVideos.size} ${selectedCategory.label}",
                        containerColor = soft,
                        contentColor = accent,
                    )
                }
            }
            items(
                items = subjectVideos,
                key = { "${selectedCategory.name}_${it.id}" },
            ) { video ->
                YouTubeThumbnailVideoCard(
                    video = video,
                    onWatch = {
                        onOpenInAppMedia(
                            InAppMediaRequest(
                                title = video.title,
                                subtitle = "${video.channelName} • ${video.studentClass} • ${video.category.label}",
                                url = video.url,
                                forceWebMode = true,
                            )
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun YouTubeThumbnailVideoCard(
    video: RevisionVideo,
    onWatch: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onWatch() }
            .testTag("watch_video_card_${video.id}"),
    ) {
        Column {
            // 16:9 Real YouTube Thumbnail with Play Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF18181B), video.accentColor.copy(alpha = 0.75f))
                        )
                    ),
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = "${video.title} thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Subtle gradient for badge legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x55000000),
                                    Color.Transparent,
                                    Color(0x99000000),
                                )
                            )
                        )
                )
                // Center YouTube Play Button Circle
                Surface(
                    shape = CircleShape,
                    color = Color(0xE6DC2626),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play ${video.title}",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                // Top Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PillTag(
                        text = video.category.label.uppercase(),
                        containerColor = if (video.category == VideoCategory.ONE_SHOT) {
                            Color(0xEE18181B)
                        } else {
                            Color(0xEEDC2626)
                        },
                        contentColor = Color.White,
                    )
                    PillTag(
                        text = video.subject,
                        containerColor = Color.White.copy(alpha = 0.92f),
                        contentColor = video.accentColor,
                    )
                }
                // Bottom Channel + Class Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${video.channelName} • ${video.studentClass}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Video Details & Watch Button
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = video.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Button(
                    onClick = onWatch,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = video.accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("watch_video_${video.id}"),
                ) {
                    Icon(Icons.Default.PlayCircleFilled, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (video.category == VideoCategory.ONE_SHOT) "Watch One-Shot Video" else "Watch Revision Video",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
