package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.screens.InAppMediaRequest
import com.example.ui.screens.extractYouTubeVideoId
import com.example.ui.theme.StudyPalette

data class CustomStudyVideo(
    val title: String,
    val url: String,
)

private val URL_EXTRACT_REGEX = Regex("""https?://[^\s"'<>]+""", RegexOption.IGNORE_CASE)

/**
 * Safely extracts an http/https URL from pasted or shared text.
 * Rejects unsafe schemes (javascript:, file:, content:, data:).
 */
fun extractSafeWebUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null

    val directMatch = URL_EXTRACT_REGEX.find(trimmed)?.value?.trimEnd('.', ',', ';', ')')
    val candidate = when {
        directMatch != null -> directMatch
        trimmed.startsWith("www.", ignoreCase = true) ||
            trimmed.startsWith("youtube.com/", ignoreCase = true) ||
            trimmed.startsWith("m.youtube.com/", ignoreCase = true) ||
            trimmed.startsWith("youtu.be/", ignoreCase = true) -> "https://$trimmed"
        else -> return null
    }

    val uri = runCatching { Uri.parse(candidate) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase() ?: return null
    if (scheme !in setOf("http", "https")) return null
    val host = uri.host?.lowercase() ?: return null
    if (host.isBlank() || !host.contains('.')) return null
    return uri.toString()
}

fun defaultTitleForVideoUrl(url: String): String {
    val host = runCatching { Uri.parse(url).host?.lowercase().orEmpty() }.getOrDefault("")
    return when {
        host.contains("youtu.be") || host.contains("youtube.com") -> "Study Lecture (YouTube)"
        host.contains("vimeo.com") -> "Study Lecture (Vimeo)"
        else -> "Study Video"
    }
}

@Composable
fun PlayAnyVideoBannerCard(
    recentVideos: List<CustomStudyVideo>,
    onOpenDialog: () -> Unit,
    onPlayRecent: (CustomStudyVideo) -> Unit,
    onRemoveRecent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary,
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.PlayCircleFilled,
                            contentDescription = "Play any study video",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Play Any Study Video",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Paste or share any YouTube/lecture link — zero distractions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onOpenDialog,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("play_any_video_open_btn"),
                ) {
                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Paste Link", maxLines = 1)
                }
            }

            if (recentVideos.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    recentVideos.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { onPlayRecent(item) },
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                IconButton(
                                    onClick = { onRemoveRecent(item.url) },
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove ${item.title}",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayAnyVideoDialog(
    studentClass: String,
    onDismiss: () -> Unit,
    onPlay: (request: InAppMediaRequest, saveEntry: CustomStudyVideo) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var rawUrl by remember { mutableStateOf("") }
    var customTitle by remember { mutableStateOf("") }
    var useWebMode by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedPreviewUrl = remember(rawUrl) { extractSafeWebUrl(rawUrl) }
    val isYouTube = remember(parsedPreviewUrl) {
        parsedPreviewUrl != null && extractYouTubeVideoId(parsedPreviewUrl) != null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Play Any Study Video", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste a YouTube or lecture URL to watch distraction-free with speed, quality, and full-screen controls.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = rawUrl,
                    onValueChange = {
                        rawUrl = it
                        errorText = null
                    },
                    label = { Text("Video or Lecture Link") },
                    placeholder = { Text("https://youtu.be/...") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val clipped = clipboard.getText()?.text.orEmpty()
                                val extracted = extractSafeWebUrl(clipped) ?: clipped.trim()
                                rawUrl = extracted
                                errorText = null
                            },
                            modifier = Modifier.testTag("custom_video_paste_btn"),
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = "Paste link from clipboard")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_video_url_input"),
                )

                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text("Title (optional)") },
                    placeholder = { Text("e.g. Electrostatics One-Shot") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_video_title_input"),
                )

                if (isYouTube) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { useWebMode = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = if (useWebMode) {
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Web Mode", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { useWebMode = false },
                            shape = RoundedCornerShape(12.dp),
                            colors = if (!useWebMode) {
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Focus Embed", maxLines = 1)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeUrl = extractSafeWebUrl(rawUrl)
                    if (safeUrl == null) {
                        errorText = "Enter a valid http:// or https:// video link"
                        return@Button
                    }
                    val finalTitle = customTitle.trim().ifBlank { defaultTitleForVideoUrl(safeUrl) }
                    onPlay(
                        InAppMediaRequest(
                            title = finalTitle,
                            subtitle = "Distraction-Free • $studentClass",
                            url = safeUrl,
                            forceWebMode = useWebMode || !isYouTube,
                        ),
                        CustomStudyVideo(title = finalTitle, url = safeUrl),
                    )
                },
                modifier = Modifier.testTag("custom_video_play_btn"),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Play Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
