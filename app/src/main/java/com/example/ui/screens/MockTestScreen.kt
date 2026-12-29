package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.MockTest
import com.example.data.content.MockTestCatalog
import com.example.data.local.MockAttemptEntity
import com.example.ui.ActiveMockSession
import com.example.ui.MarkingScheme
import com.example.ui.MockResultSummary
import com.example.ui.components.PillTag
import com.example.ui.components.formatExamDateShort
import com.example.ui.components.formatTimerMMSS
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.TabularTimerStyle

@Composable
fun MockTestScreen(
    activeMock: ActiveMockSession?,
    mockResult: MockResultSummary?,
    attempts: List<MockAttemptEntity>,
    pendingMistakesCount: Int,
    onStartTest: (MockTest, MarkingScheme) -> Unit,
    onOpenAiQuizMaker: () -> Unit,
    onOpenMistakeNotebook: () -> Unit,
    onSelectOption: (Int, Int) -> Unit,
    onClearOption: (Int) -> Unit,
    onToggleReview: (Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onExitTest: () -> Unit,
    onDismissResult: () -> Unit,
    onRetakeLast: () -> Unit,
) {
    if (activeMock != null) {
        ActiveTestPlayer(
            session = activeMock,
            onSelectOption = onSelectOption,
            onClearOption = onClearOption,
            onToggleReview = onToggleReview,
            onNavigateQuestion = onNavigateQuestion,
            onSubmit = onSubmitTest,
            onExit = onExitTest,
        )
        return
    }

    if (mockResult != null) {
        MockResultScreen(
            result = mockResult,
            onDone = onDismissResult,
            onRetake = onRetakeLast,
            onOpenMistakeNotebook = {
                onDismissResult()
                onOpenMistakeNotebook()
            },
        )
        return
    }

    var selectedMode by remember { mutableStateOf("All") }
    var selectedSubject by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedScheme by remember { mutableStateOf(MarkingScheme.COMPETITIVE) }

    val filteredTests = remember(selectedMode, selectedSubject, selectedCategory) {
        MockTestCatalog.tests.filter { test ->
            (selectedMode == "All" || test.practiceMode == selectedMode) &&
                (selectedSubject == "All" || test.subjectTag == selectedSubject) &&
                (selectedCategory == "All" || test.category == selectedCategory)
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Mock Tests", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Timed practice with instant scoring & step-by-step keys",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Vivid Header Banner
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(StudyPalette.TestHeaderBrush),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PillTag(
                                text = "MARKING SCHEME",
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White,
                            )
                            Text(
                                text = "${attempts.size} completed",
                                style = MaterialTheme.typography.labelLarge,
                                color = StudyPalette.SunGold,
                            )
                        }
                        Text(
                            text = "Train under real exam pressure",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MarkingScheme.entries.forEach { scheme ->
                                val selected = selectedScheme == scheme
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedScheme = scheme },
                                ) {
                                    Text(
                                        text = scheme.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color(0xFF4C1D95) else Color.White,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = onOpenAiQuizMaker,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudyPalette.SunGold,
                                contentColor = Color(0xFF1E1B4B),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_ai_quiz_maker_btn"),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Custom AI Quiz with Gemini", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Mistake Notebook Quick Access Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StudyPalette.BiologySoft.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenMistakeNotebook() }
                        .testTag("mock_open_mistake_notebook_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StudyPalette.BiologyRose),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Default.RateReview,
                                    contentDescription = "Open Mistake Notebook",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Mistake Notebook",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF881337),
                                )
                                Text(
                                    text = if (pendingMistakesCount > 0) {
                                        "$pendingMistakesCount wrong answer(s) saved to review"
                                    } else {
                                        "Wrong answers auto-save here after every mock"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9F1239),
                                )
                            }
                        }
                        PillTag(
                            text = if (pendingMistakesCount > 0) "$pendingMistakesCount Due" else "Open",
                            containerColor = StudyPalette.BiologyRose,
                            contentColor = Color.White,
                        )
                    }
                }
            }

            // Practice Mode Toggle (All | Full Test | Chapterwise | Topicwise)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Practice Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MockTestCatalog.modeFilters.forEach { mode ->
                            val selected = selectedMode == mode
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) Color(0xFF18181B) else MaterialTheme.colorScheme.surface,
                                shadowElevation = if (selected) 2.dp else 1.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedMode = mode }
                                    .testTag("mock_mode_${mode.lowercase().replace(" ", "_")}"),
                            ) {
                                Text(
                                    text = mode,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Subject Filter Chips (All | Physics | Chemistry | Mathematics | Biology | English | Science)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Subject",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MockTestCatalog.subjectFilters.forEach { subj ->
                            val selected = selectedSubject == subj
                            val chipColor = if (subj == "All") MaterialTheme.colorScheme.primary else StudyPalette.forSubject(subj)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) chipColor else MaterialTheme.colorScheme.surface,
                                shadowElevation = if (selected) 3.dp else 1.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedSubject = subj }
                                    .testTag("mock_subject_${subj.lowercase()}"),
                            ) {
                                Text(
                                    text = subj,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Exam Category Filter Chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MockTestCatalog.categoryFilters.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedCategory = cat },
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            if (filteredTests.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "No tests match these filters",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Try resetting filters or generate a custom AI quiz on this exact chapter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        selectedMode = "All"
                                        selectedSubject = "All"
                                        selectedCategory = "All"
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Reset Filters")
                                }
                                Button(
                                    onClick = onOpenAiQuizMaker,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("AI Quiz")
                                }
                            }
                        }
                    }
                }
            }

            // Available Mock Test Cards
            items(filteredTests, key = { it.id }) { test ->
                val subjectColor = StudyPalette.forSubject(test.subjectTag)
                val softColor = StudyPalette.softForSubject(test.subjectTag)
                val bestAttempt = attempts.filter { it.testId == test.id }.maxByOrNull { it.score }

                Card(
                    shape = RoundedCornerShape(24.dp),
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PillTag(
                                    text = test.subjectTag,
                                    containerColor = softColor,
                                    contentColor = subjectColor,
                                )
                                PillTag(
                                    text = test.practiceMode,
                                    containerColor = when (test.practiceMode) {
                                        "Chapterwise" -> Color(0xFFE0F2FE)
                                        "Topicwise" -> Color(0xFFFEF3C7)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = when (test.practiceMode) {
                                        "Chapterwise" -> Color(0xFF0369A1)
                                        "Topicwise" -> Color(0xFFB45309)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                PillTag(
                                    text = test.category,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (bestAttempt != null) {
                                PillTag(
                                    text = "Best: ${bestAttempt.score}/${bestAttempt.maxScore}",
                                    containerColor = StudyPalette.ChemistrySoft,
                                    contentColor = StudyPalette.ChemistryGreen,
                                )
                            }
                        }

                        Text(
                            text = test.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (test.practiceMode != "Full Test") {
                            Text(
                                text = "Ch: ${test.chapter}  •  Topic: ${test.topic}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = subjectColor,
                            )
                        }
                        Text(
                            text = test.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Quiz,
                                        contentDescription = null,
                                        tint = subjectColor,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${test.questions.size} Qs", style = MaterialTheme.typography.labelLarge)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("${test.durationMinutes} min", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Button(
                                onClick = { onStartTest(test, selectedScheme) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = subjectColor),
                                modifier = Modifier.testTag("start_mock_${test.id}"),
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Start")
                            }
                        }
                    }
                }
            }

            // Recent Attempts History
            if (attempts.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Recent Attempts", style = MaterialTheme.typography.titleMedium)
                    }
                }
                items(attempts.take(6), key = { it.id }) { attempt ->
                    val pct = if (attempt.maxScore > 0) {
                        ((attempt.score.coerceAtLeast(0).toFloat() / attempt.maxScore) * 100).toInt()
                    } else 0
                    val color = when {
                        pct >= 75 -> StudyPalette.ChemistryGreen
                        pct >= 45 -> StudyPalette.EnglishAmber
                        else -> StudyPalette.BiologyRose
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.testTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${formatExamDateShort(attempt.attemptedAtMillis)} • ${attempt.correctCount}✓ ${attempt.wrongCount}✕ ${attempt.skippedCount} skipped",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            PillTag(
                                text = "${attempt.score}/${attempt.maxScore}",
                                containerColor = color.copy(alpha = 0.14f),
                                contentColor = color,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTestPlayer(
    session: ActiveMockSession,
    onSelectOption: (Int, Int) -> Unit,
    onClearOption: (Int) -> Unit,
    onToggleReview: (Int) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit,
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    BackHandler { showExitConfirm = true }

    val question = session.test.questions[session.currentIndex]
    val selectedOption = session.selectedAnswers[session.currentIndex]
    val isMarked = session.currentIndex in session.markedForReview
    val isLowTime = session.remainingSeconds <= 120
    val answeredCount = session.selectedAnswers.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Distraction-free test header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = { showExitConfirm = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit test")
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "Q${session.currentIndex + 1} of ${session.test.questions.size}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "$answeredCount answered • ${session.markingScheme.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLowTime) StudyPalette.BiologySoft else MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = formatTimerMMSS(session.remainingSeconds),
                            style = TabularTimerStyle.copy(fontSize = 14.sp),
                            color = if (isLowTime) StudyPalette.BiologyRose else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (session.currentIndex + 1).toFloat() / session.test.questions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    strokeCap = StrokeCap.Round,
                )
            }
        }

        // Scrollable Question Palette Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(session.test.questions) { idx, _ ->
                val isCurrent = idx == session.currentIndex
                val isAnswered = idx in session.selectedAnswers
                val marked = idx in session.markedForReview
                val bg = when {
                    isCurrent -> MaterialTheme.colorScheme.primary
                    marked -> StudyPalette.EnglishAmber
                    isAnswered -> StudyPalette.ChemistryGreen
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val fg = if (isCurrent || marked || isAnswered) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onNavigateQuestion(idx) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(bg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = fg,
                        )
                    }
                }
            }
        }

        // Question & Options Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                            PillTag(
                                text = question.subject,
                                containerColor = StudyPalette.softForSubject(question.subject),
                                contentColor = StudyPalette.forSubject(question.subject),
                            )
                            IconButton(onClick = { onToggleReview(session.currentIndex) }) {
                                Icon(
                                    imageVector = if (isMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Mark for review",
                                    tint = if (isMarked) StudyPalette.EnglishAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleLarge,
                            lineHeight = 26.sp,
                        )
                    }
                }
            }

            itemsIndexed(question.options) { optIdx, optText ->
                val isSelected = selectedOption == optIdx
                val optionLetter = ('A' + optIdx).toString()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isSelected) 2.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(18.dp),
                        )
                        .clickable { onSelectOption(session.currentIndex, optIdx) }
                        .testTag("mock_option_$optIdx"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = optionLetter,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (selectedOption != null) {
                item {
                    TextButton(onClick = { onClearOption(session.currentIndex) }) {
                        Text("Clear selected option")
                    }
                }
            }
        }

        // Bottom Test Controls Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { onNavigateQuestion(session.currentIndex - 1) },
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous", modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = { showSubmitConfirm = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudyPalette.ChemistryGreen),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("submit_mock_test_btn"),
                ) {
                    Text("Submit Test", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onNavigateQuestion(session.currentIndex + 1) },
                    enabled = session.currentIndex < session.test.questions.lastIndex,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next", modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Exit Mock Test?") },
            text = { Text("Your current progress will not be saved if you leave before submitting.") },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    onExit()
                }) {
                    Text("Exit", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Keep Going") }
            },
        )
    }

    if (showSubmitConfirm) {
        val unanswered = session.test.questions.size - answeredCount
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Test?") },
            text = {
                Text(
                    if (unanswered > 0) "You have $answeredCount answered and $unanswered unanswered question(s). Ready to check your score?"
                    else "All questions answered! Submit to view your score and detailed solutions."
                )
            },
            confirmButton = {
                Button(onClick = {
                    showSubmitConfirm = false
                    onSubmit()
                }) { Text("Submit Now") }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) { Text("Review") }
            },
        )
    }
}

