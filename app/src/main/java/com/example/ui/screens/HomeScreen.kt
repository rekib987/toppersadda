package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.ExamEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.MockAttemptEntity
import com.example.data.local.UserPreferences
import com.example.reminders.ExamReminderScheduler
import com.example.ui.NavTab
import com.example.ui.components.DailyTargetRingCard
import com.example.ui.components.MajorExamPreset
import com.example.ui.components.MovableExamCountdownCard
import com.example.ui.components.PillTag
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.ProgressAnalyticsCard
import com.example.ui.components.formatReminderTime
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.glassWidget
import java.util.Calendar

private val DAILY_MOTIVATION_QUOTES = listOf(
    "Consistency beats intensity. One focused hour every day builds unstoppable rank momentum.",
    "Don't wait for perfection—revise one chapter, solve 20 PYQs, and keep moving forward.",
    "Every mistake logged today is a mark saved in your final exam.",
    "Stay calm, stay curious, and trust the effort you put in every single day.",
)

@Composable
fun HomeScreen(
    exams: List<ExamEntity> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
    focusSessions: List<FocusSessionEntity>,
    mockAttempts: List<MockAttemptEntity>,
    pendingMistakesCount: Int,
    recentDocsCount: Int,
    todayFocusMinutes: Int,
    streakDays: Int,
    mockAttemptsCount: Int,
    preferences: UserPreferences,
    onMoveCountdownSlot: (Int) -> Unit = {},
    onSelectPrimaryExam: (Long) -> Unit = {},
    onAddExam: () -> Unit = {},
    onEditExam: (ExamEntity) -> Unit = {},
    onQuickAddPresetExam: (MajorExamPreset, Long, ExamEntity?) -> Unit = { _, _, _ -> },
    onNavigate: (NavTab) -> Unit,
    onOpenStudyVideos: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenMistakeNotebook: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenWebMode: () -> Unit,
    onOpenPlayAnyVideo: () -> Unit = {},
    onOpenGroups: () -> Unit,
    onUpdateDailyReminder: (Boolean, Int, Int) -> Unit,
) {
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateDailyReminder(true, preferences.dailyReminderHour, preferences.dailyReminderMinute)
            Toast.makeText(context, "Daily study reminder enabled!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Allow notifications to receive study reminders", Toast.LENGTH_LONG).show()
        }
    }

    val ensureNotifyPermissionAndRun: (() -> Unit) -> Unit = { action ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) action() else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    val quoteOfDay = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DAILY_MOTIVATION_QUOTES[dayOfYear % DAILY_MOTIVATION_QUOTES.size]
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Brand Greeting Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ProfileAvatar(
                            photoPath = preferences.profilePhotoPath,
                            displayName = preferences.studentName,
                            size = 48.dp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onEditProfile() }
                                .testTag("home_profile_avatar_btn"),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val firstName = preferences.studentName.trim().substringBefore(" ").ifBlank { "Champion" }
                            Text(
                                text = "Hi, $firstName!",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onEditProfile() }
                                    .testTag("home_student_class_chip"),
                            ) {
                                Text(
                                    text = "${preferences.studentClass} • Edit",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onOpenThemePicker,
                            modifier = Modifier.testTag("home_theme_btn"),
                        ) {
                            Icon(
                                Icons.Default.Palette,
                                contentDescription = "Change theme and light or dark mode",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = StudyPalette.EnglishSoft,
                            modifier = Modifier.clickable { onNavigate(NavTab.FOCUS) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = "Study streak",
                                    tint = StudyPalette.BrightCoral,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${streakDays}d",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF7C2D12),
                                )
                            }
                        }
                    }
                }
            }

            val countdownSlot = preferences.countdownHomeSlot.coerceIn(0, 4)

            if (countdownSlot == 0) {
                item(key = "home_movable_countdown") {
                    MovableExamCountdownCard(
                        exams = exams,
                        studentClass = preferences.studentClass,
                        nowMillis = nowMillis,
                        currentSlot = countdownSlot,
                        onMoveSlot = onMoveCountdownSlot,
                        onSelectPrimaryExam = onSelectPrimaryExam,
                        onAddExam = onAddExam,
                        onEditExam = onEditExam,
                        onQuickAddPreset = onQuickAddPresetExam,
                    )
                }
            }

            // Daily Focus Target Ring (Study Target)
            item {
                DailyTargetRingCard(
                    todayFocusMinutes = todayFocusMinutes,
                    dailyGoalMinutes = preferences.dailyFocusGoalMinutes,
                    mockAttemptsCount = mockAttemptsCount,
                    recentDocsCount = recentDocsCount,
                    pendingMistakesCount = pendingMistakesCount,
                    onStartFocus = { onNavigate(NavTab.FOCUS) },
                    onOpenDocs = onOpenDocuments,
                    onOpenMistakes = onOpenMistakeNotebook,
                )
            }

            if (countdownSlot == 1) {
                item(key = "home_movable_countdown") {
                    MovableExamCountdownCard(
                        exams = exams,
                        studentClass = preferences.studentClass,
                        nowMillis = nowMillis,
                        currentSlot = countdownSlot,
                        onMoveSlot = onMoveCountdownSlot,
                        onSelectPrimaryExam = onSelectPrimaryExam,
                        onAddExam = onAddExam,
                        onEditExam = onEditExam,
                        onQuickAddPreset = onQuickAddPresetExam,
                    )
                }
            }

            // Daily Study Reminder Glass Card (below Study Target)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.glassWidget(shape = RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = StudyPalette.BrightCoral,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Daily Study Reminder",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = if (preferences.dailyReminderEnabled) {
                                            "Scheduled daily at ${formatReminderTime(preferences.dailyReminderHour, preferences.dailyReminderMinute)}"
                                        } else {
                                            "Turn on for a gentle daily nudge"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = preferences.dailyReminderEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled) {
                                        ensureNotifyPermissionAndRun {
                                            onUpdateDailyReminder(true, preferences.dailyReminderHour, preferences.dailyReminderMinute)
                                        }
                                    } else {
                                        onUpdateDailyReminder(false, preferences.dailyReminderHour, preferences.dailyReminderMinute)
                                    }
                                },
                                modifier = Modifier.testTag("daily_reminder_switch"),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            ensureNotifyPermissionAndRun {
                                                onUpdateDailyReminder(true, hour, minute)
                                                Toast.makeText(
                                                    context,
                                                    "Daily reminder set for ${formatReminderTime(hour, minute)}",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        },
                                        preferences.dailyReminderHour,
                                        preferences.dailyReminderMinute,
                                        false,
                                    ).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("set_reminder_time_btn"),
                            ) {
                                Text("Change Time")
                            }
                            Button(
                                onClick = {
                                    ensureNotifyPermissionAndRun {
                                        ExamReminderScheduler.showInstantNotification(
                                            context = context,
                                            title = "EasyPass Study Time",
                                            body = "Stay distraction-free and complete one focused block right now!",
                                            notificationId = 777_001,
                                        )
                                        Toast.makeText(context, "Reminder notification sent!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_reminder_btn"),
                            ) {
                                Text("Test Alert")
                            }
                        }
                    }
                }
            }

            if (countdownSlot == 2) {
                item(key = "home_movable_countdown") {
                    MovableExamCountdownCard(
                        exams = exams,
                        studentClass = preferences.studentClass,
                        nowMillis = nowMillis,
                        currentSlot = countdownSlot,
                        onMoveSlot = onMoveCountdownSlot,
                        onSelectPrimaryExam = onSelectPrimaryExam,
                        onAddExam = onAddExam,
                        onEditExam = onEditExam,
                        onQuickAddPreset = onQuickAddPresetExam,
                    )
                }
            }

            // Progress Analytics Card (below Study Target & Reminders)
            item {
                ProgressAnalyticsCard(
                    focusSessions = focusSessions,
                    mockAttempts = mockAttempts,
                    dailyGoalMinutes = preferences.dailyFocusGoalMinutes,
                )
            }

            if (countdownSlot == 3) {
                item(key = "home_movable_countdown") {
                    MovableExamCountdownCard(
                        exams = exams,
                        studentClass = preferences.studentClass,
                        nowMillis = nowMillis,
                        currentSlot = countdownSlot,
                        onMoveSlot = onMoveCountdownSlot,
                        onSelectPrimaryExam = onSelectPrimaryExam,
                        onAddExam = onAddExam,
                        onEditExam = onEditExam,
                        onQuickAddPreset = onQuickAddPresetExam,
                    )
                }
            }

            // Quick Prep Tools (placed below Progress Analytics)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Quick Prep Tools",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(
                        onClick = {
                            sharePlainText(
                                context,
                                "Share EasyPass",
                                com.example.groups.ShareLinkHelper.buildAppInviteMessage(
                                    preferences.studentName,
                                    preferences.studentClass,
                                ),
                            )
                        },
                        modifier = Modifier.testTag("home_quick_share_btn"),
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share EasyPass link with friends",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionCard(
                            title = "Study Videos",
                            subtitle = "Revision & One-Shot",
                            icon = Icons.Default.PlayCircleFilled,
                            accent = Color(0xFFDC2626),
                            container = Color(0xFFFEE2E2),
                            onClick = onOpenStudyVideos,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_videos_card"),
                        )
                        QuickActionCard(
                            title = "PDF & Docs",
                            subtitle = "Google & Local Files",
                            icon = Icons.Default.PictureAsPdf,
                            accent = Color(0xFF18181B),
                            container = Color(0xFFE4E4E7),
                            onClick = onOpenDocuments,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_docs_card"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionCard(
                            title = "Focus Timer",
                            subtitle = "Pomodoro & Zen",
                            icon = Icons.Default.Timer,
                            accent = Color(0xFF0D9488),
                            container = Color(0xFFCCFBF1),
                            onClick = { onNavigate(NavTab.FOCUS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_focus_card"),
                        )
                        QuickActionCard(
                            title = "Mock Tests",
                            subtitle = "Subject & Chapter",
                            icon = Icons.Default.Quiz,
                            accent = Color(0xFF7C3AED),
                            container = Color(0xFFEDE9FE),
                            onClick = { onNavigate(NavTab.TESTS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_mock_card"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionCard(
                            title = "Mistake Notes",
                            subtitle = if (pendingMistakesCount > 0) "$pendingMistakesCount to review" else "Auto-saved errors",
                            icon = Icons.Default.RateReview,
                            accent = StudyPalette.BiologyRose,
                            container = StudyPalette.BiologySoft,
                            onClick = onOpenMistakeNotebook,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_mistakes_card"),
                        )
                        QuickActionCard(
                            title = "AI Tutor",
                            subtitle = "Doubts & Quizzes",
                            icon = Icons.Default.AutoAwesome,
                            accent = Color(0xFF6D28D9),
                            container = Color(0xFFF3E8FF),
                            onClick = onOpenAiTutor,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_ai_tutor_card"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionCard(
                            title = "Notes & Formulas",
                            subtitle = "50 Chapters • Cards",
                            icon = Icons.Default.Style,
                            accent = StudyPalette.MathsViolet,
                            container = Color(0xFFEDE9FE),
                            onClick = onOpenFlashcards,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_flashcards_btn"),
                        )
                        QuickActionCard(
                            title = "Study Groups",
                            subtitle = "Invite & Revise",
                            icon = Icons.Default.Group,
                            accent = Color(0xFF047857),
                            container = Color(0xFFD1FAE5),
                            onClick = onOpenGroups,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_groups_card"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenPlayAnyVideo,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_play_any_video_btn"),
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Any Video", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenWebMode,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_web_mode_btn"),
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Study Web", maxLines = 1)
                        }
                    }
                }
            }

            if (countdownSlot == 4) {
                item(key = "home_movable_countdown") {
                    MovableExamCountdownCard(
                        exams = exams,
                        studentClass = preferences.studentClass,
                        nowMillis = nowMillis,
                        currentSlot = countdownSlot,
                        onMoveSlot = onMoveCountdownSlot,
                        onSelectPrimaryExam = onSelectPrimaryExam,
                        onAddExam = onAddExam,
                        onEditExam = onEditExam,
                        onQuickAddPreset = onQuickAddPresetExam,
                    )
                }
            }


            // Daily Motivation Quote Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "“$quoteOfDay”",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Creator credit footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "DEVELOPED BY REKIB",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Distraction-free exam prep for every student",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassTokens.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (glass.isDark) glass.cardFill else container.copy(alpha = 0.56f),
        modifier = modifier
            .glassWidget(shape = RoundedCornerShape(22.dp))
            .clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
