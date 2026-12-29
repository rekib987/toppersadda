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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.RevisionVideosCatalog
import com.example.data.content.YouTubeChannel
import com.example.data.content.YouTubeChannelsCatalog
import com.example.ui.components.PillTag
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.StudyPalette

@Composable
fun ChannelsScreen(
    studentClass: String = "AHSEC Board",
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String, Boolean) -> Unit,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit,
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedClass by remember(studentClass) {
        mutableStateOf(RevisionVideosCatalog.normalizeStudentClass(studentClass))
    }
    var selectedFilter by remember { mutableStateOf("All") }

    val classOptions = remember { listOf("All") + RevisionVideosCatalog.allClasses }

    val filteredChannels = remember(searchQuery, selectedClass, selectedFilter, bookmarkedIds) {
        YouTubeChannelsCatalog.channelsForClass(selectedClass).filter { ch ->
            val matchFilter = when (selectedFilter) {
                "All" -> true
                "Saved" -> ch.id in bookmarkedIds
                else -> ch.network == selectedFilter
            }
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                ch.name.contains(q, ignoreCase = true) ||
                ch.handle.contains(q, ignoreCase = true) ||
                ch.subjects.contains(q, ignoreCase = true) ||
                ch.classesCovered.contains(q, ignoreCase = true) ||
                ch.network.contains(q, ignoreCase = true)
            matchFilter && matchQuery
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("YouTube Channels", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Direct links to trusted study channels — zero Shorts feed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Class Separator Header Banner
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
                                    Color(0xFF0F172A),
                                    Color(0xFF991B1B),
                                    Color(0xFFDC2626),
                                )
                            )
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PillTag(
                            text = "${filteredChannels.size} CHANNELS • ${if (selectedClass == "All") "ALL CLASSES" else selectedClass.uppercase()}",
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                        )
                        Text(
                            text = "Let's Approach • PW Assam • NCERT • Next Toppers",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = "Channels automatically match your selected class so you only see distraction-free lectures meant for your exam.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Class Picker Row (separated by user class)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Filter by Class",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        classOptions.forEach { cls ->
                            val selected = selectedClass == cls
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedClass = cls }
                                    .testTag("channel_class_${cls.lowercase().replace(" ", "_")}"),
                            ) {
                                Text(
                                    text = cls,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Let's Approach, PW Assam, JEE, NEET, NCERT...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_search_input"),
                )
            }

            // Network filter chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    YouTubeChannelsCatalog.networkFilters.forEach { filter ->
                        val selected = selectedFilter == filter
                        val countSuffix = if (filter == "Saved" && bookmarkedIds.isNotEmpty()) " (${bookmarkedIds.size})" else ""
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) StudyPalette.YoutubeRed else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (selected) 3.dp else 1.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedFilter = filter },
                        ) {
                            Text(
                                text = "$filter$countSuffix",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            if (filteredChannels.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = if (selectedFilter == "Saved") "No saved channels yet" else "No channels match your search",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (selectedFilter == "Saved") "Tap the bookmark icon on your go-to channels to keep them right here."
                                else "Try searching for PW, JEE, NEET, NCERT, RWA, or Next Toppers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(filteredChannels, key = { it.id }) { channel ->
                    ChannelCard(
                        channel = channel,
                        isBookmarked = channel.id in bookmarkedIds,
                        onToggleBookmark = { onToggleBookmark(channel.id, channel.id in bookmarkedIds) },
                        onOpenInApp = {
                            onOpenInAppMedia(
                                InAppMediaRequest(
                                    title = channel.name,
                                    subtitle = channel.network,
                                    url = channel.url,
                                    forceWebMode = true,
                                )
                            )
                        },
                        onOpenExternal = { openExternalUrl(context, channel.url) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelCard(
    channel: YouTubeChannel,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onOpenInApp: () -> Unit,
    onOpenExternal: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(channel.accentColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = channel.badgeInitials,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = "Verified official channel",
                            tint = channel.accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = channel.handle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_channel_${channel.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark channel",
                        tint = if (isBookmarked) StudyPalette.EnglishAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PillTag(
                    text = channel.network,
                    containerColor = channel.accentColor.copy(alpha = 0.14f),
                    contentColor = channel.accentColor,
                )
                PillTag(
                    text = channel.classesCovered,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "${channel.subjects} — ${channel.bestFor}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onOpenInApp,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = channel.accentColor),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_channel_${channel.id}"),
                ) {
                    Icon(Icons.Default.PlayCircleFilled, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open in App (Web Mode)", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                IconButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.testTag("open_external_channel_${channel.id}"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${channel.name} in YouTube app",
                        tint = channel.accentColor,
                    )
                }
            }
        }
    }
}
