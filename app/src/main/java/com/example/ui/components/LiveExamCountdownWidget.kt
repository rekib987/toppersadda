package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExamEntity
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.TabularTimerStyle
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class ExamTrackFilter(val label: String, val tag: String) {
    ALL("All Exams", "countdown_filter_all"),
    BOARD("Boards", "countdown_filter_board"),
    COMPETITIVE("Competitive", "countdown_filter_competitive"),
}

data class MajorExamPreset(
    val id: String,
    val name: String,
    val shortName: String,
    val category: String,
    val isBoard: Boolean,
    val typicalMonthZeroBased: Int,
    val typicalDay: Int,
    val hourOfDay: Int,
    val minute: Int,
    val colorIndex: Int,
    val gradientColors: List<Color>,
)

data class ResolvedUpcomingExam(
    val preset: MajorExamPreset,
    val targetMillis: Long,
    val savedExam: ExamEntity?,
) {
    val isSaved: Boolean get() = savedExam != null
    val isPinnedPrimary: Boolean get() = savedExam?.isPrimary == true
}

object MajorUpcomingExamsCatalog {
    val presets: List<MajorExamPreset> = listOf(
        MajorExamPreset(
            id = "jee_main_s1",
            name = "JEE Main (Session 1)",
            shortName = "JEE Main S1",
            category = "JEE Main",
            isBoard = false,
            typicalMonthZeroBased = Calendar.JANUARY,
            typicalDay = 22,
            hourOfDay = 9,
            minute = 0,
            colorIndex = 0,
            gradientColors = listOf(Color(0xFF1D4ED8), Color(0xFF4F46E5), Color(0xFF7C3AED)),
        ),
        MajorExamPreset(
            id = "ahsec_boards",
            name = "AHSEC Board (Class 12)",
            shortName = "AHSEC 12th",
            category = "AHSEC Board",
            isBoard = true,
            typicalMonthZeroBased = Calendar.MARCH,
            typicalDay = 11,
            hourOfDay = 9,
            minute = 0,
            colorIndex = 1,
            gradientColors = listOf(Color(0xFF991B1B), Color(0xFFDC2626), Color(0xFF111827)),
        ),
        MajorExamPreset(
            id = "cbse_10_boards",
            name = "CBSE Class 10 Boards",
            shortName = "CBSE 10th",
            category = "Class 10",
            isBoard = true,
            typicalMonthZeroBased = Calendar.FEBRUARY,
            typicalDay = 15,
            hourOfDay = 10,
            minute = 30,
            colorIndex = 2,
            gradientColors = listOf(Color(0xFF047857), Color(0xFF0D9488), Color(0xFF0891B2)),
        ),
        MajorExamPreset(
            id = "jee_main_s2",
            name = "JEE Main (Session 2)",
            shortName = "JEE Main S2",
            category = "JEE Main",
            isBoard = false,
            typicalMonthZeroBased = Calendar.APRIL,
            typicalDay = 2,
            hourOfDay = 9,
            minute = 0,
            colorIndex = 3,
            gradientColors = listOf(Color(0xFF4338CA), Color(0xFF6D28D9), Color(0xFFA21CAF)),
        ),
        MajorExamPreset(
            id = "neet_ug",
            name = "NEET UG",
            shortName = "NEET UG",
            category = "NEET UG",
            isBoard = false,
            typicalMonthZeroBased = Calendar.MAY,
            typicalDay = 2,
            hourOfDay = 14,
            minute = 0,
            colorIndex = 4,
            gradientColors = listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFDB2777)),
        ),
        MajorExamPreset(
            id = "cuet_ug",
            name = "CUET UG",
            shortName = "CUET UG",
            category = "CUET",
            isBoard = false,
            typicalMonthZeroBased = Calendar.MAY,
            typicalDay = 15,
            hourOfDay = 9,
            minute = 0,
            colorIndex = 5,
            gradientColors = listOf(Color(0xFFB45309), Color(0xFFD97706), Color(0xFFEA580C)),
        ),
        MajorExamPreset(
            id = "jee_adv",
            name = "JEE Advanced",
            shortName = "JEE Adv",
            category = "JEE Main",
            isBoard = false,
            typicalMonthZeroBased = Calendar.MAY,
            typicalDay = 24,
            hourOfDay = 9,
            minute = 0,
            colorIndex = 0,
            gradientColors = listOf(Color(0xFF312E81), Color(0xFF4C1D95), Color(0xFF6D28D9)),
        ),
    )

    fun nextOccurrenceMillis(preset: MajorExamPreset, nowMillis: Long): Long {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        if (preset.id == "ahsec_boards") {
            val fixed2027 = Calendar.getInstance(tz).apply {
                set(Calendar.YEAR, 2027)
                set(Calendar.MONTH, Calendar.MARCH)
                set(Calendar.DAY_OF_MONTH, 11)
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (fixed2027.timeInMillis > nowMillis) {
                return fixed2027.timeInMillis
            }
        }
        val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val candidate = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, nowCal.get(Calendar.YEAR))
            set(Calendar.MONTH, preset.typicalMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, preset.typicalDay)
            set(Calendar.HOUR_OF_DAY, preset.hourOfDay)
            set(Calendar.MINUTE, preset.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis <= nowMillis) {
            candidate.add(Calendar.YEAR, 1)
        }
        return candidate.timeInMillis
    }

    fun preferredPresetIdForClass(studentClass: String): String? = when (studentClass) {
        "Class 10" -> "cbse_10_boards"
        "AHSEC Board", "Class 12" -> "ahsec_boards"
        "JEE" -> "jee_main_s1"
        "NEET" -> "neet_ug"
        "CUET" -> "cuet_ug"
        else -> null
    }
}

