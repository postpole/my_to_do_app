package com.dayline.postpole.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayline.postpole.data.model.Task
import com.dayline.postpole.data.model.TaskPriority
import com.dayline.postpole.ui.components.DaylineBottomNavBar
import com.dayline.postpole.ui.components.DaylineButtonStyle
import com.dayline.postpole.ui.components.DaylineDailyRhythmCard
import com.dayline.postpole.ui.components.DaylineFilterPill
import com.dayline.postpole.ui.components.DaylinePrimaryButton
import com.dayline.postpole.ui.components.DaylineScreenTitleBlock
import com.dayline.postpole.ui.components.DaylineTab
import com.dayline.postpole.ui.components.DaylineTaskCard
import com.dayline.postpole.ui.components.DaylineUndoSnackbar
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import com.dayline.postpole.ui.viewmodel.DaylineUiState
import com.dayline.postpole.ui.viewmodel.QuickTaskFilter
import com.dayline.postpole.utils.DateTimeUtils
import java.time.LocalDate

/**
 * Figma 02 / Home - Today (node 12:568) & 23 / Tasks - Empty State (node 12:875)
 */
@Composable
fun HomeScreen(
    uiState: DaylineUiState,
    onSelectDate: (LocalDate) -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (String) -> Unit,
    onCreateTask: () -> Unit,
    onViewAllTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTab: (DaylineTab) -> Unit,
    onUndo: () -> Unit,
    onDismissStorageError: () -> Unit
) {
    val colors = DaylineTheme.colors
    val selectedDate = uiState.selectedHomeDate
    val dayTasks = remember(uiState.tasks, selectedDate) {
        uiState.tasksForDate(selectedDate)
    }
    val completedToday = dayTasks.count { it.isCompleted }
    val totalToday = dayTasks.size
    val activeDayTasks = dayTasks.filter { it.isActive }
    val hasAnyTasksAtAll = uiState.tasks.any { !it.isArchived }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (!hasAnyTasksAtAll) {
            // Figma 23 / Tasks - Empty State (node 12:875)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 26.dp)
                    .padding(top = 12.dp, bottom = 96.dp)
            ) {
                DaylineScreenTitleBlock(
                    eyebrow = "ALL CAUGHT UP",
                    title = "Room to\nbreathe.",
                    largeTitle = true,
                    trailing = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = colors.mut
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .background(colors.lime)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "0",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 100.sp,
                        letterSpacing = (-4).sp,
                        color = colors.inkDark
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))

                Text(
                    text = "Nothing on your list today.",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 19.sp,
                    color = colors.ink,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.weight(1f))

                DaylinePrimaryButton(
                    text = "+  Add a task",
                    onClick = onCreateTask,
                    style = DaylineButtonStyle.SURFACE_ACTIVE,
                    pillRadius = 19.dp
                )
            }
        } else {
            val weekDates = remember(selectedDate, uiState.settings.firstDayOfWeek) {
                DateTimeUtils.weekDatesFor(selectedDate, uiState.settings.firstDayOfWeek)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 26.dp,
                    end = 26.dp,
                    top = 12.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "header") {
                    DaylineScreenTitleBlock(
                        eyebrow = DateTimeUtils.formatEyebrowDate(selectedDate),
                        title = "Make today\ncount.",
                        largeTitle = true,
                        trailing = {
                            Row {
                                IconButton(onClick = onCreateTask) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Create task",
                                        tint = colors.ink
                                    )
                                }
                                IconButton(onClick = onOpenSettings) {
                                    Icon(
                                        imageVector = Icons.Outlined.Settings,
                                        contentDescription = "Settings",
                                        tint = colors.mut
                                    )
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (uiState.storageError != null) {
                    item(key = "storage_error") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.accent.copy(alpha = 0.2f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.storageError,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.ink,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissStorageError) {
                                Text("Dismiss", color = colors.lime)
                            }
                        }
                    }
                }

                item(key = "week_strip") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDates.forEach { date ->
                            val isSelected = date == selectedDate
                            Column(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(66.dp)
                                    .clip(RoundedCornerShape(23.dp))
                                    .background(if (isSelected) colors.surfaceActive else colors.surface)
                                    .clickable(role = Role.Tab) { onSelectDate(date) }
                                    .semantics {
                                        contentDescription = DateTimeUtils.formatFullDate(date)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = DateTimeUtils.dayInitial(date.dayOfWeek),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) colors.lime else colors.mut
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = colors.ink
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item(key = "daily_rhythm") {
                    DaylineDailyRhythmCard(
                        completedCount = completedToday,
                        totalCount = totalToday,
                        reducedMotion = uiState.settings.reducedMotion
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                item(key = "up_next_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Up next",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.ink
                        )
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button, onClick = onViewAllTasks)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mut
                            )
                        }
                    }
                }

                if (activeDayTasks.isEmpty()) {
                    item(key = "day_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.surface)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (totalToday > 0) "All tasks for this day are complete." else "Nothing scheduled for this day.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.ink
                            )
                            DaylinePrimaryButton(
                                text = "+  Add a task",
                                onClick = onCreateTask,
                                style = DaylineButtonStyle.SURFACE_ACTIVE,
                                pillRadius = 19.dp
                            )
                        }
                    }
                } else {
                    items(items = activeDayTasks, key = { it.id }) { task ->
                        DaylineTaskCard(
                            title = task.title,
                            subtitle = formatTaskMeta(task, uiState),
                            completed = task.isCompleted,
                            onToggleComplete = { onToggleTask(task.id) },
                            onClick = { onOpenTask(task.id) },
                            reducedMotion = uiState.settings.reducedMotion
                        )
                    }
                }
            }
        }

        // Figma 26 / Tasks - Completion Undo snackbar overlay
        AnimatedVisibility(
            visible = uiState.undoAction != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp)
                .padding(bottom = 94.dp)
        ) {
            uiState.undoAction?.let { action ->
                DaylineUndoSnackbar(
                    message = action.message,
                    actionLabel = "Undo",
                    onAction = onUndo
                )
            }
        }

        // Bottom navigation bar is hosted persistently in DaylineNavHost so it stays stationary across tab switches
    }
}

