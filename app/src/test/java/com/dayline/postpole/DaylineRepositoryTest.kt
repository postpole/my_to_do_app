package com.dayline.postpole

import com.dayline.postpole.data.local.LocalJsonStorage
import com.dayline.postpole.data.local.SettingsStorage
import com.dayline.postpole.data.model.AppThemeMode
import com.dayline.postpole.data.model.ApplicationSettings
import com.dayline.postpole.data.model.CustomRecurrenceUnit
import com.dayline.postpole.data.model.ImportMode
import com.dayline.postpole.data.model.RecurrenceFrequency
import com.dayline.postpole.data.model.RecurrenceRule
import com.dayline.postpole.data.model.ReminderType
import com.dayline.postpole.data.model.Task
import com.dayline.postpole.data.model.TaskPriority
import com.dayline.postpole.data.model.TaskReminder
import com.dayline.postpole.data.repository.DaylineRepository
import com.dayline.postpole.data.repository.ReminderSchedulerContract
import com.dayline.postpole.utils.DateTimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate

class FakeSettingsStorage : SettingsStorage {
    private val flow = MutableStateFlow(ApplicationSettings())
    override val settingsFlow: Flow<ApplicationSettings> = flow
    override suspend fun updateSettings(transform: (ApplicationSettings) -> ApplicationSettings) {
        flow.value = transform(flow.value)
    }
    override suspend fun replaceSettings(settings: ApplicationSettings) {
        flow.value = settings
    }
    override suspend fun clear() {
        flow.value = ApplicationSettings()
    }
}

class FakeReminderScheduler : ReminderSchedulerContract {
    val scheduled = mutableSetOf<String>()
    val cancelled = mutableSetOf<String>()

    override fun scheduleReminder(task: Task) {
        if (task.reminder.isEnabled && task.isActive) {
            scheduled.add(task.id)
            cancelled.remove(task.id)
        }
    }
    override fun cancelReminder(taskId: String) {
        scheduled.remove(taskId)
        cancelled.add(taskId)
    }
    override fun rescheduleAll(tasks: List<Task>) {
        tasks.forEach { scheduleReminder(it) }
    }
    override fun cancelAll(taskIds: List<String>) {
        taskIds.forEach { cancelReminder(it) }
    }
}

class DaylineRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createRepo(
        dir: File = tempFolder.newFolder(),
        settings: FakeSettingsStorage = FakeSettingsStorage(),
        scheduler: FakeReminderScheduler = FakeReminderScheduler()
    ): Triple<DaylineRepository, FakeSettingsStorage, FakeReminderScheduler> {
        val storage = LocalJsonStorage(dir)
        val repo = DaylineRepository(storage, settings, scheduler)
        return Triple(repo, settings, scheduler)
    }

    @Test
    fun createEditCompleteUndoAndDeleteTask_persistsAcrossRestart() = runTest {
        val dir = tempFolder.newFolder()
        val (repo, _, scheduler) = createRepo(dir)
        repo.initialize()

        assertEquals(0, repo.state.value.tasks.size)
        assertEquals(4, repo.state.value.lists.size)

        val created = repo.addTask(
            Task(
                title = "Review homepage",
                notes = "Check typography",
                priority = TaskPriority.HIGH,
                listId = "list-work",
                reminder = TaskReminder(ReminderType.TEN_MINUTES_BEFORE)
            )
        )
        assertEquals(1, repo.state.value.tasks.size)
        assertTrue(created.id in scheduler.scheduled)

        repo.updateTask(created.copy(title = "Review homepage v2"))
        assertEquals("Review homepage v2", repo.state.value.tasks.first().title)

        // Complete & Undo
        val undo = repo.toggleTaskCompletion(created.id)
        assertNotNull(undo)
        assertTrue(repo.state.value.tasks.first().isCompleted)
        assertTrue(created.id in scheduler.cancelled)

        repo.performUndo()
        assertFalse(repo.state.value.tasks.first().isCompleted)

        // Simulate app restart with fresh repository pointing to same folder
        val (restartedRepo, _, _) = createRepo(dir)
        restartedRepo.initialize()
        assertEquals(1, restartedRepo.state.value.tasks.size)
        assertEquals("Review homepage v2", restartedRepo.state.value.tasks.first().title)

        // Delete & Undo
        restartedRepo.deleteTask(created.id, allowUndo = true)
        assertEquals(0, restartedRepo.state.value.tasks.size)
        restartedRepo.performUndo()
        assertEquals(1, restartedRepo.state.value.tasks.size)
    }

    @Test
    fun subtasksLifecycle_addToggleUpdateReorderDelete() = runTest {
        val (repo, _, _) = createRepo()
        repo.initialize()
        val task = repo.addTask(Task(title = "Launch prep"))

        repo.addSubtask(task.id, "Check mobile layout")
        repo.addSubtask(task.id, "Review color contrast")

        var loaded = repo.state.value.tasks.first()
        assertEquals(2, loaded.subtasks.size)
        val firstSub = loaded.subtasks[0]
        val secondSub = loaded.subtasks[1]

        repo.toggleSubtask(task.id, firstSub.id)
        assertTrue(repo.state.value.tasks.first().subtasks.first { it.id == firstSub.id }.isCompleted)

        repo.updateSubtask(task.id, secondSub.id, "Verify contrast ratios")
        assertEquals("Verify contrast ratios", repo.state.value.tasks.first().subtasks.first { it.id == secondSub.id }.title)

        repo.reorderSubtasks(task.id, listOf(secondSub.id, firstSub.id))
        loaded = repo.state.value.tasks.first()
        assertEquals(secondSub.id, loaded.subtasks.first().id)

        repo.deleteSubtask(task.id, firstSub.id)
        assertEquals(1, repo.state.value.tasks.first().subtasks.size)
    }

    @Test
    fun listDeletion_keepTasksVsDeleteTasks() = runTest {
        val (repo, _, _) = createRepo()
        repo.initialize()

        val customList = repo.createList("Weekend", 0xFFDDF0A7)
        val t1 = repo.addTask(Task(title = "Hike", listId = customList.id))

        repo.deleteList(customList.id, deleteAssociatedTasks = false)
        assertNull(repo.state.value.lists.find { it.id == customList.id })
        assertNull(repo.state.value.tasks.find { it.id == t1.id }?.listId)

        val tempList = repo.createList("Temp", 0xFFF6D8C5)
        val t2 = repo.addTask(Task(title = "Errand", listId = tempList.id))
        repo.deleteList(tempList.id, deleteAssociatedTasks = true)
        assertNull(repo.state.value.tasks.find { it.id == t2.id })
    }

    @Test
    fun recurringTask_spawnsNextOccurrenceWithoutDuplicates() = runTest {
        val (repo, _, _) = createRepo()
        repo.initialize()

        val friday = LocalDate.of(2026, 12, 18)
        val weekdayTask = repo.addTask(
            Task(
                title = "Standup",
                dueDateIso = friday.toString(),
                recurrence = RecurrenceRule(frequency = RecurrenceFrequency.WEEKDAYS)
            )
        )

        repo.toggleTaskCompletion(weekdayTask.id)
        val tasks = repo.state.value.tasks
        assertEquals(2, tasks.size)
        val nextTask = tasks.first { it.isActive }
        assertEquals("2026-12-21", nextTask.dueDateIso) // Skips Sat & Sun to Monday!

        // Undo removes spawned next occurrence too
        repo.performUndo()
        assertEquals(1, repo.state.value.tasks.size)
        assertTrue(repo.state.value.tasks.first().isActive)
    }

    @Test
    fun customRecurrence_calculatesDaysOfWeekAndEndDate() {
        val friday = LocalDate.of(2026, 12, 18)
        val rule = RecurrenceRule(
            frequency = RecurrenceFrequency.CUSTOM,
            interval = 2,
            unit = CustomRecurrenceUnit.WEEKS,
            daysOfWeek = setOf(DayOfWeek.MONDAY.value, DayOfWeek.WEDNESDAY.value, DayOfWeek.FRIDAY.value)
        )
        // Next after Friday Dec 18 with interval 2 weeks -> Monday Dec 28
        val next = DateTimeUtils.computeNextOccurrence(friday, rule)
        assertEquals(LocalDate.of(2026, 12, 28), next)

        val endedRule = rule.copy(endDateIso = "2026-12-20")
        assertNull(DateTimeUtils.computeNextOccurrence(friday, endedRule))
    }

    @Test
    fun backupExportImportAndMalformedJsonHandling() = runTest {
        val (repo, settings, _) = createRepo()
        repo.initialize()
        repo.addTask(Task(title = "Task A", listId = "list-work"))
        repo.updateSettings { it.copy(themeMode = AppThemeMode.LIGHT) }

        val exported = repo.exportBackupJson(settings.settingsFlow.first())
        val valid = repo.validateBackupJson(exported)
        assertTrue(valid.isValid)
        assertEquals(1, valid.duplicateTaskCount)

        // Malformed JSON rejected without altering existing data
        val invalid = repo.validateBackupJson("{not valid json")
        assertFalse(invalid.isValid)
        assertEquals(1, repo.state.value.tasks.size)

        // Replace mode on fresh repository restores task & settings
        val (repo2, settings2, _) = createRepo()
        repo2.initialize()
        val applyResult = repo2.applyBackup(valid.backupData!!, ImportMode.REPLACE)
        assertTrue(applyResult.isSuccess)
        assertEquals(1, repo2.state.value.tasks.size)
        assertEquals("Task A", repo2.state.value.tasks.first().title)
        assertEquals(AppThemeMode.LIGHT, settings2.settingsFlow.first().themeMode)
    }

    @Test
    fun corruptedPrimaryFile_preservesCorruptedCopyAndRecoversFromBackup() = runTest {
        val dir = tempFolder.newFolder()
        val (repo, _, _) = createRepo(dir)
        repo.initialize()
        repo.addTask(Task(title = "First"))
        repo.addTask(Task(title = "Second")) // triggers backup snapshot creation

        // Corrupt primary file
        File(dir, "dayline_state.json").writeText("CORRUPT{{{")

        val (recoveredRepo, _, _) = createRepo(dir)
        recoveredRepo.initialize()

        assertTrue(recoveredRepo.state.value.tasks.isNotEmpty())
        assertNotNull(recoveredRepo.storageError.value)
        val preserved = dir.listFiles()?.any { it.name.startsWith("dayline_state.corrupted.") } == true
        assertTrue(preserved)
    }
}
