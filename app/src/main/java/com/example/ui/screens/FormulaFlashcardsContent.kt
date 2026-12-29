package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.FormulaFlashcard
import com.example.data.content.FormulaFlashcardsCatalog
import com.example.ui.components.PillTag
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudyPalette

@Composable
fun FormulaFlashcardsContent(
    masteredIds: Set<String>,
    onToggleMastered: (String) -> Unit,
    onResetSubjectMastery: (Set<String>) -> Unit,
) {
    val context = LocalContext.current
    var selectedSubject by remember { mutableStateOf("All") }
    var showOnlyUnmastered by remember { mutableStateOf(false) }
    var isListView by remember { mutableStateOf(false) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val subjectOptions = remember { listOf("All") + FormulaFlashcardsCatalog.subjects }

    val subjectPool = remember(selectedSubject) {
        FormulaFlashcardsCatalog.cardsForSubject(selectedSubject)
    }
    val masteredInSubject = remember(subjectPool, masteredIds) {
        subjectPool.count { it.id in masteredIds }
    }
    val deck = remember(subjectPool, showOnlyUnmastered, masteredIds, shuffleSeed) {
        val base = if (showOnlyUnmastered) {
            subjectPool.filter { it.id !in masteredIds }
        } else {
            subjectPool
        }
        if (shuffleSeed == 0) base else base.shuffled(kotlin.random.Random(shuffleSeed))
    }

    val safeIndex = if (deck.isEmpty()) 0 else currentIndex.coerceIn(0, deck.lastIndex)
    val masteryFraction = if (subjectPool.isEmpty()) 0f else masteredInSubject.toFloat() / subjectPool.size.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("flashcards_section"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Summary Banner with Progress
        item {
            val accentColor = if (selectedSubject == "All") {
                MaterialTheme.colorScheme.primary
            } else {
                StudyPalette.forSubject(selectedSubject)
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accentColor,
                                accentColor.copy(alpha = 0.82f),
                                Color(0xFF1E1B4B),
                            )
                        )
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            PillTag(
                                text = "QUICK REVISION",
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (selectedSubject == "All") "Formula Flashcards" else "$selectedSubject Cards",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.2f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "$masteredInSubject/${subjectPool.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StudyPalette.SunGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "Mastered",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { masteryFraction },
                        color = StudyPalette.SunGold,
                        trackColor = Color.White.copy(alpha = 0.24f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = "Physics • Chemistry • Mathematics • Biology • English",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
            }
        }

        // Subject Category Filter Chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                subjectOptions.forEach { subject ->
                    val selected = selectedSubject == subject
                    val chipColor = if (subject == "All") MaterialTheme.colorScheme.primary else StudyPalette.forSubject(subject)
                    val total = FormulaFlashcardsCatalog.cardsForSubject(subject).size
                    val done = FormulaFlashcardsCatalog.cardsForSubject(subject).count { it.id in masteredIds }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) chipColor else MaterialTheme.colorScheme.surface,
                        shadowElevation = if (selected) 3.dp else 1.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedSubject = subject
                                currentIndex = 0
                                isFlipped = false
                            }
                            .testTag("flashcard_subject_${subject.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = subject,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = "$done/$total",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White.copy(alpha = 0.88f) else chipColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Mode Controls: Deck / List View, Unmastered Filter, Shuffle, Reset
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (showOnlyUnmastered) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showOnlyUnmastered = !showOnlyUnmastered
                                currentIndex = 0
                                isFlipped = false
                            }
                            .testTag("flashcard_unmastered_toggle"),
                    ) {
                        Text(
                            text = if (showOnlyUnmastered) "Pending Only" else "All Cards",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (showOnlyUnmastered) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                shuffleSeed += 1
                                currentIndex = 0
                                isFlipped = false
                                Toast.makeText(context, "Deck shuffled!", Toast.LENGTH_SHORT).show()
                            }
                            .testTag("flashcard_shuffle_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Shuffle", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (masteredInSubject > 0) {
                        IconButton(
                            onClick = {
                                onResetSubjectMastery(subjectPool.map { it.id }.toSet())
                                currentIndex = 0
                                isFlipped = false
                                Toast.makeText(context, "Mastery reset for $selectedSubject", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("flashcard_reset_btn"),
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Reset mastery for $selectedSubject",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = { isListView = !isListView },
                        modifier = Modifier.testTag("flashcard_view_toggle"),
                    ) {
                        Icon(
                            imageVector = if (isListView) Icons.Default.Style else Icons.Default.FormatListBulleted,
                            contentDescription = if (isListView) "Switch to flip deck view" else "Switch to quick scan list view",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        if (deck.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                                .background(StudyPalette.ChemistrySoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StudyPalette.ChemistryGreen,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Text(
                            text = "All $selectedSubject cards mastered!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Switch to All Cards or reset mastery to revise again before exam day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = { showOnlyUnmastered = false },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Review All Cards")
                        }
                    }
                }
            }
        } else if (!isListView) {
            val activeCard = deck[safeIndex]
            val isMastered = activeCard.id in masteredIds

            // Interactive 3D Flip Deck Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Card ${safeIndex + 1} of ${deck.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (isFlipped) "Tap card to hide answer" else "Tap card to flip",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            item {
                FlipFlashcard(
                    card = activeCard,
                    isFlipped = isFlipped,
                    isMastered = isMastered,
                    onFlip = { isFlipped = !isFlipped },
                )
            }

            // Deck Controls: Previous / Mark Mastered / Next
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = {
                            if (safeIndex > 0) {
                                currentIndex = safeIndex - 1
                                isFlipped = false
                            } else {
                                currentIndex = deck.lastIndex
                                isFlipped = false
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("flashcard_prev_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous card", modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = {
                            val wasMastered = activeCard.id in masteredIds
                            onToggleMastered(activeCard.id)
                            if (!wasMastered && deck.size > 1) {
                                isFlipped = false
                                if (!showOnlyUnmastered) {
                                    currentIndex = (safeIndex + 1) % deck.size
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMastered) MaterialTheme.colorScheme.surfaceVariant else StudyPalette.ChemistryGreen,
                            contentColor = if (isMastered) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("flashcard_master_btn"),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isMastered) "Mastered (Undo)" else "Got It!",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            currentIndex = (safeIndex + 1) % deck.size
                            isFlipped = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("flashcard_next_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next card", modifier = Modifier.size(18.dp))
                    }
                }
            }
        } else {
            // Quick-Scan Formula Cheat Sheet List View
            items(deck, key = { it.id }) { card ->
                FormulaQuickListRow(
                    card = card,
                    isMastered = card.id in masteredIds,
                    onToggleMastered = { onToggleMastered(card.id) },
                )
            }
        }
    }
}

@Composable
private fun FlipFlashcard(
    card: FormulaFlashcard,
    isFlipped: Boolean,
    isMastered: Boolean,
    onFlip: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "flashcard_flip_rotation",
    )
    val accent = StudyPalette.forSubject(card.subject)
    val softBg = StudyPalette.softForSubject(card.subject)
    val showBack = rotation > 90f

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 270.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .border(
                width = 2.dp,
                color = if (isMastered) StudyPalette.ChemistryGreen.copy(alpha = 0.6f) else accent.copy(alpha = 0.35f),
                shape = RoundedCornerShape(28.dp),
            )
            .clip(RoundedCornerShape(28.dp))
            .clickable { onFlip() }
            .testTag("flashcard_flip_surface"),
    ) {
        if (!showBack) {
            // FRONT FACE: Prompt & Subject
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PillTag(text = card.subject, containerColor = softBg, contentColor = accent)
                    PillTag(
                        text = card.topic,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(26.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "RECALL THE FORMULA / RULE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                    Text(
                        text = card.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Spacer(Modifier.height(28.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Default.Flip,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Tap to reveal formula & exam tip",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        } else {
            // BACK FACE: Formula / Key Rule + Explanation + Exam Trap (mirrored back so text reads cleanly!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f }
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PillTag(text = "${card.subject} • Answer", containerColor = softBg, contentColor = accent)
                    if (isMastered) {
                        PillTag(
                            text = "Mastered",
                            containerColor = StudyPalette.ChemistrySoft,
                            contentColor = StudyPalette.ChemistryGreen,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = accent.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = card.formula,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = StudyPalette.EnglishAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = card.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudyPalette.BiologySoft.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = StudyPalette.BiologyRose,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Exam Trap: ${card.examTip}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF881337),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaQuickListRow(
    card: FormulaFlashcard,
    isMastered: Boolean,
    onToggleMastered: () -> Unit,
) {
    val accent = StudyPalette.forSubject(card.subject)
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    PillTag(
                        text = card.subject,
                        containerColor = StudyPalette.softForSubject(card.subject),
                        contentColor = accent,
                    )
                    Text(
                        text = card.topic,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onToggleMastered) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = if (isMastered) "Unmark mastered" else "Mark mastered",
                        tint = if (isMastered) StudyPalette.ChemistryGreen else MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
            Text(
                text = card.prompt,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = card.formula,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
            Text(
                text = "Tip: ${card.examTip}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
