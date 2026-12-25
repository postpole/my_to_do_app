package com.dayline.postpole.data.repository

import com.dayline.postpole.data.local.LocalJsonStorage
import com.dayline.postpole.data.local.SettingsStorage
import com.dayline.postpole.data.model.ApplicationSettings
import com.dayline.postpole.data.model.ApplicationState
import com.dayline.postpole.data.model.BackupData
import com.dayline.postpole.data.model.BackupValidationResult
import com.dayline.postpole.data.model.CURRENT_SCHEMA_VERSION
import com.dayline.postpole.data.model.ImportMode
import com.dayline.postpole.data.model.Subtask
import com.dayline.postpole.data.model.Task
import com.dayline.postpole.data.model.TaskList
import com.dayline.postpole.data.model.TaskStatus
import com.dayline.postpole.data.model.UndoAction
import com.dayline.postpole.data.model.defaultInitialLists
import com.dayline.postpole.utils.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

interface ReminderSchedulerContract {
    fun scheduleReminder(task: Task)
    fun cancelReminder(taskId: String)
    fun rescheduleAll(tasks: List<Task>)
    fun cancelAll(taskIds: List<String>)
}

object NoOpReminderScheduler : ReminderSchedulerContract {
    override fun scheduleReminder(task: Task) = Unit
    override fun cancelReminder(taskId: String) = Unit
    override fun rescheduleAll(tasks: List<Task>) = Unit
    override fun cancelAll(taskIds: List<String>) = Unit
}

