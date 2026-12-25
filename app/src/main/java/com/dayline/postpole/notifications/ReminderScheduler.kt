package com.dayline.postpole.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.dayline.postpole.data.model.Task
import com.dayline.postpole.data.repository.ReminderSchedulerContract
import com.dayline.postpole.utils.DateTimeUtils

class ReminderScheduler(private val context: Context) : ReminderSchedulerContract {

    companion object {
        const val CHANNEL_ID = "dayline_task_reminders"
        const val CHANNEL_NAME = "Task Reminders"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_NOTES = "extra_task_notes"
        const val ACTION_MARK_DONE = "com.dayline.postpole.ACTION_MARK_DONE"
        const val ACTION_SNOOZE = "com.dayline.postpole.ACTION_SNOOZE"

        fun requestCodeForTask(taskId: String): Int = taskId.hashCode() and 0x7FFFFFFF

        fun ensureNotificationChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Local reminders for your scheduled Dayline tasks"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    init {
        ensureNotificationChannel(context)
    }

    override fun scheduleReminder(task: Task) {
        cancelReminder(task.id)
        if (!task.isActive || !task.reminder.isEnabled) return
        val triggerAtMs = DateTimeUtils.computeReminderTriggerEpochMs(task) ?: return
        if (triggerAtMs <= System.currentTimeMillis()) return
        scheduleAt(task.id, task.title, task.notes, triggerAtMs)
    }

    fun scheduleSnooze(taskId: String, title: String, notes: String, delayMinutes: Long = 15L) {
        val triggerAtMs = System.currentTimeMillis() + delayMinutes * 60_000L
        scheduleAt(taskId, title, notes, triggerAtMs)
    }

    private fun scheduleAt(taskId: String, title: String, notes: String, triggerAtMs: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, title)
            putExtra(EXTRA_TASK_NOTES, notes)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeForTask(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }

    override fun cancelReminder(taskId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeForTask(taskId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    override fun rescheduleAll(tasks: List<Task>) {
        tasks.filter { it.isActive && it.reminder.isEnabled }.forEach { scheduleReminder(it) }
    }

    override fun cancelAll(taskIds: List<String>) {
        taskIds.forEach { cancelReminder(it) }
    }
}
