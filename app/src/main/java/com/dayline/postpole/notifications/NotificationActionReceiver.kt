package com.dayline.postpole.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.dayline.postpole.DaylineApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID) ?: return
        val notificationId = ReminderScheduler.requestCodeForTask(taskId)
        NotificationManagerCompat.from(context).cancel(notificationId)

        when (intent.action) {
            ReminderScheduler.ACTION_MARK_DONE -> {
                val pendingResult = goAsync()
                val app = context.applicationContext as? DaylineApplication
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        app?.repository?.let { repo ->
                            if (!repo.isLoaded.value) repo.initialize()
                            val existing = repo.state.value.tasks.find { it.id == taskId }
                            if (existing != null && !existing.isCompleted) {
                                repo.toggleTaskCompletion(taskId)
                            }
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ReminderScheduler.ACTION_SNOOZE -> {
                val title = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_TITLE) ?: "Task reminder"
                val notes = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_NOTES).orEmpty()
                ReminderScheduler(context.applicationContext).scheduleSnooze(taskId, title, notes, 15L)
            }
        }
    }
}
