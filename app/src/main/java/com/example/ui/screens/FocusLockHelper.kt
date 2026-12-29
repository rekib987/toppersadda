package com.example.ui.screens

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.FocusLockMode
import com.example.ui.components.PillTag
import com.example.ui.theme.StudyPalette

object FocusLockHelper {
    private var previousDndFilter: Int? = null

    fun hasDndAccess(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return nm.isNotificationPolicyAccessGranted
    }

    fun openDndAccessSettings(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun enableDndIfPermitted(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        if (!nm.isNotificationPolicyAccessGranted) return false
        return runCatching {
            if (previousDndFilter == null) {
                previousDndFilter = nm.currentInterruptionFilter
            }
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            true
        }.getOrDefault(false)
    }

    fun restoreDndIfChanged(context: Context) {
        val restoreTo = previousDndFilter ?: return
        previousDndFilter = null
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (!nm.isNotificationPolicyAccessGranted) return
        runCatching { nm.setInterruptionFilter(restoreTo) }
    }

    fun startScreenLock(context: Context) {
        val activity = context.findActivitySafely() ?: return
        runCatching {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.startLockTask()
        }
    }

    fun stopScreenLock(context: Context) {
        val activity = context.findActivitySafely() ?: return
        runCatching {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.stopLockTask()
        }
    }

    private tailrec fun Context.findActivitySafely(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivitySafely()
        else -> null
    }
}

@Composable
fun FocusLockModeDialog(
    durationMinutes: Int,
    subject: String,
    selectedMode: FocusLockMode,
    hasDndAccess: Boolean,
    onRequestDndSettings: () -> Unit,
    onConfirmStart: (FocusLockMode) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("focus_lock_mode_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF4338CA))
                            )
                        )
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PillTag(
                            text = "$durationMinutes MIN • $subject",
                            containerColor = StudyPalette.SunGold,
                            contentColor = Color(0xFF1E1B4B),
                        )
                        Text(
                            text = "Choose Focus Lock Mode",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = "Pick how strictly EasyPass should protect this study session.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                }

                // Option 1: Lock screen & block all distractions
                FocusModeOptionCard(
                    title = "1. Lock Screen & Block All",
                    subtitle = "Pins EasyPass fullscreen, keeps screen on, blocks switching to other apps & silences alerts when DND access is enabled.",
                    icon = Icons.Default.Lock,
                    accent = Color(0xFF4338CA),
                    softBg = Color(0xFFE0E7FF),
                    highlighted = selectedMode == FocusLockMode.STRICT_LOCK,
                    tag = "lock_mode_strict_option",
                    onClick = { onConfirmStart(FocusLockMode.STRICT_LOCK) },
                )

                // Option 2: Allow only YouTube (block other apps)
                FocusModeOptionCard(
                    title = "2. Allow Only YouTube",
                    subtitle = "Blocks all other apps using Screen Pinning while keeping EasyPass's distraction-free YouTube Study Player open with your live timer.",
                    icon = Icons.Default.PlayCircleFilled,
                    accent = Color(0xFFDC2626),
                    softBg = Color(0xFFFEE2E2),
                    highlighted = selectedMode == FocusLockMode.YOUTUBE_ONLY,
                    tag = "lock_mode_youtube_option",
                    onClick = { onConfirmStart(FocusLockMode.YOUTUBE_ONLY) },
                )

                // Optional DND Permission Helper Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (hasDndAccess) StudyPalette.ChemistrySoft.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (hasDndAccess) Icons.Default.Shield else Icons.Default.NotificationsOff,
                            contentDescription = null,
                            tint = if (hasDndAccess) StudyPalette.ChemistryGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (hasDndAccess) "Do Not Disturb blocking ready"
                            else "Enable DND access to auto-silence other apps' alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (!hasDndAccess) {
                            TextButton(
                                onClick = onRequestDndSettings,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("Enable", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Text(
                    text = "Tip: Android Screen Pinning locks other apps safely without invasive accessibility permissions.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
private fun FocusModeOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    softBg: Color,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (highlighted) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (highlighted) 2.dp else 1.dp,
                color = if (highlighted) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp),
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(softBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text("Start with this Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
