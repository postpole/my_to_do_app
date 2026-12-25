package com.dayline.postpole.data.model

import kotlinx.serialization.Serializable
import java.util.UUID

const val CURRENT_SCHEMA_VERSION = 1

@Serializable
enum class TaskPriority(val label: String, val sortWeight: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3)
}

@Serializable
enum class TaskStatus {
    ACTIVE,
    COMPLETED,
    ARCHIVED
}

@Serializable
enum class ReminderType(val label: String) {
    NONE("No reminder"),
    AT_DUE_TIME("At due time"),
    TEN_MINUTES_BEFORE("10 minutes before"),
    ONE_HOUR_BEFORE("1 hour before"),
    ONE_DAY_BEFORE("1 day before"),
    CUSTOM("Custom time")
}

@Serializable
data class TaskReminder(
    val type: ReminderType = ReminderType.NONE,
    val customTimeMinutes: Int? = null
) {
    val isEnabled: Boolean get() = type != ReminderType.NONE
}

@Serializable
enum class RecurrenceFrequency(val label: String) {
    NONE("Never"),
    DAILY("Every day"),
    WEEKLY("Every week"),
    MONTHLY("Every month"),
    YEARLY("Every year"),
    WEEKDAYS("Weekdays"),
    CUSTOM("Custom")
}

@Serializable
enum class CustomRecurrenceUnit(val singular: String, val plural: String) {
    DAYS("day", "days"),
    WEEKS("week", "weeks"),
    MONTHS("month", "months"),
    YEARS("year", "years")
}

@Serializable
data class RecurrenceRule(
    val frequency: RecurrenceFrequency = RecurrenceFrequency.NONE,
    val interval: Int = 1,
    val unit: CustomRecurrenceUnit = CustomRecurrenceUnit.WEEKS,
    val daysOfWeek: Set<Int> = emptySet(), // ISO-8601: 1 = Monday .. 7 = Sunday
    val endDateIso: String? = null // YYYY-MM-DD
) {
    val isRecurring: Boolean get() = frequency != RecurrenceFrequency.NONE

    fun summaryLabel(): String = when (frequency) {
        RecurrenceFrequency.NONE -> "Never"
        RecurrenceFrequency.DAILY -> "Every day"
        RecurrenceFrequency.WEEKLY -> "Every week"
        RecurrenceFrequency.MONTHLY -> "Every month"
        RecurrenceFrequency.YEARLY -> "Every year"
        RecurrenceFrequency.WEEKDAYS -> "Weekdays"
        RecurrenceFrequency.CUSTOM -> {
            val unitText = if (interval == 1) unit.singular else unit.plural
            if (interval == 1) "Every $unitText" else "Every $interval $unitText"
        }
    }
}

@Serializable
data class Subtask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val dueDateIso: String? = null, // YYYY-MM-DD
    val dueTimeMinutes: Int? = null, // 0..1439
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val listId: String? = null,
    val subtasks: List<Subtask> = emptyList(),
    val reminder: TaskReminder = TaskReminder(),
    val recurrence: RecurrenceRule = RecurrenceRule(),
    val status: TaskStatus = TaskStatus.ACTIVE,
    val sortOrder: Int = 0,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val completedAtEpochMs: Long? = null
) {
    val isCompleted: Boolean get() = status == TaskStatus.COMPLETED
    val isArchived: Boolean get() = status == TaskStatus.ARCHIVED
    val isActive: Boolean get() = status == TaskStatus.ACTIVE
}

@Serializable
data class TaskList(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: Long = 0xFFDDF0A7,
    val sortOrder: Int = 0,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
enum class AppThemeMode(val label: String) {
    DARK("Dark only"),
    LIGHT("Light"),
    SYSTEM("System default")
}

@Serializable
enum class FirstDayOfWeek(val label: String) {
    MONDAY("Monday"),
    SUNDAY("Sunday")
}

@Serializable
enum class TaskSortOption(val label: String) {
    DUE_DATE("Due date"),
    CREATED_DATE("Creation date"),
    PRIORITY("Priority"),
    ALPHABETICAL("Alphabetical"),
    MANUAL("Manual order")
}

@Serializable
enum class TaskFilterStatus(val label: String) {
    INCOMPLETE("Incomplete"),
    ALL("All tasks"),
    COMPLETED("Completed"),
    OVERDUE("Overdue"),
    ARCHIVED("Archived")
}

@Serializable
data class ApplicationSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val firstDayOfWeek: FirstDayOfWeek = FirstDayOfWeek.MONDAY,
    val defaultSort: TaskSortOption = TaskSortOption.DUE_DATE,
    val defaultReminder: ReminderType = ReminderType.NONE,
    val notificationsEnabled: Boolean = true,
    val use24HourTime: Boolean = false,
    val reducedMotion: Boolean = false
)

@Serializable
data class ApplicationState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val tasks: List<Task> = emptyList(),
    val lists: List<TaskList> = emptyList(),
    val lastModifiedEpochMs: Long = System.currentTimeMillis()
)

@Serializable
data class BackupData(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0.0",
    val tasks: List<Task> = emptyList(),
    val lists: List<TaskList> = emptyList(),
    val settings: ApplicationSettings? = null
)

enum class ImportMode {
    MERGE,
    REPLACE
}

data class BackupValidationResult(
    val isValid: Boolean,
    val backupData: BackupData? = null,
    val errorMessage: String? = null,
    val duplicateTaskCount: Int = 0,
    val duplicateListCount: Int = 0
)

sealed class UndoAction(val message: String) {
    data class TaskCompleted(
        val taskId: String,
        val previousStatus: TaskStatus,
        val previousCompletedAt: Long?,
        val spawnedNextTaskId: String? = null
    ) : UndoAction("Task completed")

    data class TaskDeleted(
        val task: Task
    ) : UndoAction("Task deleted")
}

fun defaultInitialLists(nowMs: Long = System.currentTimeMillis()): List<TaskList> = listOf(
    TaskList(id = "list-work", name = "Work", colorHex = 0xFFDDF0A7, sortOrder = 0, createdAtEpochMs = nowMs),
    TaskList(id = "list-personal", name = "Personal", colorHex = 0xFFF6D8C5, sortOrder = 1, createdAtEpochMs = nowMs),
    TaskList(id = "list-wellness", name = "Wellness", colorHex = 0xFFDCE8F0, sortOrder = 2, createdAtEpochMs = nowMs),
    TaskList(id = "list-shopping", name = "Shopping", colorHex = 0xFFF4E6B7, sortOrder = 3, createdAtEpochMs = nowMs)
)
