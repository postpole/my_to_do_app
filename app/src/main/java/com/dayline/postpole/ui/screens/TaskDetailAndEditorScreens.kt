package com.dayline.postpole.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayline.postpole.data.model.Task
import com.dayline.postpole.data.model.TaskPriority
import com.dayline.postpole.ui.components.DaylineBottomModalSheet
import com.dayline.postpole.ui.components.DaylineButtonStyle
import com.dayline.postpole.ui.components.DaylineFilterPill
import com.dayline.postpole.ui.components.DaylineOptionRow
import com.dayline.postpole.ui.components.DaylinePrimaryButton
import com.dayline.postpole.ui.components.DaylineRadioCard
import com.dayline.postpole.ui.components.DaylineScreenTitleBlock
import com.dayline.postpole.ui.components.DaylineTaskCard
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import com.dayline.postpole.ui.theme.isDarkContentOnColor
import com.dayline.postpole.ui.theme.listColorFromHex
import com.dayline.postpole.ui.viewmodel.DaylineUiState
import com.dayline.postpole.ui.viewmodel.TaskDraft
import com.dayline.postpole.utils.DateTimeUtils

/**
 * Figma 04 / Tasks - Create Task (node 12:749)
 */
@Composable
fun CreateTaskScreen(
    uiState: DaylineUiState,
    onUpdateDraft: ((TaskDraft) -> TaskDraft) -> Unit,
    onPickDate: () -> Unit,
    onPickReminder: () -> Unit,
    onPickRepeat: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val draft = uiState.draft
    val todayIso = DateTimeUtils.today().toString()
    val tomorrowIso = DateTimeUtils.today().plusDays(1).toString()
    var showValidationError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp)
                .padding(top = 12.dp, bottom = 104.dp)
        ) {
            DaylineScreenTitleBlock(
                eyebrow = "QUICK CAPTURE",
                title = "New task.",
                subtitle = "Get it out of your head.",
                largeTitle = true,
                trailing = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = colors.mut)
                    }
                }
            )
            Spacer(modifier = Modifier.height(22.dp))

            // Rounded input card matching Figma 12:755
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surface)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box {
                    if (draft.title.isEmpty()) {
                        Text(
                            text = "What needs doing?",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 20.sp,
                            color = colors.mut
                        )
                    }
                    BasicTextField(
                        value = draft.title,
                        onValueChange = {
                            showValidationError = false
                            onUpdateDraft { d -> d.copy(title = it) }
                        },
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 20.sp,
                            color = colors.ink
                        ),
                        cursorBrush = SolidColor(colors.lime),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_title_input")
                            .semantics { contentDescription = "What needs doing" }
                    )
                }

                Box {
                    if (draft.notes.isEmpty()) {
                        Text(
                            text = "Add a note…",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = colors.mut
                        )
                    }
                    BasicTextField(
                        value = draft.notes,
                        onValueChange = { onUpdateDraft { d -> d.copy(notes = it) } },
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = colors.ink
                        ),
                        cursorBrush = SolidColor(colors.lime),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_notes_input")
                            .semantics { contentDescription = "Add a note" }
                    )
                }
            }

            if (showValidationError) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Please enter a task title.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.accent
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "When", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DaylineFilterPill(
                    label = "Today",
                    selected = draft.dueDateIso == todayIso,
                    selectedColor = colors.lime,
                    selectedTextColor = colors.inkDark,
                    onClick = { onUpdateDraft { it.copy(dueDateIso = todayIso) } },
                    modifier = Modifier.weight(1f)
                )
                DaylineFilterPill(
                    label = "Tomorrow",
                    selected = draft.dueDateIso == tomorrowIso,
                    selectedColor = colors.lime,
                    selectedTextColor = colors.inkDark,
                    onClick = { onUpdateDraft { it.copy(dueDateIso = tomorrowIso) } },
                    modifier = Modifier.weight(1f)
                )
                val customDateLabel = if (draft.dueDateIso != null && draft.dueDateIso != todayIso && draft.dueDateIso != tomorrowIso) {
                    DateTimeUtils.formatRelativeDate(DateTimeUtils.parseDate(draft.dueDateIso))
                } else {
                    "Pick date"
                }
                DaylineFilterPill(
                    label = customDateLabel,
                    selected = draft.dueDateIso != null && draft.dueDateIso != todayIso && draft.dueDateIso != tomorrowIso,
                    selectedColor = colors.lime,
                    selectedTextColor = colors.inkDark,
                    onClick = onPickDate,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(text = "Priority", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskPriority.entries.forEach { priority ->
                    DaylineFilterPill(
                        label = priority.label,
                        selected = draft.priority == priority,
                        selectedColor = when (priority) {
                            TaskPriority.LOW -> colors.blue
                            TaskPriority.MEDIUM -> colors.peach
                            TaskPriority.HIGH -> colors.accent
                        },
                        selectedTextColor = if (priority == TaskPriority.HIGH) colors.onAccent else colors.inkDark,
                        onClick = { onUpdateDraft { it.copy(priority = priority) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(text = "List", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.lists.forEach { list ->
                    val isSelected = draft.listId == list.id
                    val listColor = listColorFromHex(list.colorHex)
                    DaylineFilterPill(
                        label = list.name,
                        selected = isSelected,
                        selectedColor = listColor,
                        selectedTextColor = if (isDarkContentOnColor(list.colorHex)) colors.inkDark else colors.onAccent,
                        onClick = { onUpdateDraft { it.copy(listId = list.id) } }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(text = "Reminder", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val reminderLabel = if (draft.reminder.isEnabled) draft.reminder.type.label else "Add reminder"
                DaylineFilterPill(
                    label = reminderLabel,
                    selected = draft.reminder.isEnabled,
                    selectedColor = colors.lime,
                    selectedTextColor = colors.inkDark,
                    onClick = onPickReminder
                )
                val repeatLabel = if (draft.recurrence.isRecurring) draft.recurrence.summaryLabel() else "Repeat"
                DaylineFilterPill(
                    label = repeatLabel,
                    selected = draft.recurrence.isRecurring,
                    selectedColor = colors.peach,
                    selectedTextColor = colors.inkDark,
                    onClick = onPickRepeat
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Create task",
                onClick = {
                    if (draft.title.isBlank()) {
                        showValidationError = true
                    } else {
                        onSave()
                    }
                },
                style = DaylineButtonStyle.ACCENT,
                pillRadius = 19.dp
            )
        }
    }
}

/**
 * Figma 05 / Tasks - Task Details (node 12:852)
 */
@Composable
fun TaskDetailsScreen(
    task: Task?,
    uiState: DaylineUiState,
    onBack: () -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onArchive: (String) -> Unit,
    onToggleComplete: (String) -> Unit,
    onAddSubtask: (String, String) -> Unit,
    onToggleSubtask: (String, String) -> Unit,
    onDeleteSubtask: (String, String) -> Unit,
    onMoveSubtaskUp: (String, String) -> Unit
) {
    val colors = DaylineTheme.colors
    if (task == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
                .statusBarsPadding()
                .padding(26.dp)
        ) {
            DaylineScreenTitleBlock(backLabel = "Tasks", onBack = onBack, title = "Task not found.")
        }
        return
    }

    val listName = uiState.listById(task.listId)?.name?.uppercase() ?: "UNASSIGNED"
    val eyebrow = "$listName / ${task.priority.label.uppercase()} PRIORITY"
    val dateStr = DateTimeUtils.formatRelativeDate(DateTimeUtils.parseDate(task.dueDateIso))
    val timeStr = DateTimeUtils.formatTime(task.dueTimeMinutes, uiState.settings.use24HourTime)
    val scheduleSummary = buildList {
        add(dateStr)
        if (timeStr != null) add(timeStr)
        if (task.recurrence.isRecurring) add(task.recurrence.summaryLabel())
        if (task.reminder.isEnabled) add(task.reminder.type.label)
    }.joinToString(" · ")

    var newSubtaskTitle by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") {
                DaylineScreenTitleBlock(
                    eyebrow = eyebrow,
                    title = task.title,
                    subtitle = scheduleSummary,
                    largeTitle = true,
                    trailing = {
                        Row {
                            IconButton(onClick = { onEdit(task) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit task", tint = colors.ink)
                            }
                            IconButton(onClick = { onDuplicate(task.id) }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate task", tint = colors.mut)
                            }
                            IconButton(onClick = { onArchive(task.id); onBack() }) {
                                Icon(Icons.Outlined.Inventory2, contentDescription = "Archive task", tint = colors.mut)
                            }
                            IconButton(onClick = { onDelete(task.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task", tint = colors.accent)
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "notes_section") {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface)
                        .clickable { onEdit(task) }
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = task.notes.ifBlank { "Tap Edit to add notes for this task." },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (task.notes.isBlank()) colors.mut else colors.ink
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item(key = "subtasks_header") {
                val doneCount = task.subtasks.count { it.isCompleted }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Subtasks",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.ink
                    )
                    if (task.subtasks.isNotEmpty()) {
                        Text(
                            text = "$doneCount of ${task.subtasks.size} done",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.lime
                        )
                    }
                }
            }

            items(items = task.subtasks.sortedBy { it.sortOrder }, key = { it.id }) { sub ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DaylineTaskCard(
                        title = sub.title,
                        subtitle = if (sub.isCompleted) "Completed" else "Pending",
                        completed = sub.isCompleted,
                        onToggleComplete = { onToggleSubtask(task.id, sub.id) },
                        onClick = { onToggleSubtask(task.id, sub.id) },
                        reducedMotion = uiState.settings.reducedMotion,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onMoveSubtaskUp(task.id, sub.id) }) {
                        Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move subtask up", tint = colors.mut)
                    }
                    IconButton(onClick = { onDeleteSubtask(task.id, sub.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete subtask", tint = colors.mut)
                    }
                }
            }

            item(key = "add_subtask_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (newSubtaskTitle.isEmpty()) {
                            Text(
                                text = "Add a subtask…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mut
                            )
                        }
                        BasicTextField(
                            value = newSubtaskTitle,
                            onValueChange = { newSubtaskTitle = it },
                            textStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = colors.ink
                            ),
                            cursorBrush = SolidColor(colors.lime),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subtask_input")
                                .semantics { contentDescription = "Add a subtask" }
                        )
                    }
                    IconButton(
                        onClick = {
                            if (newSubtaskTitle.isNotBlank()) {
                                onAddSubtask(task.id, newSubtaskTitle)
                                newSubtaskTitle = ""
                            }
                        }
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add subtask", tint = colors.lime)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = if (task.isCompleted) "Mark incomplete" else "Mark complete",
                onClick = { onToggleComplete(task.id) },
                style = if (task.isCompleted) DaylineButtonStyle.LIME else DaylineButtonStyle.SURFACE_ACTIVE,
                pillRadius = 19.dp
            )
        }
    }
}

/**
 * Figma 06 / Tasks - Edit Task (node 14:676)
 */
@Composable
fun EditTaskScreen(
    uiState: DaylineUiState,
    onUpdateDraft: ((TaskDraft) -> TaskDraft) -> Unit,
    onPickDate: () -> Unit,
    onPickReminder: () -> Unit,
    onPickRepeat: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val draft = uiState.draft
    var editingField by remember { mutableStateOf<String?>(null) }
    var tempText by remember { mutableStateOf("") }
    var showPriorityDialog by remember { mutableStateOf(false) }
    var showListDialog by remember { mutableStateOf(false) }

    val dueDateLabel = buildList {
        add(DateTimeUtils.formatRelativeDate(DateTimeUtils.parseDate(draft.dueDateIso)))
        DateTimeUtils.formatTime(draft.dueTimeMinutes, uiState.settings.use24HourTime)?.let { add(it) }
    }.joinToString(" · ")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp)
                .padding(top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DaylineScreenTitleBlock(
                backLabel = "Task details",
                onBack = onBack,
                title = "Edit task.",
                subtitle = "Update the details anytime."
            )
            Spacer(modifier = Modifier.height(10.dp))

            DaylineOptionRow(
                title = draft.title.ifBlank { "Untitled task" },
                subtitle = "Task title",
                onClick = {
                    tempText = draft.title
                    editingField = "title"
                }
            )
            DaylineOptionRow(
                title = draft.notes.ifBlank { "Add a note…" },
                subtitle = "Notes",
                onClick = {
                    tempText = draft.notes
                    editingField = "notes"
                }
            )
            DaylineOptionRow(
                title = dueDateLabel,
                subtitle = "Due date",
                onClick = onPickDate
            )
            DaylineOptionRow(
                title = draft.priority.label,
                subtitle = "Priority",
                onClick = { showPriorityDialog = true }
            )
            DaylineOptionRow(
                title = uiState.listById(draft.listId)?.name ?: "Unassigned",
                subtitle = "List",
                onClick = { showListDialog = true }
            )
            DaylineOptionRow(
                title = draft.reminder.type.label,
                subtitle = "Reminder",
                onClick = onPickReminder
            )
            DaylineOptionRow(
                title = draft.recurrence.summaryLabel(),
                subtitle = "Repeat",
                onClick = onPickRepeat
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Save changes",
                onClick = onSave,
                enabled = draft.title.isNotBlank(),
                style = DaylineButtonStyle.LIME
            )
        }
    }

    if (editingField != null) {
        val isTitle = editingField == "title"
        AlertDialog(
            onDismissRequest = { editingField = null },
            containerColor = colors.surface,
            title = { Text(if (isTitle) "Task title" else "Notes", color = colors.ink) },
            text = {
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it },
                    singleLine = isTitle,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (isTitle) onUpdateDraft { it.copy(title = tempText) }
                    else onUpdateDraft { it.copy(notes = tempText) }
                    editingField = null
                }) {
                    Text("Done", color = colors.lime)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingField = null }) {
                    Text("Cancel", color = colors.mut)
                }
            }
        )
    }

    DaylineBottomModalSheet(
        visible = showPriorityDialog,
        title = "Priority",
        onDismiss = { showPriorityDialog = false },
        reducedMotion = uiState.settings.reducedMotion
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskPriority.entries.forEach { p ->
                DaylineRadioCard(
                    title = p.label,
                    subtitle = if (draft.priority == p) "Selected" else "Set priority to ${p.label.lowercase()}",
                    selected = draft.priority == p,
                    onClick = {
                        onUpdateDraft { it.copy(priority = p) }
                        showPriorityDialog = false
                    }
                )
            }
        }
    }

    DaylineBottomModalSheet(
        visible = showListDialog,
        title = "List",
        onDismiss = { showListDialog = false },
        reducedMotion = uiState.settings.reducedMotion
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DaylineRadioCard(
                title = "Unassigned",
                subtitle = if (draft.listId == null) "Selected" else "No list",
                selected = draft.listId == null,
                onClick = {
                    onUpdateDraft { it.copy(listId = null) }
                    showListDialog = false
                }
            )
            uiState.lists.forEach { list ->
                DaylineRadioCard(
                    title = list.name,
                    subtitle = if (draft.listId == list.id) "Selected" else "Move task to ${list.name}",
                    selected = draft.listId == list.id,
                    onClick = {
                        onUpdateDraft { it.copy(listId = list.id) }
                        showListDialog = false
                    }
                )
            }
        }
    }
}

/**
 * Figma 22 / Tasks - Delete Confirmation (node 14:905)
 */
@Composable
fun DeleteTaskConfirmationScreen(
    task: Task?,
    uiState: DaylineUiState,
    onConfirmDelete: (String) -> Unit,
    onCancel: () -> Unit
) {
    val colors = DaylineTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DaylineScreenTitleBlock(
                backLabel = "Task details",
                onBack = onCancel,
                title = "Delete task?",
                subtitle = "This action cannot be undone."
            )
            Spacer(modifier = Modifier.height(26.dp))
            if (task != null) {
                DaylineOptionRow(
                    title = task.title,
                    subtitle = formatTaskMeta(task, uiState),
                    showChevron = false
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            DaylinePrimaryButton(
                text = "Delete task",
                onClick = { task?.let { onConfirmDelete(it.id) } },
                style = DaylineButtonStyle.ACCENT
            )
            Spacer(modifier = Modifier.height(12.dp))
            DaylinePrimaryButton(
                text = "Cancel",
                onClick = onCancel,
                style = DaylineButtonStyle.SURFACE
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
