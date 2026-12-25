package com.dayline.postpole.utils

import com.dayline.postpole.data.model.CustomRecurrenceUnit
import com.dayline.postpole.data.model.FirstDayOfWeek
import com.dayline.postpole.data.model.RecurrenceFrequency
import com.dayline.postpole.data.model.RecurrenceRule
import com.dayline.postpole.data.model.ReminderType
import com.dayline.postpole.data.model.Task
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateTimeUtils {

    fun today(): LocalDate = LocalDate.now()

    fun parseDate(iso: String?): LocalDate? {
        if (iso.isNullOrBlank()) return null
        return runCatching { LocalDate.parse(iso) }.getOrNull()
    }

    fun formatEyebrowDate(date: LocalDate): String {
        val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()
        val monthName = date.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()
        return "$dayName / ${date.dayOfMonth} $monthName"
    }

    fun formatFullDate(date: LocalDate): String {
        val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        val monthName = date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        return "$dayName, ${date.dayOfMonth} $monthName"
    }

    fun formatMonthYear(yearMonth: YearMonth): String {
        val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        return "$monthName ${yearMonth.year}"
    }

    fun formatMonthOnly(yearMonth: YearMonth): String {
        return yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }

    fun formatTime(minutesSinceMidnight: Int?, use24Hour: Boolean = false): String? {
        if (minutesSinceMidnight == null) return null
        val clamped = minutesSinceMidnight.coerceIn(0, 1439)
        val time = LocalTime.of(clamped / 60, clamped % 60)
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        return time.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    fun formatTimelineTime(minutesSinceMidnight: Int?): String {
        if (minutesSinceMidnight == null) return "Anytime"
        val clamped = minutesSinceMidnight.coerceIn(0, 1439)
        val time = LocalTime.of(clamped / 60, clamped % 60)
        return time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    }

    fun formatRelativeDate(date: LocalDate?, reference: LocalDate = today()): String {
        if (date == null) return "Anytime"
        return when (date) {
            reference -> "Today"
            reference.plusDays(1) -> "Tomorrow"
            reference.minusDays(1) -> "Yesterday"
            else -> {
                if (date.isAfter(reference) && date.isBefore(reference.plusDays(7))) {
                    date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                } else {
                    val monthShort = date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                    "$monthShort ${date.dayOfMonth}"
                }
            }
        }
    }

    fun formatCompletedTimestamp(epochMs: Long?, use24Hour: Boolean = false, reference: LocalDate = today()): String {
        if (epochMs == null) return "Completed"
        val nowMs = System.currentTimeMillis()
        if (nowMs - epochMs < 60_000L) return "Completed just now"
        val zdt = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault())
        val date = zdt.toLocalDate()
        return when (date) {
            reference -> {
                val timeStr = formatTime(zdt.hour * 60 + zdt.minute, use24Hour) ?: ""
                "Completed · $timeStr"
            }
            reference.minusDays(1) -> "Completed · Yesterday"
            else -> "Completed · ${formatRelativeDate(date, reference)}"
        }
    }

    fun weekDatesFor(anchorDate: LocalDate, firstDayOfWeek: FirstDayOfWeek): List<LocalDate> {
        val startDow = if (firstDayOfWeek == FirstDayOfWeek.MONDAY) DayOfWeek.MONDAY else DayOfWeek.SUNDAY
        var cursor = anchorDate
        while (cursor.dayOfWeek != startDow) {
            cursor = cursor.minusDays(1)
        }
        return (0L..6L).map { cursor.plusDays(it) }
    }

    fun dayInitial(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "M"
        DayOfWeek.TUESDAY -> "T"
        DayOfWeek.WEDNESDAY -> "W"
        DayOfWeek.THURSDAY -> "T"
        DayOfWeek.FRIDAY -> "F"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "S"
    }

    fun orderedDaysOfWeek(firstDayOfWeek: FirstDayOfWeek): List<DayOfWeek> =
        if (firstDayOfWeek == FirstDayOfWeek.MONDAY) {
            listOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
            )
        } else {
            listOf(
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            )
        }

    fun monthGridCells(yearMonth: YearMonth, firstDayOfWeek: FirstDayOfWeek): List<LocalDate?> {
        val firstDay = yearMonth.atDay(1)
        val ordered = orderedDaysOfWeek(firstDayOfWeek)
        val leadingBlanks = ordered.indexOf(firstDay.dayOfWeek).coerceAtLeast(0)
        val cells = mutableListOf<LocalDate?>()
        repeat(leadingBlanks) { cells.add(null) }
        for (day in 1..yearMonth.lengthOfMonth()) {
            cells.add(yearMonth.atDay(day))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun isOverdue(task: Task, reference: LocalDate = today()): Boolean {
        if (!task.isActive) return false
        val due = parseDate(task.dueDateIso) ?: return false
        return due.isBefore(reference)
    }

    fun computeNextOccurrence(currentDueDate: LocalDate, rule: RecurrenceRule): LocalDate? {
        if (!rule.isRecurring) return null
        val interval = rule.interval.coerceAtLeast(1).toLong()
        val endDate = parseDate(rule.endDateIso)

        val next = when (rule.frequency) {
            RecurrenceFrequency.NONE -> return null
            RecurrenceFrequency.DAILY -> currentDueDate.plusDays(1)
            RecurrenceFrequency.WEEKLY -> currentDueDate.plusWeeks(1)
            RecurrenceFrequency.MONTHLY -> currentDueDate.plusMonths(1)
            RecurrenceFrequency.YEARLY -> currentDueDate.plusYears(1)
            RecurrenceFrequency.WEEKDAYS -> {
                var candidate = currentDueDate.plusDays(1)
                while (candidate.dayOfWeek == DayOfWeek.SATURDAY || candidate.dayOfWeek == DayOfWeek.SUNDAY) {
                    candidate = candidate.plusDays(1)
                }
                candidate
            }
            RecurrenceFrequency.CUSTOM -> {
                when (rule.unit) {
                    CustomRecurrenceUnit.DAYS -> currentDueDate.plusDays(interval)
                    CustomRecurrenceUnit.WEEKS -> {
                        if (rule.daysOfWeek.isEmpty()) {
                            currentDueDate.plusWeeks(interval)
                        } else {
                            // Check remaining days in current week first
                            val sortedDays = rule.daysOfWeek.filter { it in 1..7 }.sorted()
                            val currentIso = currentDueDate.dayOfWeek.value
                            val laterInWeek = sortedDays.firstOrNull { it > currentIso }
                            if (laterInWeek != null) {
                                currentDueDate.plusDays((laterInWeek - currentIso).toLong())
                            } else {
                                // Advance by `interval` weeks and pick the earliest selected day of that week
                                val startOfCurrentWeek = currentDueDate.minusDays((currentIso - 1).toLong())
                                val targetWeekStart = startOfCurrentWeek.plusWeeks(interval)
                                targetWeekStart.plusDays((sortedDays.first() - 1).toLong())
                            }
                        }
                    }
                    CustomRecurrenceUnit.MONTHS -> currentDueDate.plusMonths(interval)
                    CustomRecurrenceUnit.YEARS -> currentDueDate.plusYears(interval)
                }
            }
        }

        if (endDate != null && next.isAfter(endDate)) return null
        return next
    }

    fun computeReminderTriggerEpochMs(task: Task, zoneId: ZoneId = ZoneId.systemDefault()): Long? {
        if (!task.isActive || !task.reminder.isEnabled) return null
        val dueDate = parseDate(task.dueDateIso) ?: today()
        val dueTime = task.dueTimeMinutes?.let {
            LocalTime.of(it.coerceIn(0, 1439) / 60, it.coerceIn(0, 1439) % 60)
        } ?: LocalTime.of(9, 0)

        val dueDateTime = LocalDateTime.of(dueDate, dueTime)
        val triggerDateTime = when (task.reminder.type) {
            ReminderType.NONE -> return null
            ReminderType.AT_DUE_TIME -> dueDateTime
            ReminderType.TEN_MINUTES_BEFORE -> dueDateTime.minusMinutes(10)
            ReminderType.ONE_HOUR_BEFORE -> dueDateTime.minusHours(1)
            ReminderType.ONE_DAY_BEFORE -> dueDateTime.minusDays(1)
            ReminderType.CUSTOM -> {
                val customMin = task.reminder.customTimeMinutes ?: (dueTime.hour * 60 + dueTime.minute)
                val customTime = LocalTime.of(customMin.coerceIn(0, 1439) / 60, customMin.coerceIn(0, 1439) % 60)
                LocalDateTime.of(dueDate, customTime)
            }
        }
        return triggerDateTime.atZone(zoneId).toInstant().toEpochMilli()
    }
}
