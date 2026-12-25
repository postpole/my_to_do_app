package com.dayline.postpole.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dayline.postpole.data.model.AppThemeMode
import com.dayline.postpole.data.model.ApplicationSettings
import com.dayline.postpole.data.model.BackupValidationResult
import com.dayline.postpole.data.model.CustomRecurrenceUnit
import com.dayline.postpole.data.model.FirstDayOfWeek
import com.dayline.postpole.data.model.ImportMode
import com.dayline.postpole.data.model.RecurrenceFrequency
import com.dayline.postpole.data.model.RecurrenceRule
import com.dayline.postpole.data.model.ReminderType
import com.dayline.postpole.data.model.Task
import com.dayline.postpole.data.model.TaskFilterStatus
import com.dayline.postpole.data.model.TaskList
import com.dayline.postpole.data.model.TaskPriority
import com.dayline.postpole.data.model.TaskReminder
import com.dayline.postpole.data.model.TaskSortOption
import com.dayline.postpole.data.model.UndoAction
import com.dayline.postpole.data.repository.DaylineRepository
import com.dayline.postpole.utils.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class QuickTaskFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    UPCOMING("Upcoming"),
    OVERDUE("Overdue"),
    IMPORTANT("Important"),
    COMPLETED("Completed"),
    ARCHIVED("Archived")
}

data class TaskDraft(
    val editingTaskId: String? = null,
    val title: String = "",
    val notes: String = "",
    val dueDateIso: String? = LocalDate.now().toString(),
    val dueTimeMinutes: Int? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val listId: String? = null,
    val reminder: TaskReminder = TaskReminder(),
    val recurrence: RecurrenceRule = RecurrenceRule()
)

data class FilterSortState(
    val quickFilter: QuickTaskFilter = QuickTaskFilter.ALL,
    val sortOption: TaskSortOption = TaskSortOption.DUE_DATE,
    val priorityFilter: TaskPriority? = null,
    val listFilterId: String? = null,
    val statusFilter: TaskFilterStatus = TaskFilterStatus.INCOMPLETE
)

data class BackupUiState(
    val selectedFileName: String? = null,
    val validation: BackupValidationResult? = null,
    val importMode: ImportMode = ImportMode.MERGE,
    val lastSuccessMessage: String = "Backup saved successfully.",
    val lastErrorMessage: String = "Choose a valid Dayline JSON backup. No data has been replaced."
)

data class DaylineUiState(
    val isLoaded: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val lists: List<TaskList> = emptyList(),
    val settings: ApplicationSettings = ApplicationSettings(),
    val selectedHomeDate: LocalDate = LocalDate.now(),
    val selectedCalendarDate: LocalDate = LocalDate.now(),
    val displayedCalendarMonth: YearMonth = YearMonth.now(),
    val filterSort: FilterSortState = FilterSortState(),
    val searchQuery: String = "",
    val selectedTaskIds: Set<String> = emptySet(),
    val draft: TaskDraft = TaskDraft(),
    val backup: BackupUiState = BackupUiState(),
    val undoAction: UndoAction? = null,
    val storageError: String? = null
) {
    val activeTasks: List<Task>
        get() = tasks.filter { it.isActive }

    val completedTasks: List<Task>
        get() = tasks.filter { it.isCompleted }.sortedByDescending { it.completedAtEpochMs ?: it.updatedAtEpochMs }

    val archivedTasks: List<Task>
        get() = tasks.filter { it.isArchived }.sortedByDescending { it.updatedAtEpochMs }

    fun listById(id: String?): TaskList? = lists.find { it.id == id }

    fun tasksForDate(date: LocalDate): List<Task> {
        val iso = date.toString()
        return tasks.filter { it.dueDateIso == iso && !it.isArchived }
            .sortedWith(compareBy<Task> { it.isCompleted }.thenBy { it.dueTimeMinutes ?: Int.MAX_VALUE }.thenByDescending { it.priority.sortWeight })
    }

    fun filteredAndSortedTasks(): List<Task> {
        val today = DateTimeUtils.today()
        val base = when (filterSort.quickFilter) {
            QuickTaskFilter.ALL -> when (filterSort.statusFilter) {
                TaskFilterStatus.INCOMPLETE -> tasks.filter { it.isActive }
                TaskFilterStatus.ALL -> tasks.filter { !it.isArchived }
                TaskFilterStatus.COMPLETED -> tasks.filter { it.isCompleted }
                TaskFilterStatus.OVERDUE -> tasks.filter { DateTimeUtils.isOverdue(it, today) }
                TaskFilterStatus.ARCHIVED -> tasks.filter { it.isArchived }
            }
            QuickTaskFilter.TODAY -> tasks.filter { it.isActive && it.dueDateIso == today.toString() }
            QuickTaskFilter.UPCOMING -> tasks.filter {
                val due = DateTimeUtils.parseDate(it.dueDateIso)
                it.isActive && due != null && due.isAfter(today)
            }
            QuickTaskFilter.OVERDUE -> tasks.filter { DateTimeUtils.isOverdue(it, today) }
            QuickTaskFilter.IMPORTANT -> tasks.filter { it.isActive && it.priority == TaskPriority.HIGH }
            QuickTaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
            QuickTaskFilter.ARCHIVED -> tasks.filter { it.isArchived }
        }

        val filtered = base.filter { task ->
            val priorityOk = filterSort.priorityFilter == null || task.priority == filterSort.priorityFilter
            val listOk = filterSort.listFilterId == null || task.listId == filterSort.listFilterId
            priorityOk && listOk
        }

        return when (filterSort.sortOption) {
            TaskSortOption.DUE_DATE -> filtered.sortedWith(
                compareBy<Task> { it.dueDateIso ?: "9999-12-31" }
                    .thenBy { it.dueTimeMinutes ?: Int.MAX_VALUE }
                    .thenByDescending { it.priority.sortWeight }
            )
            TaskSortOption.CREATED_DATE -> filtered.sortedByDescending { it.createdAtEpochMs }
            TaskSortOption.PRIORITY -> filtered.sortedWith(
                compareByDescending<Task> { it.priority.sortWeight }.thenBy { it.dueDateIso ?: "9999-12-31" }
            )
            TaskSortOption.ALPHABETICAL -> filtered.sortedBy { it.title.lowercase() }
            TaskSortOption.MANUAL -> filtered.sortedBy { it.sortOrder }
        }
    }

    fun searchResults(): List<Task> {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) return tasks.filter { !it.isArchived }
        return tasks.filter { task ->
            !task.isArchived && (
                task.title.lowercase().contains(q) ||
                    task.notes.lowercase().contains(q) ||
                    (listById(task.listId)?.name?.lowercase()?.contains(q) == true)
                )
        }
    }
}

