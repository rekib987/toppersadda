package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.RevisionVideo
import com.example.data.content.RevisionVideosCatalog
import com.example.data.content.VideoCategory
import com.example.ui.FocusTimerState
import com.example.ui.components.PillTag
import com.example.ui.components.formatTimerMMSS
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.TabularTimerStyle

@Composable
fun FocusLockedYouTubeHub(
    state: FocusTimerState,
    studentClass: String,
    onToggleRunning: () -> Unit,
    onFinishAndSave: () -> Unit,
    onExitFocusLock: () -> Unit,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit,
    onOpenPlayAnyVideo: () -> Unit,
) {
    var showUnlockConfirm by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<VideoCategory?>(null) }

    val normalizedClass = remember(studentClass) {
        RevisionVideosCatalog.normalizeStudentClass(studentClass)
    }

    val classVideos = remember(normalizedClass, selectedCategory, searchQuery) {
        val base = RevisionVideosCatalog.videosForClass(normalizedClass)
        val fallback = if (base.isNotEmpty()) base else RevisionVideosCatalog.videos.take(24)
        fallback.filter { video ->
            val matchCat = selectedCategory == null || video.category == selectedCategory
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                video.title.contains(q, ignoreCase = true) ||
                video.subject.contains(q, ignoreCase = true) ||
                video.channelName.contains(q, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    BackHandler { showUnlockConfirm = true }

    if (showUnlockConfirm) {
        FocusUnlockConfirmDialog(
            remainingSeconds = state.remainingSeconds,
            onContinueLocked = { showUnlockConfirm = false },
            onSaveAndFinish = {
                showUnlockConfirm = false
                onFinishAndSave()
            },
            onUnlockExit = {
                showUnlockConfirm = false
                onExitFocusLock()
            },
        )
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
                .widthIn(max = 720.dp)
                .testTag("focus_youtube_only_hub"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Locked Live Timer Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFFDC2626))
                            )
                        )
                        .padding(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = StudyPalette.SunGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "YOUTUBE-ONLY LOCK ACTIVE",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StudyPalette.SunGold,
                                )
                            }
                            PillTag(
                                text = normalizedClass,
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = formatTimerMMSS(state.remainingSeconds),
                                    style = TabularTimerStyle.copy(fontSize = 40.sp, lineHeight = 44.sp),
                                    color = Color.White,
                                    modifier = Modifier.testTag("youtube_lock_timer_display"),
                                )
                                Text(
                                    text = "${state.selectedSubject} • Other apps blocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = StudyPalette.SunGold,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onToggleRunning() }
                                        .testTag("youtube_lock_pause_btn"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (state.isRunning) "Pause timer" else "Resume timer",
                                            tint = Color(0xFF0F172A),
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { showUnlockConfirm = true }
                                        .testTag("youtube_lock_unlock_btn"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.LockOpen,
                                            contentDescription = "Unlock focus mode",
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        // Allowed actions: Paste YouTube link or Search YouTube
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    val query = if (searchQuery.isNotBlank()) {
                                        "${searchQuery.trim()} $normalizedClass"
                                    } else {
                                        "${state.selectedSubject} $normalizedClass lecture"
                                    }
                                    onOpenInAppMedia(
                                        InAppMediaRequest(
                                            title = "YouTube Study Search",
                                            subtitle = "$normalizedClass • Focus Lock",
                                            url = "https://m.youtube.com/results?search_query=${Uri.encode(query)}",
                                            forceWebMode = true,
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF991B1B),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("youtube_lock_search_open_btn"),
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("YouTube Search", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenPlayAnyVideo,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("youtube_lock_paste_link_btn"),
                            ) {
                                Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paste Link", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Search & Filter Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search chapter, teacher, or topic on YouTube...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_lock_search_input"),
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CategoryFilterChip(
                            label = "All Lectures",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                        )
                        CategoryFilterChip(
                            label = "Revision",
                            selected = selectedCategory == VideoCategory.REVISION,
                            onClick = { selectedCategory = VideoCategory.REVISION },
                        )
                        CategoryFilterChip(
                            label = "One-Shot",
                            selected = selectedCategory == VideoCategory.ONE_SHOT,
                            onClick = { selectedCategory = VideoCategory.ONE_SHOT },
                        )
                    }
                }
            }

            if (classVideos.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "No matching lecture in this list",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Tap 'YouTube Search' above to open it right inside the locked study player.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(classVideos, key = { it.id }) { video ->
                    LockedYouTubeVideoRow(
                        video = video,
                        onClick = {
                            onOpenInAppMedia(
                                InAppMediaRequest(
                                    title = video.title,
                                    subtitle = "${video.channelName} • ${video.subject}",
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
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) Color(0xFFDC2626) else MaterialTheme.colorScheme.surface,
        tonalElevation = if (selected) 0.dp else 2.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun LockedYouTubeVideoRow(
    video: RevisionVideo,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("locked_yt_video_${video.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFEE2E2)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Default.PlayCircleFilled,
                    contentDescription = "Play lecture",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(28.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = video.channelName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text("•", color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "${video.subject} • ${video.category.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun FocusUnlockConfirmDialog(
    remainingSeconds: Int,
    onContinueLocked: () -> Unit,
    onSaveAndFinish: () -> Unit,
    onUnlockExit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onContinueLocked,
        icon = { Icon(Icons.Default.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Exit Focus Lock?") },
        text = {
            Text(
                text = "You still have ${formatTimerMMSS(remainingSeconds)} left in this protected session. Stay locked in to finish strong, or save your progress and exit.",
            )
        },
        confirmButton = {
            Button(
                onClick = onContinueLocked,
                modifier = Modifier.testTag("unlock_dialog_stay_btn"),
            ) {
                Text("Stay Locked")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onSaveAndFinish,
                    modifier = Modifier.testTag("unlock_dialog_save_btn"),
                ) {
                    Text("Save & Done")
                }
                TextButton(
                    onClick = onUnlockExit,
                    modifier = Modifier.testTag("unlock_dialog_exit_btn"),
                ) {
                    Text("Unlock", color = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}
