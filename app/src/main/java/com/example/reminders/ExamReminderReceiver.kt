package com.example.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class ExamReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ExamReminderScheduler.EXTRA_TITLE) ?: "Exam Reminder"
        val body = intent.getStringExtra(ExamReminderScheduler.EXTRA_BODY)
            ?: "Stay focused on your goal and keep revising!"
        val notificationId = intent.getIntExtra(
            ExamReminderScheduler.EXTRA_NOTIFICATION_ID,
            System.currentTimeMillis().toInt(),
        )
        val isDaily = intent.getBooleanExtra(ExamReminderScheduler.EXTRA_IS_DAILY, false)

        if (isDaily) {
            val hour = intent.getIntExtra(ExamReminderScheduler.EXTRA_HOUR, 18)
            val minute = intent.getIntExtra(ExamReminderScheduler.EXTRA_MINUTE, 0)
            ExamReminderScheduler.scheduleDailyStudyReminder(context, hour, minute)
        }

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (!canNotify) return

        ExamReminderScheduler.ensureNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, ExamReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