/**
 * Figma 03 / Tasks - All Tasks (node 12:625)
 */
@Composable
fun AllTasksScreen(
    uiState: DaylineUiState,
    onSelectQuickFilter: (QuickTaskFilter) -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (String) -> Unit,
    onToggleSelectTask: (String) -> Unit,
    onClearSelection: () -> Unit,
    onBulkComplete: () -> Unit,
    onBulkDelete: () -> Unit,
    onBulkMoveToList: (String?) -> Unit,
    onCreateTask: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFilterSort: () -> Unit,
    onOpenUpcoming: () -> Unit,
    onOpenCompleted: () -> Unit,
    onSelectTab: (DaylineTab) -> Unit,
    onUndo: () -> Unit
) {
    val colors = DaylineTheme.colors
    val tasks = remember(uiState.tasks, uiState.filterSort) { uiState.filteredAndSortedTasks() }
    val priorityTasks = remember(tasks) { tasks.filter { it.priority == TaskPriority.HIGH && it.isActive } }
    val otherTasks = remember(tasks, priorityTasks) { tasks.filterNot { it in priorityTasks } }
    val activeCount = uiState.activeTasks.size
    var showMoveDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 26.dp,
                end = 26.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") {
                DaylineScreenTitleBlock(
                    eyebrow = "YOUR SPACE",
                    title = "All tasks.",
                    subtitle = "Make room for what matters.",
                    largeTitle = true,
                    trailing = {
                        Row {
                            IconButton(onClick = onOpenSearch) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Search tasks",
                                    tint = colors.ink
                                )
                            }
                            IconButton(onClick = onOpenFilterSort) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = "Filter and sort",
                                    tint = colors.mut
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (uiState.selectedTaskIds.isNotEmpty()) {
                item(key = "bulk_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceActive)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.selectedTaskIds.size} selected",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.lime
                        )
                        Row {
                            IconButton(onClick = onBulkComplete) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Complete selected", tint = colors.lime)
                            }
                            IconButton(onClick = { showMoveDialog = true }) {
                                Icon(Icons.AutoMirrored.Outlined.DriveFileMove, contentDescription = "Move selected", tint = colors.ink)
                            }
                            IconButton(onClick = onBulkDelete) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete selected", tint = colors.accent)
                            }
                            TextButton(onClick = onClearSelection) {
                                Text("Done", color = colors.mut)
                            }
                        }
                    }
                }
            }

            item(key = "filter_pills") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DaylineFilterPill(
                        label = "All · $activeCount",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.ALL,
                        onClick = { onSelectQuickFilter(QuickTaskFilter.ALL) }
                    )
                    DaylineFilterPill(
                        label = "Today",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.TODAY,
                        onClick = { onSelectQuickFilter(QuickTaskFilter.TODAY) }
                    )
                    DaylineFilterPill(
                        label = "Upcoming",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.UPCOMING,
                        onClick = onOpenUpcoming
                    )
                    DaylineFilterPill(
                        label = "Completed",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.COMPLETED,
                        onClick = onOpenCompleted
                    )
                    DaylineFilterPill(
                        label = "Overdue",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.OVERDUE,
                        onClick = { onSelectQuickFilter(QuickTaskFilter.OVERDUE) }
                    )
                    DaylineFilterPill(
                        label = "Important",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.IMPORTANT,
                        onClick = { onSelectQuickFilter(QuickTaskFilter.IMPORTANT) }
                    )
                    DaylineFilterPill(
                        label = "Archived",
                        selected = uiState.filterSort.quickFilter == QuickTaskFilter.ARCHIVED,
                        onClick = { onSelectQuickFilter(QuickTaskFilter.ARCHIVED) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (tasks.isEmpty()) {
                item(key = "empty_tasks") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.surface)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No tasks here yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Text(
                            text = "Create a new task or adjust your filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mut
                        )
                    }
                }
            } else {
                if (priorityTasks.isNotEmpty()) {
                    item(key = "priority_header") {
                        Text(
                            text = "Priority",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.ink,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }
                    items(items = priorityTasks, key = { it.id }) { task ->
                        DaylineTaskCard(
                            title = task.title,
                            subtitle = formatTaskMeta(task, uiState, includePriority = true),
                            completed = task.isCompleted,
                            selected = task.id in uiState.selectedTaskIds,
                            onToggleComplete = { onToggleTask(task.id) },
                            onClick = {
                                if (uiState.selectedTaskIds.isNotEmpty()) onToggleSelectTask(task.id)
                                else onOpenTask(task.id)
                            },
                            onLongClick = { onToggleSelectTask(task.id) },
                            reducedMotion = uiState.settings.reducedMotion
                        )
                    }
                }

                if (otherTasks.isNotEmpty()) {
                    item(key = "other_header") {
                        Text(
                            text = if (priorityTasks.isNotEmpty()) "Later today" else "Tasks",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.ink,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                        )
                    }
                    items(items = otherTasks, key = { it.id }) { task ->
                        DaylineTaskCard(
                            title = task.title,
                            subtitle = formatTaskMeta(task, uiState),
                            completed = task.isCompleted,
                            selected = task.id in uiState.selectedTaskIds,
                            onToggleComplete = { onToggleTask(task.id) },
                            onClick = {
                                if (uiState.selectedTaskIds.isNotEmpty()) onToggleSelectTask(task.id)
                                else onOpenTask(task.id)
                            },
                            onLongClick = { onToggleSelectTask(task.id) },
                            reducedMotion = uiState.settings.reducedMotion
                        )
                    }
                }
            }

            item(key = "new_task_cta") {
                Spacer(modifier = Modifier.height(14.dp))
                DaylinePrimaryButton(
                    text = "+  New task",
                    onClick = onCreateTask,
                    style = DaylineButtonStyle.ACCENT,
                    pillRadius = 19.dp
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.undoAction != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp)
                .padding(bottom = 94.dp)
        ) {
            uiState.undoAction?.let { action ->
                DaylineUndoSnackbar(
                    message = action.message,
                    actionLabel = "Undo",
                    onAction = onUndo
                )
            }
        }

        // Bottom navigation bar is hosted persistently in DaylineNavHost so it stays stationary across tab switches
    }

    if (showMoveDialog) {
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            containerColor = colors.surface,
            title = { Text("Move to list", color = colors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        onBulkMoveToList(null)
                        showMoveDialog = false
                    }) {
                        Text("Unassigned", color = colors.mut)
                    }
                    uiState.lists.forEach { list ->
                        TextButton(onClick = {
                            onBulkMoveToList(list.id)
                            showMoveDialog = false
                        }) {
                            Text(list.name, color = colors.ink)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoveDialog = false }) {
                    Text("Cancel", color = colors.lime)
                }
            }
        )
    }
}

