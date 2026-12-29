package com.example.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).appDao()
                dao.getExamsWithReminders().forEach { exam ->
                    ExamReminderScheduler.scheduleExamReminders(context, exam)
                }
                val prefs = PreferencesManager(context).preferencesFlow.first()
                if (prefs.dailyReminderEnabled) {
                    ExamReminderScheduler.scheduleDailyStudyReminder(
                        context,
                        prefs.dailyReminderHour,
                        prefs.dailyReminderMinute,
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