class DaylineViewModel(
    private val repository: DaylineRepository
) : ViewModel() {

    private val selectedHomeDate = MutableStateFlow(LocalDate.now())
    private val selectedCalendarDate = MutableStateFlow(LocalDate.now())
    private val displayedCalendarMonth = MutableStateFlow(YearMonth.now())
    private val filterSort = MutableStateFlow(FilterSortState())
    private val searchQuery = MutableStateFlow("")
    private val selectedTaskIds = MutableStateFlow<Set<String>>(emptySet())
    private val draft = MutableStateFlow(TaskDraft())
    private val backup = MutableStateFlow(BackupUiState())

    private val baseFlow = combine(
        repository.isLoaded,
        repository.state,
        repository.settingsFlow,
        repository.undoAction,
        repository.storageError
    ) { loaded, appState, settings, undo, error ->
        BaseRepoSnapshot(loaded, appState.tasks, appState.lists, settings, undo, error)
    }

    private val uiInputsFlow = combine(
        selectedHomeDate,
        selectedCalendarDate,
        displayedCalendarMonth,
        filterSort,
        searchQuery
    ) { homeDate, calDate, calMonth, filter, query ->
        UiInputsSnapshot(homeDate, calDate, calMonth, filter, query)
    }

    val uiState: StateFlow<DaylineUiState> = combine(
        baseFlow,
        uiInputsFlow,
        selectedTaskIds,
        draft,
        backup
    ) { repo, inputs, selIds, currentDraft, backupState ->
        DaylineUiState(
            isLoaded = repo.isLoaded,
            tasks = repo.tasks,
            lists = repo.lists,
            settings = repo.settings,
            selectedHomeDate = inputs.homeDate,
            selectedCalendarDate = inputs.calDate,
            displayedCalendarMonth = inputs.calMonth,
            filterSort = inputs.filterSort,
            searchQuery = inputs.searchQuery,
            selectedTaskIds = selIds,
            draft = currentDraft,
            backup = backupState,
            undoAction = repo.undoAction,
            storageError = repo.storageError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DaylineUiState()
    )

    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    // Navigation / date selection
    fun selectHomeDate(date: LocalDate) {
        selectedHomeDate.value = date
    }

    fun selectCalendarDate(date: LocalDate) {
        selectedCalendarDate.value = date
        displayedCalendarMonth.value = YearMonth.from(date)
    }

    fun previousCalendarMonth() {
        displayedCalendarMonth.value = displayedCalendarMonth.value.minusMonths(1)
    }

    fun nextCalendarMonth() {
        displayedCalendarMonth.value = displayedCalendarMonth.value.plusMonths(1)
    }

    fun jumpCalendarToToday() {
        val today = LocalDate.now()
        selectedCalendarDate.value = today
        displayedCalendarMonth.value = YearMonth.from(today)
    }

    // Draft management
    fun startNewTaskDraft(preselectedListId: String? = null, preselectedDate: LocalDate? = null) {
        val defaultReminder = uiState.value.settings.defaultReminder
        val firstListId = preselectedListId ?: uiState.value.lists.firstOrNull()?.id
        draft.value = TaskDraft(
            editingTaskId = null,
            title = "",
            notes = "",
            dueDateIso = (preselectedDate ?: LocalDate.now()).toString(),
            dueTimeMinutes = null,
            priority = TaskPriority.MEDIUM,
            listId = firstListId,
            reminder = TaskReminder(type = defaultReminder),
            recurrence = RecurrenceRule()
        )
    }

    fun startEditTaskDraft(task: Task) {
        draft.value = TaskDraft(
            editingTaskId = task.id,
            title = task.title,
            notes = task.notes,
            dueDateIso = task.dueDateIso,
            dueTimeMinutes = task.dueTimeMinutes,
            priority = task.priority,
            listId = task.listId,
            reminder = task.reminder,
            recurrence = task.recurrence
        )
    }

    fun updateDraft(transform: (TaskDraft) -> TaskDraft) {
        draft.value = transform(draft.value)
    }

    fun saveDraft(onSaved: (Task) -> Unit = {}) {
        val current = draft.value
        if (current.title.isBlank()) return
        viewModelScope.launch {
            if (current.editingTaskId == null) {
                val created = repository.addTask(
                    Task(
                        title = current.title,
                        notes = current.notes,
                        dueDateIso = current.dueDateIso,
                        dueTimeMinutes = current.dueTimeMinutes,
                        priority = current.priority,
                        listId = current.listId,
                        reminder = current.reminder,
                        recurrence = current.recurrence
                    )
                )
                onSaved(created)
            } else {
                val existing = uiState.value.tasks.find { it.id == current.editingTaskId } ?: return@launch
                val updated = existing.copy(
                    title = current.title,
                    notes = current.notes,
                    dueDateIso = current.dueDateIso,
                    dueTimeMinutes = current.dueTimeMinutes,
                    priority = current.priority,
                    listId = current.listId,
                    reminder = current.reminder,
                    recurrence = current.recurrence
                )
                repository.updateTask(updated)
                onSaved(updated)
            }
        }
    }

    // Task actions
    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch { repository.toggleTaskCompletion(taskId) }
    }

    fun deleteTask(taskId: String, allowUndo: Boolean = true) {
        viewModelScope.launch { repository.deleteTask(taskId, allowUndo) }
    }

    fun duplicateTask(taskId: String) {
        viewModelScope.launch { repository.duplicateTask(taskId) }
    }

    fun archiveTask(taskId: String) {
        viewModelScope.launch { repository.archiveTask(taskId) }
    }

    fun restoreTask(taskId: String) {
        viewModelScope.launch { repository.restoreTask(taskId) }
    }

    fun reorderTasks(orderedIds: List<String>) {
        viewModelScope.launch { repository.reorderTasks(orderedIds) }
    }

    // Multi-select bulk actions
    fun toggleTaskSelection(taskId: String) {
        val current = selectedTaskIds.value
        selectedTaskIds.value = if (taskId in current) current - taskId else current + taskId
    }

    fun clearTaskSelection() {
        selectedTaskIds.value = emptySet()
    }

    fun bulkCompleteSelected() {
        val ids = selectedTaskIds.value
        if (ids.isEmpty()) return
        selectedTaskIds.value = emptySet()
        viewModelScope.launch { repository.bulkCompleteTasks(ids) }
    }

    fun bulkDeleteSelected() {
        val ids = selectedTaskIds.value
        if (ids.isEmpty()) return
        selectedTaskIds.value = emptySet()
        viewModelScope.launch { repository.bulkDeleteTasks(ids) }
    }

    fun bulkMoveSelectedToList(listId: String?) {
        val ids = selectedTaskIds.value
        if (ids.isEmpty()) return
        selectedTaskIds.value = emptySet()
        viewModelScope.launch { repository.moveTasksToList(ids, listId) }
    }

    // Subtasks
    fun addSubtask(taskId: String, title: String) {
        viewModelScope.launch { repository.addSubtask(taskId, title) }
    }

    fun toggleSubtask(taskId: String, subtaskId: String) {
        viewModelScope.launch { repository.toggleSubtask(taskId, subtaskId) }
    }

    fun updateSubtask(taskId: String, subtaskId: String, title: String) {
        viewModelScope.launch { repository.updateSubtask(taskId, subtaskId, title) }
    }

    fun deleteSubtask(taskId: String, subtaskId: String) {
        viewModelScope.launch { repository.deleteSubtask(taskId, subtaskId) }
    }

    fun moveSubtaskUp(taskId: String, subtaskId: String) {
        val task = uiState.value.tasks.find { it.id == taskId } ?: return
        val ids = task.subtasks.sortedBy { it.sortOrder }.map { it.id }.toMutableList()
        val idx = ids.indexOf(subtaskId)
        if (idx > 0) {
            ids.removeAt(idx)
            ids.add(idx - 1, subtaskId)
            viewModelScope.launch { repository.reorderSubtasks(taskId, ids) }
        }
    }

    // Lists
    fun createList(name: String, colorHex: Long, onCreated: (TaskList) -> Unit = {}) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val created = repository.createList(name, colorHex)
            onCreated(created)
        }
    }

    fun updateList(listId: String, name: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.updateList(listId, name, colorHex) }
    }

    fun deleteList(listId: String, deleteAssociatedTasks: Boolean) {
        viewModelScope.launch { repository.deleteList(listId, deleteAssociatedTasks) }
    }

    // Filter, sort, search
    fun setQuickFilter(filter: QuickTaskFilter) {
        filterSort.value = filterSort.value.copy(quickFilter = filter)
    }

    fun updateFilterSort(transform: (FilterSortState) -> FilterSortState) {
        filterSort.value = transform(filterSort.value)
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun clearSearch() {
        searchQuery.value = ""
        filterSort.value = FilterSortState()
    }

    // Undo & errors
    fun performUndo() {
        viewModelScope.launch { repository.performUndo() }
    }

    fun dismissUndo() {
        repository.dismissUndo()
    }

    fun dismissStorageError() {
        repository.dismissStorageError()
    }

    // Settings
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.updateSettings { it.copy(themeMode = mode) } }
    }

    fun setFirstDayOfWeek(day: FirstDayOfWeek) {
        viewModelScope.launch { repository.updateSettings { it.copy(firstDayOfWeek = day) } }
    }

    fun setDefaultSort(sort: TaskSortOption) {
        viewModelScope.launch { repository.updateSettings { it.copy(defaultSort = sort) } }
        filterSort.value = filterSort.value.copy(sortOption = sort)
    }

    fun setDefaultReminder(reminder: ReminderType) {
        viewModelScope.launch { repository.updateSettings { it.copy(defaultReminder = reminder) } }
    }

    fun setUse24HourTime(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(use24HourTime = enabled) } }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(notificationsEnabled = enabled) } }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(reducedMotion = enabled) } }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch { repository.clearCompletedTasks() }
    }

    fun eraseAllData() {
        viewModelScope.launch { repository.eraseAllData() }
    }

    // Backup & restore
    fun buildExportJson(): String = repository.exportBackupJson(uiState.value.settings)

    fun setBackupSuccess(message: String) {
        backup.value = backup.value.copy(lastSuccessMessage = message)
    }

    fun setBackupError(message: String) {
        backup.value = backup.value.copy(lastErrorMessage = message)
    }

    fun inspectImportJson(fileName: String, rawJson: String): BackupValidationResult {
        val result = repository.validateBackupJson(rawJson)
        backup.value = backup.value.copy(
            selectedFileName = fileName,
            validation = result,
            lastErrorMessage = result.errorMessage ?: backup.value.lastErrorMessage
        )
        return result
    }

    fun setImportMode(mode: ImportMode) {
        backup.value = backup.value.copy(importMode = mode)
    }

    fun confirmImport(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val currentBackup = backup.value
        val data = currentBackup.validation?.backupData
        if (data == null || !currentBackup.validation.isValid) {
            onError(currentBackup.lastErrorMessage)
            return
        }
        viewModelScope.launch {
            val res = repository.applyBackup(data, currentBackup.importMode)
            if (res.isSuccess) {
                backup.value = backup.value.copy(lastSuccessMessage = "Backup restored successfully.")
                onSuccess()
            } else {
                val msg = res.exceptionOrNull()?.message ?: "Could not restore backup."
                backup.value = backup.value.copy(lastErrorMessage = msg)
                onError(msg)
            }
        }
    }

    private data class BaseRepoSnapshot(
        val isLoaded: Boolean,
        val tasks: List<Task>,
        val lists: List<TaskList>,
        val settings: ApplicationSettings,
        val undoAction: UndoAction?,
        val storageError: String?
    )

    private data class UiInputsSnapshot(
        val homeDate: LocalDate,
        val calDate: LocalDate,
        val calMonth: YearMonth,
        val filterSort: FilterSortState,
        val searchQuery: String
    )

    class Factory(private val repository: DaylineRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DaylineViewModel(repository) as T
        }
    }
}
