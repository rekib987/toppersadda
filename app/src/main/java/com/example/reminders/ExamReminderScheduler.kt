package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.ExamEntity
import java.util.Calendar

object ExamReminderScheduler {
    const val CHANNEL_ID = "topperfocus_exam_reminders"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_IS_DAILY = "extra_is_daily"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"

    private const val DAILY_REQUEST_CODE = 900_001

    private val REMINDER_OFFSETS_MILLIS = listOf(
        7L * 24 * 60 * 60 * 1000 to "7 days left",
        24L * 60 * 60 * 1000 to "Tomorrow is the day",
        3L * 60 * 60 * 1000 to "3 hours to go",
        0L to "Exam time is here",
    )

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Exam Reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Countdown alerts and daily study reminders for your upcoming exams"
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun scheduleExamReminders(context: Context, exam: ExamEntity) {
        cancelExamReminders(context, exam.id)
        if (!exam.remindersEnabled) return

        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()

        REMINDER_OFFSETS_MILLIS.forEachIndexed { index, (offsetMillis, label) ->
            val triggerAt = exam.targetEpochMillis - offsetMillis
            if (triggerAt > now + 5_000L) {
                val requestCode = requestCodeFor(exam.id, index)
                val title = when (offsetMillis) {
                    0L -> "${exam.name}: Starts Now!"
                    else -> "${exam.name} — $label"
                }
                val body = when (offsetMillis) {
                    0L -> "Stay calm, trust your preparation, and give it your absolute best!"
                    3L * 60 * 60 * 1000 -> "Final calm prep. Check your admit card, pens, and formula sheet."
                    24L * 60 * 60 * 1000 -> "Only 24 hours left! Review key formulas and get full sleep tonight."
                    else -> "Final week! Focus on high-weightage revision, PYQs, and timed mocks."
                }
                val pendingIntent = buildPendingIntent(
                    context = context,
                    requestCode = requestCode,
                    title = title,
                    body = body,
                    notificationId = requestCode,
                )
                scheduleInexactOrExact(alarmManager, triggerAt, pendingIntent)
            }
        }
    }

    fun cancelExamReminders(context: Context, examId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        REMINDER_OFFSETS_MILLIS.indices.forEach { index ->
            val requestCode = requestCodeFor(examId, index)
            val intent = Intent(context, ExamReminderReceiver::class.java)
            val existing = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (existing != null) {
                alarmManager.cancel(existing)
                existing.cancel()
            }
        }
    }

    fun scheduleDailyStudyReminder(context: Context, hour: Int, minute: Int) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val nextTrigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST_CODE,
            Intent(context, ExamReminderReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, "Time for your focus session!")
                putExtra(EXTRA_BODY, "Every distraction-free hour puts you ahead. Open EasyPass and start your timer.")
                putExtra(EXTRA_NOTIFICATION_ID, DAILY_REQUEST_CODE)
                putExtra(EXTRA_IS_DAILY, true)
                putExtra(EXTRA_HOUR, hour)
                putExtra(EXTRA_MINUTE, minute)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        scheduleInexactOrExact(alarmManager, nextTrigger, pendingIntent)
    }

    fun cancelDailyStudyReminder(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val existing = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST_CODE,
            Intent(context, ExamReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    fun showInstantNotification(context: Context, title: String, body: String, notificationId: Int) {
        ensureNotificationChannel(context)
        val intent = Intent(context, ExamReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        context.sendBroadcast(intent)
    }

    private fun scheduleInexactOrExact(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
    ) {
        // Use setAndAllowWhileIdle so no restricted SCHEDULE_EXACT_ALARM permission is required
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
        )
    }

    private fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        notificationId: Int,
    ): PendingIntent {
        val intent = Intent(context, ExamReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun requestCodeFor(examId: Long, offsetIndex: Int): Int {
        return ((examId % 50_000L) * 10L + offsetIndex).toInt() + 1000
    }
}