@Composable
fun LiveExamCountdownWidget(
    exams: List<ExamEntity>,
    studentClass: String,
    nowMillis: Long,
    onCustomizeExam: (preset: MajorExamPreset, suggestedMillis: Long, existingExam: ExamEntity?) -> Unit,
    onQuickTrackAndPin: (preset: MajorExamPreset, targetMillis: Long, existingExam: ExamEntity?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf(ExamTrackFilter.ALL) }

    // Resolve next upcoming occurrence for each major exam, merging user's saved custom dates when present
    val resolvedExams = remember(exams, nowMillis / 60_000L) {
        MajorUpcomingExamsCatalog.presets.map { preset ->
            val matched = exams.firstOrNull { saved ->
                saved.name.equals(preset.name, ignoreCase = true) ||
                    (saved.name.contains(preset.shortName, ignoreCase = true)) ||
                    (preset.id == "neet_ug" && saved.category.equals("NEET UG", ignoreCase = true)) ||
                    (preset.id == "cuet_ug" && saved.category.equals("CUET", ignoreCase = true)) ||
                    (preset.id == "ahsec_boards" && (saved.category.equals("AHSEC Board", ignoreCase = true) || saved.name.contains("ahsec", ignoreCase = true))) ||
                    (preset.id == "cbse_10_boards" && saved.category.equals("Class 10", ignoreCase = true) && saved.name.contains("board", ignoreCase = true))
            }
            val target = matched?.targetEpochMillis?.takeIf { it > nowMillis }
                ?: matched?.targetEpochMillis
                ?: MajorUpcomingExamsCatalog.nextOccurrenceMillis(preset, nowMillis)
            ResolvedUpcomingExam(preset = preset, targetMillis = target, savedExam = matched)
        }.sortedBy { it.targetMillis }
    }

    val filteredExams = remember(resolvedExams, selectedFilter) {
        when (selectedFilter) {
            ExamTrackFilter.ALL -> resolvedExams
            ExamTrackFilter.BOARD -> resolvedExams.filter { it.preset.isBoard }
            ExamTrackFilter.COMPETITIVE -> resolvedExams.filter { !it.preset.isBoard }
        }
    }

    val defaultId = remember(studentClass, resolvedExams) {
        val preferred = MajorUpcomingExamsCatalog.preferredPresetIdForClass(studentClass)
        resolvedExams.firstOrNull { it.isPinnedPrimary }?.preset?.id
            ?: resolvedExams.firstOrNull { it.preset.id == preferred }?.preset?.id
            ?: resolvedExams.firstOrNull()?.preset?.id
            ?: MajorUpcomingExamsCatalog.presets.first().id
    }

    var selectedPresetId by remember(defaultId) { mutableStateOf(defaultId) }
    val activeItem = filteredExams.firstOrNull { it.preset.id == selectedPresetId }
        ?: filteredExams.firstOrNull()
        ?: resolvedExams.first()

    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val livePulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_countdown_widget"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header with pulsing LIVE indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(livePulseAlpha)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981)),
                        )
                        Text(
                            text = "LIVE EXAM COUNTDOWN",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF059669),
                        )
                    }
                    Text(
                        text = "Major Upcoming Exams",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Live exam countdown timer",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            // Filter Pills (All / Boards / Competitive)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ExamTrackFilter.entries.forEach { filter ->
                    val active = selectedFilter == filter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedFilter = filter
                                val nextList = when (filter) {
                                    ExamTrackFilter.ALL -> resolvedExams
                                    ExamTrackFilter.BOARD -> resolvedExams.filter { it.preset.isBoard }
                                    ExamTrackFilter.COMPETITIVE -> resolvedExams.filter { !it.preset.isBoard }
                                }
                                if (nextList.none { it.preset.id == selectedPresetId }) {
                                    nextList.firstOrNull()?.let { selectedPresetId = it.preset.id }
                                }
                            }
                            .testTag(filter.tag),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Featured Live Days / Hours / Minutes Countdown Panel
            AnimatedContent(
                targetState = activeItem,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                label = "featured_exam_transition",
            ) { item ->
                val parts = calculateCountdown(item.targetMillis, nowMillis)
                // Annual cycle progress ring based on 365 days
                val cycleProgress = (1f - (parts.days.toFloat() / 365f)).coerceIn(0.06f, 1f)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(item.preset.gradientColors)),
                ) {
                    // Subtle decorative progress arc background
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val arcDiameter = size.minDimension * 1.15f
                        val topLeft = Offset(
                            x = size.width - arcDiameter * 0.55f,
                            y = -arcDiameter * 0.25f,
                        )
                        drawArc(
                            color = Color.White.copy(alpha = 0.08f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = StudyPalette.SunGold.copy(alpha = 0.32f),
                            startAngle = -90f,
                            sweepAngle = 360f * cycleProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Top metadata badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PillTag(
                                    text = if (item.preset.isBoard) "BOARD EXAM" else "COMPETITIVE",
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White,
                                )
                                PillTag(
                                    text = if (item.isSaved) "Your Date" else "Est. Date",
                                    containerColor = if (item.isSaved) Color(0xFF10B981).copy(alpha = 0.85f)
                                    else StudyPalette.SunGold.copy(alpha = 0.92f),
                                    contentColor = if (item.isSaved) Color.White else Color(0xFF1E1B4B),
                                )
                            }
                            if (!parts.isExpired) {
                                Text(
                                    text = String.format(Locale.US, "%02ds", parts.seconds),
                                    style = TabularTimerStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = StudyPalette.SunGold,
                                )
                            }
                        }

                        // Exam Title & Target Date
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.preset.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (item.isSaved) {
                                    formatExamDateTime(item.targetMillis)
                                } else {
                                    "Expected: ${formatExamDateShort(item.targetMillis)} • tap Customize for exact date"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // Big Live Countdown Tiles: DAYS : HOURS : MINUTES
                        if (parts.isExpired) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Exam day has arrived! Stay calm and give it your best!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StudyPalette.SunGold,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                LiveUnitTile(
                                    value = parts.days.toString(),
                                    label = "DAYS",
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .testTag("countdown_days_value"),
                                )
                                Text(
                                    text = ":",
                                    style = TabularTimerStyle.copy(fontSize = 24.sp),
                                    color = StudyPalette.SunGold.copy(alpha = livePulseAlpha),
                                )
                                LiveUnitTile(
                                    value = String.format(Locale.US, "%02d", parts.hours),
                                    label = "HOURS",
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("countdown_hours_value"),
                                )
                                Text(
                                    text = ":",
                                    style = TabularTimerStyle.copy(fontSize = 24.sp),
                                    color = StudyPalette.SunGold.copy(alpha = livePulseAlpha),
                                )
                                LiveUnitTile(
                                    value = String.format(Locale.US, "%02d", parts.minutes),
                                    label = "MINUTES",
                                    highlight = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("countdown_minutes_value"),
                                )
                            }
                        }

                        // Action Buttons: Customize exact date / Pin & Remind
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    onQuickTrackAndPin(item.preset, item.targetMillis, item.savedExam)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudyPalette.SunGold,
                                    contentColor = Color(0xFF1E1B4B),
                                ),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .heightIn(min = 48.dp)
                                    .testTag("countdown_pin_btn"),
                            ) {
                                Icon(
                                    imageVector = when {
                                        item.isPinnedPrimary -> Icons.Default.BookmarkAdded
                                        item.isSaved -> Icons.Default.PushPin
                                        else -> Icons.Default.NotificationsActive
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        item.isPinnedPrimary -> "Pinned to Top"
                                        item.isSaved -> "Pin to Top"
                                        else -> "Track & Remind"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onCustomizeExam(item.preset, item.targetMillis, item.savedExam)
                                    }
                                    .testTag("countdown_customize_btn"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Set Date",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Horizontal Scrollable Strip of Other Major Upcoming Exams (Live d/h/m)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                filteredExams.forEach { item ->
                    val parts = calculateCountdown(item.targetMillis, nowMillis)
                    val isSelected = item.preset.id == activeItem.preset.id
                    val accent = item.preset.gradientColors.first()

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            accent.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) accent else Color.Transparent,
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable { selectedPresetId = item.preset.id }
                            .testTag("countdown_chip_${item.preset.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 14.dp, height = 4.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(accent),
                                )
                                if (item.isSaved) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Saved exam date",
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                            Text(
                                text = item.preset.shortName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = if (parts.isExpired) {
                                    "Exam day!"
                                } else {
                                    "${parts.days}d ${String.format(Locale.US, "%02d", parts.hours)}h ${String.format(Locale.US, "%02d", parts.minutes)}m"
                                },
                                style = TabularTimerStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = accent,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveUnitTile(
    value: String,
    label: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.17f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = TabularTimerStyle.copy(
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = if (highlight) StudyPalette.SunGold else Color.White,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
            )
        }
    }
}
