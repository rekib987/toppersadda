package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExamEntity
import com.example.ui.theme.TabularTimerStyle
import com.example.widgets.ExamCountdownWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CardBgBrush = Brush.linearGradient(
    listOf(
        Color(0xFF0B0D11),
        Color(0xFF14171F),
        Color(0xFF1F1215),
    )
)
private val CrimsonAccent = Color(0xFFDC2626)
private val CrimsonBright = Color(0xFFEF4444)
private val TileDark = Color(0xFF1E222B)
private val TileStroke = Color(0xFF2F3542)

@Composable
fun MovableExamCountdownCard(
    exams: List<ExamEntity>,
    studentClass: String,
    nowMillis: Long,
    currentSlot: Int,
    maxSlot: Int = 4,
    onMoveSlot: (Int) -> Unit,
    onSelectPrimaryExam: (Long) -> Unit,
    onAddExam: () -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onQuickAddPreset: (MajorExamPreset, Long, ExamEntity?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showPresets by remember { mutableStateOf(false) }

    val primarySaved = remember(exams, nowMillis / 60_000L) {
        exams.firstOrNull { it.isPrimary && it.targetEpochMillis > nowMillis }
            ?: exams.filter { it.targetEpochMillis > nowMillis }.minByOrNull { it.targetEpochMillis }
            ?: exams.firstOrNull { it.isPrimary }
            ?: exams.firstOrNull()
    }

    val preferredPreset = remember(studentClass) {
        val preferredId = MajorUpcomingExamsCatalog.preferredPresetIdForClass(studentClass)
        MajorUpcomingExamsCatalog.presets.firstOrNull { it.id == preferredId }
            ?: MajorUpcomingExamsCatalog.presets.firstOrNull { it.id == "ahsec_boards" }
            ?: MajorUpcomingExamsCatalog.presets.first()
    }

    val displayName = primarySaved?.name ?: preferredPreset.name
    val displayCategory = primarySaved?.category ?: preferredPreset.category
    val targetMillis = primarySaved?.targetEpochMillis
        ?: MajorUpcomingExamsCatalog.nextOccurrenceMillis(preferredPreset, nowMillis)

    val diffMillis = (targetMillis - nowMillis).coerceAtLeast(0L)
    val totalSeconds = diffMillis / 1000L
    val days = totalSeconds / 86_400L
    val hours = (totalSeconds % 86_400L) / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L

    val dateLabel = remember(targetMillis) {
        SimpleDateFormat("EEE, dd MMM yyyy • hh:mm a", Locale.getDefault()).apply {
            timeZone = java.util.TimeZone.getTimeZone("Asia/Kolkata")
        }.format(Date(targetMillis))
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardBgBrush)
            .border(1.dp, Color(0xFF2D2A32), RoundedCornerShape(24.dp))
            .testTag("home_exam_countdown_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header row: Badge + Move Up/Down controls + Edit/Add button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CrimsonAccent,
                    ) {
                        Text(
                            text = "UPCOMING EXAM",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = displayCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onMoveSlot((currentSlot - 1).coerceAtLeast(0)) },
                        enabled = currentSlot > 0,
                        modifier = Modifier.testTag("countdown_move_up_btn"),
                    ) {
                        Icon(
                            Icons.Default.ArrowUpward,
                            contentDescription = "Move countdown up on Home screen",
                            tint = if (currentSlot > 0) Color.White else Color.White.copy(alpha = 0.28f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = { onMoveSlot((currentSlot + 1).coerceAtMost(maxSlot)) },
                        enabled = currentSlot < maxSlot,
                        modifier = Modifier.testTag("countdown_move_down_btn"),
                    ) {
                        Icon(
                            Icons.Default.ArrowDownward,
                            contentDescription = "Move countdown down on Home screen",
                            tint = if (currentSlot < maxSlot) Color.White else Color.White.copy(alpha = 0.28f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            if (primarySaved != null) {
                                onEditExam(primarySaved)
                            } else {
                                onQuickAddPreset(preferredPreset, targetMillis, null)
                            }
                        },
                        modifier = Modifier.testTag("countdown_edit_exam_btn"),
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit exam date",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Exam Title & Target Date
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = CrimsonBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (targetMillis <= nowMillis) "It's Exam Day — Best of luck!" else dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Live ticking Days : Hours : Min : Sec tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CountdownUnitTile(
                    value = days.toString().padStart(2, '0'),
                    label = "DAYS",
                    highlight = true,
                    modifier = Modifier.weight(1f),
                )
                CountdownUnitTile(
                    value = hours.toString().padStart(2, '0'),
                    label = "HOURS",
                    highlight = false,
                    modifier = Modifier.weight(1f),
                )
                CountdownUnitTile(
                    value = minutes.toString().padStart(2, '0'),
                    label = "MIN",
                    highlight = false,
                    modifier = Modifier.weight(1f),
                )
                CountdownUnitTile(
                    value = seconds.toString().padStart(2, '0'),
                    label = "SEC",
                    highlight = false,
                    modifier = Modifier.weight(1f),
                )
            }

            // Switcher pills when user has multiple saved exams
            if (exams.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    exams.forEach { exam ->
                        val isSelected = primarySaved?.id == exam.id
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) CrimsonAccent else Color.White.copy(alpha = 0.1f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectPrimaryExam(exam.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.PushPin,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Text(
                                    text = exam.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Action row: Pin movable Android Home Screen Widget + Add Exam + Toggle Upcoming List
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = { ExamCountdownWidgetProvider.requestPinWidget(context) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = CrimsonAccent,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pin_countdown_widget_btn"),
                ) {
                    Icon(
                        Icons.Default.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Move to Phone Home",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onAddExam() }
                        .testTag("countdown_add_exam_btn"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add custom exam",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }

                IconButton(
                    onClick = { showPresets = !showPresets },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .testTag("countdown_toggle_presets_btn"),
                ) {
                    Icon(
                        imageVector = if (showPresets) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Show upcoming major exams",
                        tint = Color.White,
                    )
                }
            }

            // Helpful subtle hint about moving inside app & on phone home screen
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    Icons.Default.OpenWith,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "Use arrows to move here, or tap \"Move to Phone Home\" for a movable widget.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.62f),
                )
            }

            // Expandable major exams quick picker
            AnimatedVisibility(visible = showPresets) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick Add Upcoming Exam",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MajorUpcomingExamsCatalog.presets.forEach { preset ->
                            val suggested = MajorUpcomingExamsCatalog.nextOccurrenceMillis(preset, nowMillis)
                            val existing = exams.firstOrNull {
                                it.name.equals(preset.name, ignoreCase = true) ||
                                    it.name.contains(preset.shortName, ignoreCase = true)
                            }
                            val presetDays = ((suggested - nowMillis).coerceAtLeast(0L) / 86_400_000L)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TileDark,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, if (existing?.isPrimary == true) CrimsonAccent else TileStroke, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onQuickAddPreset(preset, existing?.targetEpochMillis ?: suggested, existing)
                                    },
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = preset.shortName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = if (existing != null) "Edit • ${presetDays}d" else "In ${presetDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonBright,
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
private fun CountdownUnitTile(
    value: String,
    label: String,
    highlight: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(TileDark)
            .border(
                width = 1.dp,
                color = if (highlight) CrimsonAccent.copy(alpha = 0.7f) else TileStroke,
                shape = RoundedCornerShape(14.dp),
            )
            .padding(vertical = 10.dp),
    ) {
        Text(
            text = value,
            style = TabularTimerStyle.copy(
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (highlight) CrimsonBright else Color(0xFFD1D5DB),
            letterSpacing = 0.5.sp,
        )
    }
}
