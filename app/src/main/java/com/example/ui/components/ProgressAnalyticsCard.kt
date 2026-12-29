package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FocusSessionEntity
import com.example.data.local.MockAttemptEntity
import com.example.ui.theme.StudyPalette
import com.example.ui.theme.TabularTimerStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class AnalyticsTab(val label: String, val tag: String) {
    FOCUS("Weekly Focus", "analytics_tab_focus"),
    MOCKS("Mock Trend", "analytics_tab_mocks"),
}

private data class DayFocusBar(
    val label: String,
    val minutes: Int,
    val isToday: Boolean,
)

@Composable
fun DailyTargetRingCard(
    todayFocusMinutes: Int,
    dailyGoalMinutes: Int,
    mockAttemptsCount: Int,
    recentDocsCount: Int,
    pendingMistakesCount: Int,
    onStartFocus: () -> Unit,
    onOpenDocs: () -> Unit,
    onOpenMistakes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeGoal = dailyGoalMinutes.coerceAtLeast(1)
    val rawProgress = (todayFocusMinutes.toFloat() / safeGoal).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 650),
        label = "target_ring_progress",
    )
    val remaining = (safeGoal - todayFocusMinutes).coerceAtLeast(0)
    val nudgeText = when {
        todayFocusMinutes >= safeGoal -> "Daily target crushed! Lock it in with a quick revision."
        todayFocusMinutes == 0 -> "Start a 25m sprint to get your daily ring moving."
        remaining <= 20 -> "Only ${remaining}m left to hit today's focus target!"
        else -> "${remaining}m left today — stay steady and distraction-free."
    }
    val ringColor = if (todayFocusMinutes >= safeGoal) StudyPalette.ChemistryGreen else MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_target_ring_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Circular Daily Target Ring
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(46.dp))
                    .clickable { onStartFocus() },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(86.dp)) {
                    val stroke = 9.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(rawProgress * 100).toInt()}%",
                        style = TabularTimerStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
                        color = ringColor,
                    )
                    Text(
                        text = "${todayFocusMinutes}/${safeGoal}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            // Right Side: Smart Nudge + Compact Metrics
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Today's Focus Target",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = nudgeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactMetricPill(
                        value = "$mockAttemptsCount",
                        label = "Mocks",
                        color = StudyPalette.MathsViolet,
                        modifier = Modifier.weight(1f),
                    )
                    CompactMetricPill(
                        value = "$recentDocsCount",
                        label = "Docs",
                        color = StudyPalette.ChemistryGreen,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenDocs() }
                            .testTag("momentum_docs_pill"),
                    )
                    CompactMetricPill(
                        value = "$pendingMistakesCount",
                        label = "Mistakes",
                        color = StudyPalette.BiologyRose,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenMistakes() }
                            .testTag("momentum_mistakes_pill"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactMetricPill(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ProgressAnalyticsCard(
    focusSessions: List<FocusSessionEntity>,
    mockAttempts: List<MockAttemptEntity>,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(AnalyticsTab.FOCUS) }

    val weeklyBars = remember(focusSessions) {
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayMs = 24L * 60 * 60 * 1000
        (6 downTo 0).map { offset ->
            val dayStart = todayCal.timeInMillis - offset * dayMs
            val dayEnd = dayStart + dayMs
            val mins = focusSessions
                .filter { it.completedAtMillis in dayStart until dayEnd }
                .sumOf { it.durationMinutes }
            DayFocusBar(
                label = dayFmt.format(Date(dayStart)).take(3),
                minutes = mins,
                isToday = offset == 0,
            )
        }
    }
    val totalWeeklyMinutes = remember(weeklyBars) { weeklyBars.sumOf { it.minutes } }

    // Reverse to chronological order (oldest -> latest) for trend chart
    val mockPercentages = remember(mockAttempts) {
        mockAttempts.take(8).reversed().map { attempt ->
            if (attempt.maxScore > 0) {
                ((attempt.score.coerceAtLeast(0).toFloat() / attempt.maxScore.toFloat()) * 100f).coerceIn(0f, 100f)
            } else {
                0f
            }
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("progress_analytics_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header + Toggle Switcher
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
                        imageVector = if (activeTab == AnalyticsTab.FOCUS) Icons.Default.BarChart else Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Progress Analytics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    AnalyticsTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { activeTab = tab }
                                .testTag(tab.tag),
                        ) {
                            Text(
                                text = if (tab == AnalyticsTab.FOCUS) "Focus" else "Scores",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "analytics_switch",
            ) { tab ->
                when (tab) {
                    AnalyticsTab.FOCUS -> WeeklyFocusChartSection(
                        bars = weeklyBars,
                        totalMinutes = totalWeeklyMinutes,
                        dailyGoalMinutes = dailyGoalMinutes,
                    )
                    AnalyticsTab.MOCKS -> MockScoreTrendSection(
                        percentages = mockPercentages,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyFocusChartSection(
    bars: List<DayFocusBar>,
    totalMinutes: Int,
    dailyGoalMinutes: Int,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val mutedColor = MaterialTheme.colorScheme.primaryContainer
    val goalLineColor = StudyPalette.ChemistryGreen
    val maxVal = maxOf(dailyGoalMinutes, bars.maxOfOrNull { it.minutes } ?: 0, 30)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Last 7 Days Focus Time",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PillTag(
                text = "${totalMinutes}m total",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        if (totalMinutes == 0) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Complete your first focus session today to watch your 7-day bar chart grow!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
        ) {
            val count = bars.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.56f).coerceAtMost(32.dp.toPx())
            val chartBottom = size.height - 6.dp.toPx()
            val chartTop = 8.dp.toPx()
            val usableHeight = (chartBottom - chartTop).coerceAtLeast(1f)

            // Dashed daily goal line
            val goalRatio = (dailyGoalMinutes.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f)
            val goalY = chartBottom - (usableHeight * goalRatio)
            drawLine(
                color = goalLineColor.copy(alpha = 0.55f),
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
            )

            bars.forEachIndexed { idx, bar ->
                val xCenter = slotWidth * idx + slotWidth / 2f
                val left = xCenter - barWidth / 2f
                // Background track
                drawRoundRect(
                    color = mutedColor.copy(alpha = 0.3f),
                    topLeft = Offset(left, chartTop),
                    size = Size(barWidth, usableHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                )
                if (bar.minutes > 0) {
                    val ratio = (bar.minutes.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                    val h = usableHeight * ratio
                    drawRoundRect(
                        color = if (bar.isToday) primaryColor else primaryColor.copy(alpha = 0.68f),
                        topLeft = Offset(left, chartBottom - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEach { bar ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (bar.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (bar.isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (bar.minutes > 0) {
                        Text(
                            text = "${bar.minutes}m",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockScoreTrendSection(
    percentages: List<Float>,
) {
    val lineColor = MaterialTheme.colorScheme.secondary
    val fillStart = lineColor.copy(alpha = 0.32f)
    val latest = percentages.lastOrNull()?.toInt()
    val delta = if (percentages.size >= 2) {
        (percentages.last() - percentages.first()).toInt()
    } else null

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Recent Mock Accuracy %",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (latest != null) {
                val deltaSuffix = when {
                    delta == null -> ""
                    delta > 0 -> " • +${delta}%"
                    delta < 0 -> " • ${delta}%"
                    else -> " • steady"
                }
                PillTag(
                    text = "$latest% latest$deltaSuffix",
                    containerColor = if ((delta ?: 0) >= 0) StudyPalette.ChemistrySoft else StudyPalette.BiologySoft,
                    contentColor = if ((delta ?: 0) >= 0) StudyPalette.ChemistryGreen else StudyPalette.BiologyRose,
                )
            }
        }

        if (percentages.size < 2) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (percentages.isEmpty()) {
                        "Attempt your first mock test to see your accuracy trend line here."
                    } else {
                        "Latest score: ${percentages.first().toInt()}%. Take one more mock test to unlock your trend curve!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
            ) {
                val leftPad = 10.dp.toPx()
                val rightPad = 10.dp.toPx()
                val topPad = 12.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                // Horizontal 50% & 100% guides
                listOf(0f, 0.5f, 1f).forEach { level ->
                    val y = topPad + usableH * (1f - level)
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.18f),
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val stepX = usableW / (percentages.size - 1).coerceAtLeast(1)
                val points = percentages.mapIndexed { idx, pct ->
                    val x = leftPad + idx * stepX
                    val y = topPad + usableH * (1f - (pct / 100f).coerceIn(0f, 1f))
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, size.height - bottomPad)
                    lineTo(points.first().x, size.height - bottomPad)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(listOf(fillStart, Color.Transparent)),
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
                points.forEachIndexed { idx, pt ->
                    drawCircle(
                        color = if (idx == points.lastIndex) StudyPalette.SunGold else lineColor,
                        radius = if (idx == points.lastIndex) 5.5.dp.toPx() else 4.dp.toPx(),
                        center = pt,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = pt,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Earlier", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${percentages.size} mocks tracked", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Latest", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = lineColor)
            }
        }
    }
}
