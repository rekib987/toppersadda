package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import android.widget.Toast
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.ui.components.MajorUpcomingExamsCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ExamCountdownWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        refreshAll(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetsNow(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetsNow(context, appWidgetManager, intArrayOf(appWidgetId))
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_COUNTDOWN) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ExamCountdownWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        updateWidgetsNow(context, manager, ids)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_COUNTDOWN = "com.example.action.REFRESH_EXAM_COUNTDOWN_WIDGET"

        fun refreshAll(context: Context) {
            val appCtx = context.applicationContext
            val manager = AppWidgetManager.getInstance(appCtx)
            val ids = manager.getAppWidgetIds(ComponentName(appCtx, ExamCountdownWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                updateWidgetsNow(appCtx, manager, ids)
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, ExamCountdownWidgetProvider::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
                val successIntent = PendingIntent.getBroadcast(
                    context,
                    0,
                    Intent(context, ExamCountdownWidgetProvider::class.java).apply {
                        action = ACTION_REFRESH_COUNTDOWN
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                // Pass live RemoteViews preview so launcher pin dialog displays real time immediately.
                val previewViews = runCatching {
                    runBlocking(Dispatchers.IO) { buildLiveRemoteViews(context.applicationContext) }
                }.getOrNull()
                val extras = Bundle().apply {
                    if (previewViews != null) {
                        putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
                    }
                }
                return manager.requestPinAppWidget(provider, extras, successIntent).also { requested ->
                    if (!requested) {
                        Toast.makeText(
                            context,
                            "Long-press your phone home screen → Widgets → EasyPass to add the countdown.",
                            Toast.LENGTH_LONG,
                        ).show()
                    } else {
                        refreshAll(context)
                    }
                }
            }
            Toast.makeText(
                context,
                "Long-press your phone home screen → Widgets → EasyPass to add and move the countdown.",
                Toast.LENGTH_LONG,
            ).show()
            return false
        }

        private suspend fun buildLiveRemoteViews(context: Context): RemoteViews {
            val now = System.currentTimeMillis()
            val db = AppDatabase.getInstance(context)
            val savedExams = runCatching { db.appDao().getExamsSnapshot() }.getOrDefault(emptyList())
            val studentClass = runCatching {
                PreferencesManager(context).preferencesFlow.first().studentClass
            }.getOrDefault("AHSEC Board")

            val primaryOrNearest = savedExams.firstOrNull { it.isPrimary && it.targetEpochMillis > now }
                ?: savedExams.filter { it.targetEpochMillis > now }.minByOrNull { it.targetEpochMillis }
                ?: savedExams.firstOrNull { it.isPrimary }
                ?: savedExams.firstOrNull()

            val displayName: String
            val targetMillis: Long
            if (primaryOrNearest != null) {
                displayName = primaryOrNearest.name
                targetMillis = primaryOrNearest.targetEpochMillis
            } else {
                val preferredId = MajorUpcomingExamsCatalog.preferredPresetIdForClass(studentClass)
                val fallbackPreset = MajorUpcomingExamsCatalog.presets.firstOrNull { it.id == preferredId }
                    ?: MajorUpcomingExamsCatalog.presets.firstOrNull { it.id == "ahsec_boards" }
                    ?: MajorUpcomingExamsCatalog.presets.first()
                displayName = fallbackPreset.name
                targetMillis = MajorUpcomingExamsCatalog.nextOccurrenceMillis(fallbackPreset, now)
            }

            val diffMillis = (targetMillis - now).coerceAtLeast(0L)
            val totalMinutes = diffMillis / 60_000L
            val days = totalMinutes / (60L * 24L)
            val hours = (totalMinutes / 60L) % 24L
            val minutes = totalMinutes % 60L

            val dateFormatter = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("Asia/Kolkata")
            }
            val dateText = if (targetMillis <= now) {
                "Exam Day!"
            } else {
                dateFormatter.format(Date(targetMillis))
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1001,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            return RemoteViews(context.packageName, R.layout.widget_exam_countdown).apply {
                setTextViewText(R.id.widget_exam_name, displayName)
                setTextViewText(R.id.widget_exam_date, dateText)
                setTextViewText(R.id.widget_days_value, days.toString().padStart(2, '0'))
                setTextViewText(R.id.widget_hours_value, hours.toString().padStart(2, '0'))
                setTextViewText(R.id.widget_minutes_value, minutes.toString().padStart(2, '0'))
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
        }

        private suspend fun updateWidgetsNow(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
        ) {
            val views = buildLiveRemoteViews(context)
            appWidgetIds.forEach { widgetId ->
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