@Composable
private fun MockResultScreen(
    result: MockResultSummary,
    onDone: () -> Unit,
    onRetake: () -> Unit,
    onOpenMistakeNotebook: () -> Unit,
) {
    BackHandler { onDone() }
    val accuracyPct = if (result.correctCount + result.wrongCount > 0) {
        (result.correctCount * 100) / (result.correctCount + result.wrongCount)
    } else 0

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(StudyPalette.HeroAuroraBrush),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = "Score trophy",
                            tint = StudyPalette.SunGold,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = result.test.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Text(
                            text = "${result.score} / ${result.maxScore}",
                            style = TabularTimerStyle.copy(fontSize = 44.sp),
                            color = Color.White,
                            modifier = Modifier.testTag("mock_score_text"),
                        )
                        Text(
                            text = "Accuracy: $accuracyPct% • Time: ${formatTimerMMSS(result.timeTakenSeconds)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudyPalette.SunGold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ResultChip("Correct", "${result.correctCount}", StudyPalette.ChemistrySoft, StudyPalette.ChemistryGreen, Modifier.weight(1f))
                            ResultChip("Wrong", "${result.wrongCount}", StudyPalette.BiologySoft, StudyPalette.BiologyRose, Modifier.weight(1f))
                            ResultChip("Skipped", "${result.skippedCount}", Color.White.copy(alpha = 0.88f), Color(0xFF334155), Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onRetake,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) { Text("Retake", color = Color.White) }
                            Button(
                                onClick = onDone,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudyPalette.SunGold,
                                    contentColor = Color(0xFF1E1B4B),
                                ),
                                modifier = Modifier.weight(1f),
                            ) { Text("Done", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            if (result.wrongCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudyPalette.BiologySoft.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenMistakeNotebook() }
                            .testTag("result_open_mistakes_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Default.RateReview,
                                contentDescription = null,
                                tint = StudyPalette.BiologyRose,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${result.wrongCount} wrong answer(s) auto-saved",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF881337),
                                )
                                Text(
                                    text = "Tap to open your Mistake Notebook and add revision notes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9F1239),
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("Step-by-Step Solution Review", style = MaterialTheme.typography.titleLarge)
            }

            itemsIndexed(result.test.questions) { idx, q ->
                val userPick = result.selectedAnswers[idx]
                val isCorrect = userPick == q.correctIndex
                val isSkipped = userPick == null
                val borderColor = when {
                    isSkipped -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> StudyPalette.ChemistryGreen
                    else -> StudyPalette.BiologyRose
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Q${idx + 1} • ${q.subject}", style = MaterialTheme.typography.labelLarge, color = borderColor)
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isSkipped) MaterialTheme.colorScheme.onSurfaceVariant else borderColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(q.question, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Correct Answer: ${('A' + q.correctIndex)}. ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = StudyPalette.ChemistryGreen,
                        )
                        if (userPick != null && !isCorrect) {
                            Text(
                                text = "Your Answer: ${('A' + userPick)}. ${q.options[userPick]}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StudyPalette.BiologyRose,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        ) {
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultChip(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(shape = RoundedCornerShape(14.dp), color = bg, modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = fg)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}
