package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class GlassThemeTokens(
    val isDark: Boolean,
    val baseBgStart: Color,
    val baseBgEnd: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val glowTertiary: Color,
    val cardFill: Color,
    val cardFillStrong: Color,
    val cardBorderBrush: Brush,
    val navFill: Color,
    val navBorderColor: Color,
    val clockFill: Color,
    val clockBorder: Color,
    val clockText: Color,
)

fun buildGlassTokens(presetId: String, isDark: Boolean): GlassThemeTokens {
    val (p, s, t) = when (presetId) {
        "emerald" -> Triple(Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFF06B6D4))
        "sunset" -> Triple(Color(0xFFF43F5E), Color(0xFFFB923C), Color(0xFF8B5CF6))
        "ocean" -> Triple(Color(0xFF2563EB), Color(0xFF06B6D4), Color(0xFFF59E0B))
        "violet" -> Triple(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF10B981))
        else -> Triple(Color(0xFF4F46E5), Color(0xFFF97316), Color(0xFF14B8A6))
    }

    return if (isDark) {
        val (bg1, bg2) = when (presetId) {
            "emerald" -> Color(0xFF04130F) to Color(0xFF0B221B)
            "sunset" -> Color(0xFF17070D) to Color(0xFF281018)
            "ocean" -> Color(0xFF050F21) to Color(0xFF0E1E3A)
            "violet" -> Color(0xFF0E0620) to Color(0xFF1D1038)
            else -> Color(0xFF080D1F) to Color(0xFF131B38)
        }
        GlassThemeTokens(
            isDark = true,
            baseBgStart = bg1,
            baseBgEnd = bg2,
            glowPrimary = p.copy(alpha = 0.34f),
            glowSecondary = s.copy(alpha = 0.24f),
            glowTertiary = t.copy(alpha = 0.24f),
            cardFill = Color.White.copy(alpha = 0.08f),
            cardFillStrong = Color(0xFF0F172A).copy(alpha = 0.62f),
            cardBorderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.30f),
                    Color.White.copy(alpha = 0.10f),
                    p.copy(alpha = 0.22f),
                )
            ),
            navFill = bg1.copy(alpha = 0.72f),
            navBorderColor = Color.White.copy(alpha = 0.18f),
            clockFill = Color.White.copy(alpha = 0.14f),
            clockBorder = Color.White.copy(alpha = 0.28f),
            clockText = Color.White,
        )
    } else {
        val (bg1, bg2) = when (presetId) {
            "emerald" -> Color(0xFFE9FBF3) to Color(0xFFDFF3F7)
            "sunset" -> Color(0xFFFFEFF3) to Color(0xFFFFF3E6)
            "ocean" -> Color(0xFFEAF3FF) to Color(0xFFE2F7FC)
            "violet" -> Color(0xFFF3ECFF) to Color(0xFFFCEBF5)
            else -> Color(0xFFEEF0FF) to Color(0xFFE8F7F5)
        }
        GlassThemeTokens(
            isDark = false,
            baseBgStart = bg1,
            baseBgEnd = bg2,
            glowPrimary = p.copy(alpha = 0.22f),
            glowSecondary = s.copy(alpha = 0.18f),
            glowTertiary = t.copy(alpha = 0.20f),
            cardFill = Color.White.copy(alpha = 0.62f),
            cardFillStrong = Color.White.copy(alpha = 0.78f),
            cardBorderBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color.White.copy(alpha = 0.42f),
                    p.copy(alpha = 0.20f),
                )
            ),
            navFill = Color.White.copy(alpha = 0.68f),
            navBorderColor = Color.White.copy(alpha = 0.85f),
            clockFill = Color.White.copy(alpha = 0.72f),
            clockBorder = Color.White.copy(alpha = 0.92f),
            clockText = Color(0xFF0F172A),
        )
    }
}

val LocalGlassTokens = staticCompositionLocalOf {
    buildGlassTokens(presetId = "indigo", isDark = false)
}

/**
 * Applies a crisp translucent glass widget surface with a luminous edge border
 * driven by the active EasyPass color theme and light/dark mode.
 */
fun Modifier.glassWidget(
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.dp,
    strong: Boolean = false,
): Modifier = composed {
    val glass = LocalGlassTokens.current
    this
        .clip(shape)
        .background(if (strong) glass.cardFillStrong else glass.cardFill, shape)
        .border(borderWidth, glass.cardBorderBrush, shape)
}

/**
 * Full-bleed atmospheric aurora backdrop behind all screens so translucent glass
 * widgets, cards, navigation bars, and corner clock pills softly refract color.
 */
@Composable
fun GlassAmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalGlassTokens.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(glass.baseBgStart, glass.baseBgEnd)
                )
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.glowPrimary, Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.10f),
                    radius = size.maxDimension * 0.56f,
                ),
                center = Offset(size.width * 0.14f, size.height * 0.10f),
                radius = size.maxDimension * 0.56f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.glowSecondary, Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.34f),
                    radius = size.maxDimension * 0.50f,
                ),
                center = Offset(size.width * 0.90f, size.height * 0.34f),
                radius = size.maxDimension * 0.50f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.glowTertiary, Color.Transparent),
                    center = Offset(size.width * 0.32f, size.height * 0.88f),
                    radius = size.maxDimension * 0.58f,
                ),
                center = Offset(size.width * 0.32f, size.height * 0.88f),
                radius = size.maxDimension * 0.58f,
            )
        }
        content()
    }
}

/**
 * Compact glass pill showing live local device time (e.g. 08:28 PM) in the corner of the app.
 */
@Composable
fun LiveCornerClockBadge(
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassTokens.current
    val formattedTime = remember(nowMillis / 1000L) {
        val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
        formatter.format(Date(nowMillis))
    }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(glass.clockFill, shape)
            .border(1.dp, glass.clockBorder, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("app_corner_clock"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = "Current time",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = formattedTime,
            style = TabularTimerStyle.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = glass.clockText,
            maxLines = 1,
        )
    }
}