/**
 * Figma 07 / Tasks - Completed Tasks (node 14:653)
 */
@Composable
fun CompletedTasksScreen(
    uiState: DaylineUiState,
    onBack: () -> Unit,
    onRestoreTask: (String) -> Unit,
    onOpenTask: (String) -> Unit,
    onClearCompleted: () -> Unit
) {
    val colors = DaylineTheme.colors
    val completed = uiState.completedTasks
    var showClearConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") {
                DaylineScreenTitleBlock(
                    backLabel = "Tasks",
                    onBack = onBack,
                    title = "Done & dusted.",
                    subtitle = "Celebrate the small wins.",
                    trailing = if (completed.isNotEmpty()) {
                        {
                            TextButton(onClick = { showClearConfirm = true }) {
                                Text("Clear all", color = colors.accent)
                            }
                        }
                    } else null
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (completed.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.surface)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No completed tasks yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Text(
                            text = "Check off a task and it will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mut
                        )
                    }
                }
            } else {
                items(items = completed, key = { it.id }) { task ->
                    DaylineTaskCard(
                        title = task.title,
                        subtitle = DateTimeUtils.formatCompletedTimestamp(
                            task.completedAtEpochMs,
                            uiState.settings.use24HourTime
                        ),
                        completed = true,
                        onToggleComplete = { onRestoreTask(task.id) },
                        onClick = { onOpenTask(task.id) },
                        reducedMotion = uiState.settings.reducedMotion
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Back to tasks",
                onClick = onBack,
                style = DaylineButtonStyle.LIME
            )
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = colors.surface,
            title = { Text("Clear completed tasks?", color = colors.ink) },
            text = {
                Text(
                    "This will permanently remove all ${completed.size} completed tasks.",
                    color = colors.mut
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearCompleted()
                    showClearConfirm = false
                }) {
                    Text("Clear", color = colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = colors.ink)
                }
            }
        )
    }
}