class DaylineRepository(
    private val storage: LocalJsonStorage,
    private val settingsStorage: SettingsStorage,
    private val reminderScheduler: ReminderSchedulerContract = NoOpReminderScheduler,
    private val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
) {
    private val writeMutex = Mutex()

    private val _state = MutableStateFlow(ApplicationState(lists = defaultInitialLists()))
    val state: StateFlow<ApplicationState> = _state.asStateFlow()

    val settingsFlow = settingsStorage.settingsFlow

    private val _storageError = MutableStateFlow<String?>(null)
    val storageError: StateFlow<String?> = _storageError.asStateFlow()

    private val _undoAction = MutableStateFlow<UndoAction?>(null)
    val undoAction: StateFlow<UndoAction?> = _undoAction.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    suspend fun initialize() {
        val result = storage.loadState()
        _state.value = sanitizeConsistency(result.state)
        _storageError.value = result.errorMessage
        _isLoaded.value = true
        reminderScheduler.rescheduleAll(_state.value.tasks)
    }

    fun dismissStorageError() {
        _storageError.value = null
    }

    fun dismissUndo() {
        _undoAction.value = null
    }

    suspend fun addTask(task: Task): Task = mutateState { current ->
        val nextSortOrder = (current.tasks.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val now = System.currentTimeMillis()
        val created = task.copy(
            id = task.id.ifBlank { UUID.randomUUID().toString() },
            title = task.title.trim(),
            notes = task.notes.trim(),
            sortOrder = nextSortOrder,
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )
        reminderScheduler.scheduleReminder(created)
        current.copy(tasks = current.tasks + created) to created
    }

    suspend fun updateTask(task: Task) = mutateState { current ->
        val updated = task.copy(
            title = task.title.trim(),
            notes = task.notes.trim(),
            updatedAtEpochMs = System.currentTimeMillis()
        )
        val newTasks = current.tasks.map { if (it.id == updated.id) updated else it }
        if (updated.isActive) {
            reminderScheduler.scheduleReminder(updated)
        } else {
            reminderScheduler.cancelReminder(updated.id)
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun toggleTaskCompletion(taskId: String): UndoAction? = mutateState { current ->
        val target = current.tasks.find { it.id == taskId } ?: return@mutateState current to null
        val now = System.currentTimeMillis()
        val mutableTasks = current.tasks.toMutableList()
        val idx = mutableTasks.indexOfFirst { it.id == taskId }

        if (target.isCompleted) {
            val restored = target.copy(
                status = TaskStatus.ACTIVE,
                completedAtEpochMs = null,
                updatedAtEpochMs = now
            )
            mutableTasks[idx] = restored
            reminderScheduler.scheduleReminder(restored)
            _undoAction.value = null
            current.copy(tasks = mutableTasks) to null
        } else {
            val completed = target.copy(
                status = TaskStatus.COMPLETED,
                completedAtEpochMs = now,
                updatedAtEpochMs = now
            )
            mutableTasks[idx] = completed
            reminderScheduler.cancelReminder(completed.id)

            var spawnedId: String? = null
            if (target.recurrence.isRecurring) {
                val baseDate = DateTimeUtils.parseDate(target.dueDateIso) ?: DateTimeUtils.today()
                val nextDate = DateTimeUtils.computeNextOccurrence(baseDate, target.recurrence)
                if (nextDate != null) {
                    val nextDateIso = nextDate.toString()
                    // Guard against duplicate recurring instances
                    val alreadyExists = mutableTasks.any {
                        it.isActive &&
                            it.title == target.title &&
                            it.dueDateIso == nextDateIso &&
                            it.listId == target.listId &&
                            it.recurrence == target.recurrence
                    }
                    if (!alreadyExists) {
                        val nextSortOrder = (mutableTasks.maxOfOrNull { it.sortOrder } ?: -1) + 1
                        val nextOccurrence = target.copy(
                            id = UUID.randomUUID().toString(),
                            dueDateIso = nextDateIso,
                            status = TaskStatus.ACTIVE,
                            completedAtEpochMs = null,
                            subtasks = target.subtasks.map { it.copy(id = UUID.randomUUID().toString(), isCompleted = false) },
                            sortOrder = nextSortOrder,
                            createdAtEpochMs = now,
                            updatedAtEpochMs = now
                        )
                        mutableTasks.add(nextOccurrence)
                        reminderScheduler.scheduleReminder(nextOccurrence)
                        spawnedId = nextOccurrence.id
                    }
                }
            }

            val undo = UndoAction.TaskCompleted(
                taskId = target.id,
                previousStatus = target.status,
                previousCompletedAt = target.completedAtEpochMs,
                spawnedNextTaskId = spawnedId
            )
            _undoAction.value = undo
            current.copy(tasks = mutableTasks) to undo
        }
    }

    suspend fun deleteTask(taskId: String, allowUndo: Boolean = true) = mutateState { current ->
        val target = current.tasks.find { it.id == taskId } ?: return@mutateState current to Unit
        reminderScheduler.cancelReminder(target.id)
        if (allowUndo) {
            _undoAction.value = UndoAction.TaskDeleted(target)
        }
        current.copy(tasks = current.tasks.filterNot { it.id == taskId }) to Unit
    }

    suspend fun duplicateTask(taskId: String): Task? = mutateState { current ->
        val target = current.tasks.find { it.id == taskId } ?: return@mutateState current to null
        val now = System.currentTimeMillis()
        val nextSortOrder = (current.tasks.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val copy = target.copy(
            id = UUID.randomUUID().toString(),
            title = "${target.title} (Copy)",
            status = TaskStatus.ACTIVE,
            completedAtEpochMs = null,
            subtasks = target.subtasks.map { it.copy(id = UUID.randomUUID().toString()) },
            sortOrder = nextSortOrder,
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )
        reminderScheduler.scheduleReminder(copy)
        current.copy(tasks = current.tasks + copy) to copy
    }

    suspend fun archiveTask(taskId: String) = mutateState { current ->
        val now = System.currentTimeMillis()
        reminderScheduler.cancelReminder(taskId)
        val newTasks = current.tasks.map {
            if (it.id == taskId) it.copy(status = TaskStatus.ARCHIVED, updatedAtEpochMs = now) else it
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun restoreTask(taskId: String) = mutateState { current ->
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map {
            if (it.id == taskId) {
                val restored = it.copy(status = TaskStatus.ACTIVE, completedAtEpochMs = null, updatedAtEpochMs = now)
                reminderScheduler.scheduleReminder(restored)
                restored
            } else it
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun moveTasksToList(taskIds: Set<String>, targetListId: String?) = mutateState { current ->
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map {
            if (it.id in taskIds) it.copy(listId = targetListId, updatedAtEpochMs = now) else it
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun bulkCompleteTasks(taskIds: Set<String>) = mutateState { current ->
        val now = System.currentTimeMillis()
        taskIds.forEach { reminderScheduler.cancelReminder(it) }
        val newTasks = current.tasks.map {
            if (it.id in taskIds) it.copy(status = TaskStatus.COMPLETED, completedAtEpochMs = now, updatedAtEpochMs = now)
            else it
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun bulkDeleteTasks(taskIds: Set<String>) = mutateState { current ->
        reminderScheduler.cancelAll(taskIds.toList())
        current.copy(tasks = current.tasks.filterNot { it.id in taskIds }) to Unit
    }

    suspend fun reorderTasks(orderedTaskIds: List<String>) = mutateState { current ->
        val orderMap = orderedTaskIds.withIndex().associate { it.value to it.index }
        val newTasks = current.tasks.map { task ->
            val newIndex = orderMap[task.id]
            if (newIndex != null) task.copy(sortOrder = newIndex) else task
        }
        current.copy(tasks = newTasks) to Unit
    }

    // Subtasks
    suspend fun addSubtask(taskId: String, title: String) = mutateState { current ->
        val clean = title.trim()
        if (clean.isEmpty()) return@mutateState current to Unit
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                val nextOrder = (task.subtasks.maxOfOrNull { it.sortOrder } ?: -1) + 1
                val sub = Subtask(title = clean, sortOrder = nextOrder)
                task.copy(subtasks = task.subtasks + sub, updatedAtEpochMs = now)
            } else task
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun toggleSubtask(taskId: String, subtaskId: String) = mutateState { current ->
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                task.copy(
                    subtasks = task.subtasks.map { sub ->
                        if (sub.id == subtaskId) sub.copy(isCompleted = !sub.isCompleted) else sub
                    },
                    updatedAtEpochMs = now
                )
            } else task
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun updateSubtask(taskId: String, subtaskId: String, newTitle: String) = mutateState { current ->
        val clean = newTitle.trim()
        if (clean.isEmpty()) return@mutateState current to Unit
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                task.copy(
                    subtasks = task.subtasks.map { sub ->
                        if (sub.id == subtaskId) sub.copy(title = clean) else sub
                    },
                    updatedAtEpochMs = now
                )
            } else task
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun deleteSubtask(taskId: String, subtaskId: String) = mutateState { current ->
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                task.copy(
                    subtasks = task.subtasks.filterNot { it.id == subtaskId },
                    updatedAtEpochMs = now
                )
            } else task
        }
        current.copy(tasks = newTasks) to Unit
    }

    suspend fun reorderSubtasks(taskId: String, orderedSubtaskIds: List<String>) = mutateState { current ->
        val orderMap = orderedSubtaskIds.withIndex().associate { it.value to it.index }
        val now = System.currentTimeMillis()
        val newTasks = current.tasks.map { task ->
            if (task.id == taskId) {
                val reordered = task.subtasks
                    .map { sub -> sub.copy(sortOrder = orderMap[sub.id] ?: sub.sortOrder) }
                    .sortedBy { it.sortOrder }
                task.copy(subtasks = reordered, updatedAtEpochMs = now)
            } else task
        }
        current.copy(tasks = newTasks) to Unit
    }

    // Undo
    suspend fun performUndo() {
        val action = _undoAction.value ?: return
        _undoAction.value = null
        mutateState { current ->
            when (action) {
                is UndoAction.TaskCompleted -> {
                    val now = System.currentTimeMillis()
                    val filtered = if (action.spawnedNextTaskId != null) {
                        reminderScheduler.cancelReminder(action.spawnedNextTaskId)
                        current.tasks.filterNot { it.id == action.spawnedNextTaskId }
                    } else current.tasks
                    val restored = filtered.map { task ->
                        if (task.id == action.taskId) {
                            val updated = task.copy(
                                status = action.previousStatus,
                                completedAtEpochMs = action.previousCompletedAt,
                                updatedAtEpochMs = now
                            )
                            if (updated.isActive) reminderScheduler.scheduleReminder(updated)
                            updated
                        } else task
                    }
                    current.copy(tasks = restored) to Unit
                }
                is UndoAction.TaskDeleted -> {
                    if (current.tasks.none { it.id == action.task.id }) {
                        if (action.task.isActive) reminderScheduler.scheduleReminder(action.task)
                        current.copy(tasks = current.tasks + action.task) to Unit
                    } else current to Unit
                }
            }
        }
    }

    // Lists
    suspend fun createList(name: String, colorHex: Long): TaskList = mutateState { current ->
        val nextSortOrder = (current.lists.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val created = TaskList(
            name = name.trim(),
            colorHex = colorHex,
            sortOrder = nextSortOrder,
            createdAtEpochMs = System.currentTimeMillis()
        )
        current.copy(lists = current.lists + created) to created
    }

    suspend fun updateList(listId: String, name: String, colorHex: Long) = mutateState { current ->
        val newLists = current.lists.map {
            if (it.id == listId) it.copy(name = name.trim(), colorHex = colorHex) else it
        }
        current.copy(lists = newLists) to Unit
    }

    suspend fun deleteList(listId: String, deleteAssociatedTasks: Boolean) = mutateState { current ->
        val newLists = current.lists.filterNot { it.id == listId }
        val newTasks = if (deleteAssociatedTasks) {
            val removedIds = current.tasks.filter { it.listId == listId }.map { it.id }
            reminderScheduler.cancelAll(removedIds)
            current.tasks.filterNot { it.listId == listId }
        } else {
            current.tasks.map {
                if (it.listId == listId) it.copy(listId = null, updatedAtEpochMs = System.currentTimeMillis())
                else it
            }
        }
        current.copy(lists = newLists, tasks = newTasks) to Unit
    }

    // Completed & Data management
    suspend fun clearCompletedTasks() = mutateState { current ->
        current.copy(tasks = current.tasks.filterNot { it.isCompleted }) to Unit
    }

    suspend fun eraseAllData() {
        writeMutex.withLock {
            reminderScheduler.cancelAll(_state.value.tasks.map { it.id })
            storage.eraseAllFiles()
            settingsStorage.clear()
            _undoAction.value = null
            _state.value = ApplicationState(
                schemaVersion = CURRENT_SCHEMA_VERSION,
                tasks = emptyList(),
                lists = defaultInitialLists(),
                lastModifiedEpochMs = System.currentTimeMillis()
            )
        }
    }

    suspend fun updateSettings(transform: (ApplicationSettings) -> ApplicationSettings) {
        settingsStorage.updateSettings(transform)
    }

    // Backup & Restore
    fun exportBackupJson(settings: ApplicationSettings): String {
        val current = _state.value
        val backup = BackupData(
            schemaVersion = CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            tasks = current.tasks,
            lists = current.lists,
            settings = settings
        )
        return json.encodeToString(backup)
    }

    fun validateBackupJson(rawJson: String): BackupValidationResult {
        if (rawJson.isBlank()) {
            return BackupValidationResult(isValid = false, errorMessage = "Backup file is empty.")
        }
        val parsed = runCatching { json.decodeFromString<BackupData>(rawJson) }
            .getOrElse {
                return BackupValidationResult(
                    isValid = false,
                    errorMessage = "Choose a valid Dayline JSON backup. No data has been replaced."
                )
            }
        if (parsed.schemaVersion <= 0 || parsed.schemaVersion > CURRENT_SCHEMA_VERSION) {
            return BackupValidationResult(
                isValid = false,
                errorMessage = "Unsupported backup schema version (${parsed.schemaVersion})."
            )
        }
        val existingTaskIds = _state.value.tasks.map { it.id }.toSet()
        val existingListIds = _state.value.lists.map { it.id }.toSet()
        val dupTasks = parsed.tasks.count { it.id in existingTaskIds }
        val dupLists = parsed.lists.count { it.id in existingListIds }
        return BackupValidationResult(
            isValid = true,
            backupData = parsed,
            duplicateTaskCount = dupTasks,
            duplicateListCount = dupLists
        )
    }

    suspend fun applyBackup(backup: BackupData, mode: ImportMode): Result<Unit> = runCatching {
        writeMutex.withLock {
            val current = _state.value
            val mergedState = when (mode) {
                ImportMode.REPLACE -> {
                    reminderScheduler.cancelAll(current.tasks.map { it.id })
                    ApplicationState(
                        schemaVersion = CURRENT_SCHEMA_VERSION,
                        tasks = backup.tasks.distinctBy { it.id },
                        lists = backup.lists.distinctBy { it.id }.ifEmpty { defaultInitialLists() },
                        lastModifiedEpochMs = System.currentTimeMillis()
                    )
                }
                ImportMode.MERGE -> {
                    val existingListIds = current.lists.map { it.id }.toSet()
                    val existingTaskIds = current.tasks.map { it.id }.toSet()
                    val addedLists = backup.lists.filter { it.id !in existingListIds }.distinctBy { it.id }
                    val addedTasks = backup.tasks.filter { it.id !in existingTaskIds }.distinctBy { it.id }
                    ApplicationState(
                        schemaVersion = CURRENT_SCHEMA_VERSION,
                        tasks = current.tasks + addedTasks,
                        lists = current.lists + addedLists,
                        lastModifiedEpochMs = System.currentTimeMillis()
                    )
                }
            }
            val clean = sanitizeConsistency(mergedState)
            val saveRes = storage.saveState(clean)
            if (saveRes.isFailure) {
                throw saveRes.exceptionOrNull() ?: IllegalStateException("Failed to persist imported data")
            }
            _state.value = clean
            if (mode == ImportMode.REPLACE && backup.settings != null) {
                settingsStorage.replaceSettings(backup.settings)
            }
            reminderScheduler.rescheduleAll(clean.tasks)
        }
    }

    private fun sanitizeConsistency(state: ApplicationState): ApplicationState {
        val validListIds = state.lists.map { it.id }.toSet()
        val cleanTasks = state.tasks.map { task ->
            if (task.listId != null && task.listId !in validListIds) {
                task.copy(listId = null)
            } else task
        }
        return state.copy(tasks = cleanTasks)
    }

    private suspend fun <T> mutateState(block: (ApplicationState) -> Pair<ApplicationState, T>): T {
        return writeMutex.withLock {
            val current = _state.value
            val (nextRaw, result) = block(current)
            val next = sanitizeConsistency(nextRaw.copy(lastModifiedEpochMs = System.currentTimeMillis()))
            _state.value = next
            val saveResult = storage.saveState(next)
            if (saveResult.isFailure) {
                _storageError.value = "Could not save changes to local storage."
            }
            result
        }
    }
}
