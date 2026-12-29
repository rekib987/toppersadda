package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.content.RevisionVideosCatalog
import com.example.data.local.FocusSessionEntity
import com.example.data.local.UserPreferences
import com.example.ui.DEFAULT_FOCUS_PRESETS
import com.example.ui.FocusLockMode
import com.example.ui.FocusPhase
import com.example.ui.FocusPreset
import com.example.ui.FocusTimerState
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.PillTag
import com.example.ui.components.formatTimerMMSS
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.TabularTimerStyle
import kotlin.math.cos
import kotlin.math.sin

private fun focusSubjectsForClass(studentClass: String): List<String> {
    return when (RevisionVideosCatalog.normalizeStudentClass(studentClass)) {
        "Class 6", "Class 7", "Class 8", "Class 9", "Class 10" ->
            listOf("Mathematics", "Science", "English", "Social Science", "Assamese", "Revision")
        else ->
            listOf("Physics", "Chemistry", "Mathematics", "Biology", "English", "Assamese", "Revision")
    }
}

@Composable
fun FocusScreen(
    state: FocusTimerState,
    sessions: List<FocusSessionEntity>,
    todayFocusMinutes: Int,
    preferences: UserPreferences,
    onSelectPreset: (FocusPreset) -> Unit,
    onCustomMinutes: (Int) -> Unit,
    onSelectPhase: (FocusPhase) -> Unit,
    onSelectSubject: (String) -> Unit,
    onToggleRunning: () -> Unit,
    onRequestStartFocus: () -> Unit = onToggleRunning,
    onSelectLockMode: (FocusLockMode) -> Unit = {},
    onConfirmLockModeAndStart: (FocusLockMode) -> Unit = {},
    onDismissLockModePicker: () -> Unit = {},
    onExitFocusLock: () -> Unit = {},
    onReset: () -> Unit,
    onFinishAndSave: () -> Unit,
    onToggleZenMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onDismissMessage: () -> Unit,
    onOpenInAppMedia: (InAppMediaRequest) -> Unit = {},
    onOpenPlayAnyVideo: () -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasDndAccess by remember { mutableStateOf(FocusLockHelper.hasDndAccess(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasDndAccess = FocusLockHelper.hasDndAccess(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val focusSubjects = remember(preferences.studentClass) {
        focusSubjectsForClass(preferences.studentClass)
    }

    if (state.isLockActive && state.lockMode == FocusLockMode.YOUTUBE_ONLY) {
        FocusLockedYouTubeHub(
            state = state,
            studentClass = preferences.studentClass,
            onToggleRunning = onToggleRunning,
            onFinishAndSave = onFinishAndSave,
            onExitFocusLock = onExitFocusLock,
            onOpenInAppMedia = onOpenInAppMedia,
            onOpenPlayAnyVideo = onOpenPlayAnyVideo,
        )
        return
    }

    if (state.isZenMode) {
        ZenFocusOverlay(
            state = state,
            onToggleRunning = onToggleRunning,
            onReset = onReset,
            onFinishAndSave = onFinishAndSave,
            onExitZen = {
                if (state.isLockActive) onExitFocusLock() else onToggleZenMode(false)
            },
        )
        return
    }

    if (state.showLockModePicker) {
        FocusLockModeDialog(
            durationMinutes = (state.totalSeconds / 60).coerceAtLeast(1),
            subject = state.selectedSubject,
            selectedMode = state.lockMode,
            hasDndAccess = hasDndAccess,
            onRequestDndSettings = { FocusLockHelper.openDndAccessSettings(context) },
            onConfirmStart = onConfirmLockModeAndStart,
            onDismiss = onDismissLockModePicker,
        )
    }

    var sliderMinutes by remember(state.selectedPreset.focusMinutes) {
        mutableFloatStateOf(state.selectedPreset.focusMinutes.toFloat())
    }

    val subjectBreakdown = remember(sessions) {
        sessions.groupBy { it.subject }
            .mapValues { entry -> entry.value.sumOf { it.durationMinutes } }
            .entries
            .sortedByDescending { it.value }
            .take(4)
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Focus Timer",
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Text(
                            text = "Enter flow state — zero noise, pure progress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onToggleZenMode(true) }
                            .testTag("enter_zen_mode_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.Fullscreen,
                                contentDescription = "Open fullscreen zen mode",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Zen",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }
            }

            // Completion celebration banner
            item {
                AnimatedVisibility(visible = state.lastCompletionMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StudyPalette.ChemistrySoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = StudyPalette.ChemistryGreen,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = state.lastCompletionMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF064E3B),
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onDismissMessage) {
                                Text("OK", color = StudyPalette.ChemistryGreen)
                            }
                        }
                    }
                }
            }

            // Glowing Focus Ring Card with serene artwork backdrop
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(StudyPalette.FocusZenBrush),
                ) {
                    LocalArtworkImage(
                        drawableRes = R.drawable.img_focus_calm,
                        contentDescription = stringResource(R.string.cd_focus_banner),
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color(0xAA0F172A))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Phase Switcher Pills
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FocusPhase.entries.forEach { phase ->
                                val selected = state.phase == phase
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) Color.White else Color.Transparent)
                                        .clickable { onSelectPhase(phase) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = when (phase) {
                                            FocusPhase.FOCUS -> "Focus"
                                            FocusPhase.SHORT_BREAK -> "Break"
                                            FocusPhase.LONG_BREAK -> "Long"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color(0xFF0F172A) else Color.White.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }

                        // Circular Progress Timer Ring
                        val targetProgress = if (state.totalSeconds > 0) {
                            1f - (state.remainingSeconds.toFloat() / state.totalSeconds.toFloat())
                        } else 0f
                        val animatedProgress by animateFloatAsState(
                            targetValue = targetProgress.coerceIn(0f, 1f),
                            animationSpec = tween(durationMillis = 450),
                            label = "focus_ring_progress",
                        )

                        Box(
                            modifier = Modifier.size(236.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 14.dp.toPx()
                                val inset = strokeWidth / 2f + 6.dp.toPx()
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                val topLeft = Offset(inset, inset)

                                drawArc(
                                    color = Color.White.copy(alpha = 0.16f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )

                                val sweep = 360f * animatedProgress
                                if (sweep > 0.5f) {
                                    drawArc(
                                        brush = Brush.sweepGradient(StudyPalette.FocusRingColors),
                                        startAngle = -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    )
                                }

                                // Glowing tip dot
                                val angleRad = Math.toRadians((-90f + sweep).toDouble())
                                val radius = arcSize.width / 2f
                                val cx = size.width / 2f + radius * cos(angleRad).toFloat()
                                val cy = size.height / 2f + radius * sin(angleRad).toFloat()
                                drawCircle(
                                    color = StudyPalette.SunGold,
                                    radius = 8.dp.toPx(),
                                    center = Offset(cx, cy),
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                PillTag(
                                    text = state.selectedSubject,
                                    containerColor = StudyPalette.forSubject(state.selectedSubject).copy(alpha = 0.85f),
                                    contentColor = Color.White,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = formatTimerMMSS(state.remainingSeconds),
                                    style = TabularTimerStyle.copy(fontSize = 48.sp, lineHeight = 52.sp),
                                    color = Color.White,
                                    modifier = Modifier.testTag("focus_timer_display"),
                                )
                                Text(
                                    text = if (state.isRunning) "Stay locked in" else state.selectedPreset.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                            }
                        }

                        // Action Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(52.dp),
                            ) {
                                IconButton(
                                    onClick = onReset,
                                    modifier = Modifier.testTag("focus_reset_btn"),
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reset timer", tint = Color.White)
                                }
                            }

                            Button(
                                onClick = onRequestStartFocus,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudyPalette.SunGold,
                                    contentColor = Color(0xFF0F172A),
                                ),
                                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                                modifier = Modifier.testTag("focus_start_pause_btn"),
                            ) {
                                Icon(
                                    imageVector = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (state.isRunning) "Pause timer" else "Start timer",
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (state.isRunning) "Pause" else "Start",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(52.dp),
                            ) {
                                IconButton(
                                    onClick = onFinishAndSave,
                                    modifier = Modifier.testTag("focus_save_btn"),
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Finish and save session", tint = StudyPalette.NeonMint)
                                }
                            }
                        }
                    }
                }
            }

            // Preset Duration Chips & Custom Slider
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Session Presets",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DEFAULT_FOCUS_PRESETS.forEach { preset ->
                                val selected = state.selectedPreset.id == preset.id
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            sliderMinutes = preset.focusMinutes.toFloat()
                                            onSelectPreset(preset)
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = "${preset.focusMinutes}m",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Custom Duration",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${sliderMinutes.toInt()} minutes",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = sliderMinutes,
                            onValueChange = { sliderMinutes = it },
                            onValueChangeFinished = { onCustomMinutes(sliderMinutes.toInt()) },
                            valueRange = 5f..120f,
                            steps = 22,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }
                }
            }

            // Focus Lock Mode Preview Card (2 options)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                            Text(
                                text = "Distraction Lock Mode",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            PillTag(
                                text = "Asked on Start",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val strictSelected = state.lockMode == FocusLockMode.STRICT_LOCK
                            val ytSelected = state.lockMode == FocusLockMode.YOUTUBE_ONLY
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (strictSelected) Color(0xFFE0E7FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = if (strictSelected) 2.dp else 1.dp,
                                        color = if (strictSelected) Color(0xFF4338CA) else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectLockMode(FocusLockMode.STRICT_LOCK) }
                                    .testTag("setup_mode_strict_card"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFF4338CA),
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Lock Screen",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF312E81),
                                    )
                                    Text(
                                        text = "Block all apps & distractions",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (ytSelected) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = if (ytSelected) 2.dp else 1.dp,
                                        color = if (ytSelected) Color(0xFFDC2626) else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectLockMode(FocusLockMode.YOUTUBE_ONLY) }
                                    .testTag("setup_mode_youtube_card"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Default.PlayCircleFilled,
                                        contentDescription = null,
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "YouTube Only",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF991B1B),
                                    )
                                    Text(
                                        text = "Allow lectures, block rest",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subject Tag Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "What are you studying?",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        focusSubjects.forEach { subject ->
                            val selected = state.selectedSubject == subject
                            val color = StudyPalette.forSubject(subject)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) color else MaterialTheme.colorScheme.surface,
                                shadowElevation = if (selected) 3.dp else 1.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSelectSubject(subject) },
                            ) {
                                Text(
                                    text = subject,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Sound & Vibration Toggles
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Text("Completion Chime", style = MaterialTheme.typography.titleSmall)
                            }
                            Switch(checked = preferences.focusSoundEnabled, onCheckedChange = onToggleSound)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(10.dp))
                                Text("Gentle Vibration", style = MaterialTheme.typography.titleSmall)
                            }
                            Switch(checked = preferences.focusVibrationEnabled, onCheckedChange = onToggleVibration)
                        }
                    }
                }
            }

            // Subject Breakdown Chart + Recent Focus Sessions
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Focus Log", style = MaterialTheme.typography.titleMedium)
                            PillTag(
                                text = "Today: ${todayFocusMinutes}m",
                                containerColor = StudyPalette.ChemistrySoft,
                                contentColor = StudyPalette.ChemistryGreen,
                            )
                        }
                        if (subjectBreakdown.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Default.SelfImprovement,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(36.dp),
                                )
                                Text(
                                    text = "Complete your first session to see your subject chart!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else {
                            val maxMins = subjectBreakdown.maxOf { it.value }.coerceAtLeast(1)
                            subjectBreakdown.forEach { (subject, mins) ->
                                val color = StudyPalette.forSubject(subject)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(subject, style = MaterialTheme.typography.labelLarge)
                                        Text("${mins} min", style = MaterialTheme.typography.labelMedium, color = color)
                                    }
                                    LinearProgressIndicator(
                                        progress = { mins.toFloat() / maxMins },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = color,
                                        trackColor = color.copy(alpha = 0.14f),
                                        strokeCap = StrokeCap.Round,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (sessions.isNotEmpty()) {
                items(sessions.take(5), key = { it.id }) { session ->
                    val color = StudyPalette.forSubject(session.subject)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(color),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(session.subject, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        session.modeLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            PillTag(
                                text = "+${session.durationMinutes} min",
                                containerColor = color.copy(alpha = 0.12f),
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
private fun ZenFocusOverlay(
    state: FocusTimerState,
    onToggleRunning: () -> Unit,
    onReset: () -> Unit,
    onFinishAndSave: () -> Unit,
    onExitZen: () -> Unit,
) {
    var showUnlockConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (state.isLockActive) {
            showUnlockConfirm = true
        } else {
            onExitZen()
        }
    }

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
                onExitZen()
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudyPalette.FocusZenBrush)
            .testTag("zen_focus_lock_overlay"),
    ) {
        LocalArtworkImage(
            drawableRes = R.drawable.img_focus_calm,
            contentDescription = stringResource(R.string.cd_focus_banner),
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xBB090E21))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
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
                    if (state.isLockActive) {
                        PillTag(
                            text = "LOCKED",
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White,
                        )
                    }
                    PillTag(
                        text = "${state.selectedSubject} • ${state.phase.label}",
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White,
                    )
                }
                IconButton(
                    onClick = {
                        if (state.isLockActive) showUnlockConfirm = true else onExitZen()
                    },
                    modifier = Modifier.testTag("exit_zen_mode_btn"),
                ) {
                    Icon(
                        imageVector = if (state.isLockActive) Icons.Default.LockOpen else Icons.Default.FullscreenExit,
                        contentDescription = if (state.isLockActive) "Unlock focus screen" else "Exit Zen mode",
                        tint = Color.White,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.isLockActive) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = StudyPalette.SunGold,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Text(
                    text = formatTimerMMSS(state.remainingSeconds),
                    style = TabularTimerStyle.copy(fontSize = 72.sp, lineHeight = 80.sp),
                    color = Color.White,
                )
                Text(
                    text = if (state.isLockActive) {
                        "Screen locked & distractions blocked. Stay focused until the timer ends."
                    } else {
                        "Put your phone face down. Only this block matters right now."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 310.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(50),
                ) {
                    Text("Reset", color = Color.White)
                }
                Button(
                    onClick = onToggleRunning,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudyPalette.SunGold,
                        contentColor = Color(0xFF0F172A),
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = if (state.isRunning) "Pause" else "Resume",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                OutlinedButton(
                    onClick = onFinishAndSave,
                    shape = RoundedCornerShape(50),
                ) {
                    Text("Done", color = StudyPalette.NeonMint)
                }
            }
        }
    }
}