/**
 * Figma 08 / Tasks - Upcoming Tasks (node 14:944)
 */
@Composable
fun UpcomingTasksScreen(
    uiState: DaylineUiState,
    onBack: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (String) -> Unit
) {
    val colors = DaylineTheme.colors
    val today = DateTimeUtils.today()
    val grouped = remember(uiState.tasks) {
        uiState.activeTasks
            .mapNotNull { task ->
                val date = DateTimeUtils.parseDate(task.dueDateIso)
                if (date != null && date.isAfter(today)) date to task else null
            }
            .sortedWith(compareBy<Pair<LocalDate, Task>> { it.first }.thenBy { it.second.dueTimeMinutes ?: Int.MAX_VALUE })
            .groupBy { it.first }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            DaylineScreenTitleBlock(
                backLabel = "Tasks",
                onBack = onBack,
                title = "Coming up.",
                subtitle = "A little planning goes a long way."
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (grouped.isEmpty()) {
            item(key = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Nothing upcoming yet.",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    Text(
                        text = "Schedule tasks for future dates to see them here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mut
                    )
                }
            }
        } else {
            grouped.forEach { (date, pairs) ->
                item(key = "date_$date") {
                    Text(
                        text = DateTimeUtils.formatRelativeDate(date, today),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.ink,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                    )
                }
                items(items = pairs.map { it.second }, key = { it.id }) { task ->
                    DaylineTaskCard(
                        title = task.title,
                        subtitle = formatTaskMeta(task, uiState),
                        completed = task.isCompleted,
                        onToggleComplete = { onToggleTask(task.id) },
                        onClick = { onOpenTask(task.id) },
                        reducedMotion = uiState.settings.reducedMotion
                    )
                }
            }
        }
    }
}

fun formatTaskMeta(task: Task, uiState: DaylineUiState, includePriority: Boolean = false): String {
    val parts = mutableListOf<String>()
    if (includePriority && task.priority == TaskPriority.HIGH) {
        parts.add("High priority")
    }
    uiState.listById(task.listId)?.name?.let { parts.add(it) }
    val timeStr = DateTimeUtils.formatTime(task.dueTimeMinutes, uiState.settings.use24HourTime)
    if (timeStr != null) {
        parts.add(timeStr)
    } else if (!includePriority) {
        val date = DateTimeUtils.parseDate(task.dueDateIso)
        if (date != null && date != DateTimeUtils.today()) {
            parts.add(DateTimeUtils.formatRelativeDate(date))
        } else {
            parts.add("Anytime")
        }
    }
    if (task.subtasks.isNotEmpty()) {
        val done = task.subtasks.count { it.isCompleted }
        parts.add("$done/${task.subtasks.size} subtasks")
    }
    return parts.joinToString(" · ")
}
