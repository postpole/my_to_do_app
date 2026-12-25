package com.dayline.postpole.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayline.postpole.data.model.TaskList
import com.dayline.postpole.ui.components.DaylineBottomNavBar
import com.dayline.postpole.ui.components.DaylineButtonStyle
import com.dayline.postpole.ui.components.DaylineColorPaletteRow
import com.dayline.postpole.ui.components.DaylineOptionRow
import com.dayline.postpole.ui.components.DaylinePrimaryButton
import com.dayline.postpole.ui.components.DaylineRadioCard
import com.dayline.postpole.ui.components.DaylineScreenTitleBlock
import com.dayline.postpole.ui.components.DaylineTab
import com.dayline.postpole.ui.components.DaylineTaskCard
import com.dayline.postpole.ui.theme.DaylineListPalette
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import com.dayline.postpole.ui.theme.isDarkContentOnColor
import com.dayline.postpole.ui.theme.listColorFromHex
import com.dayline.postpole.ui.viewmodel.DaylineUiState
import com.dayline.postpole.utils.DateTimeUtils
import java.time.LocalDate

/**
 * Figma 12 / Lists - All Lists (node 12:667)
 */
@Composable
fun AllListsScreen(
    uiState: DaylineUiState,
    onOpenList: (String) -> Unit,
    onCreateList: () -> Unit,
    onSelectTab: (DaylineTab) -> Unit
) {
    val colors = DaylineTheme.colors
    val rows = remember(uiState.lists) { uiState.lists.chunked(2) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                DaylineScreenTitleBlock(
                    eyebrow = "MAKE IT YOURS",
                    title = "My lists.",
                    subtitle = "A place for every part of life.",
                    largeTitle = true
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            items(items = rows, key = { pair -> pair.joinToString("-") { it.id } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEachIndexed { colIdx, list ->
                        val globalIndex = uiState.lists.indexOf(list) + 1
                        val listTasks = uiState.tasks.filter { it.listId == list.id && !it.isArchived }
                        val doneCount = listTasks.count { it.isCompleted }
                        val progress = if (listTasks.isEmpty()) 0f else doneCount.toFloat() / listTasks.size.toFloat()
                        ListGridCard(
                            indexNumber = globalIndex,
                            list = list,
                            taskCount = listTasks.size,
                            progress = progress,
                            onClick = { onOpenList(list.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "create_list_cta") {
                Spacer(modifier = Modifier.height(16.dp))
                DaylinePrimaryButton(
                    text = "+  Create a list",
                    onClick = onCreateList,
                    style = DaylineButtonStyle.SURFACE_ACTIVE,
                    pillRadius = 19.dp
                )
            }
        }

        // Bottom navigation bar is hosted persistently in DaylineNavHost
    }
}

@Composable
private fun ListGridCard(
    indexNumber: Int,
    list: TaskList,
    taskCount: Int,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = listColorFromHex(list.colorHex)
    val fgColor = if (isDarkContentOnColor(list.colorHex)) Color(0xFF222720) else Color(0xFFF4F5EF)
    val trackColor = Color(0xFF292E28)
    val fillColor = if (list.colorHex == 0xFFDDF0A7L) Color(0xFF353D32) else Color(0xFFDDF0A7)

    Column(
        modifier = modifier
            .height(198.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = indexNumber.toString().padStart(2, '0'),
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = fgColor
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = list.name,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 23.sp,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${taskCount.toString().padStart(2, '0')} ${if (taskCount == 1) "task" else "tasks"}",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = fgColor.copy(alpha = 0.85f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(trackColor)
        ) {
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(fillColor)
                )
            }
        }
    }
}

/**
 * Figma 13 / Lists - Create List (node 14:708)
 */
@Composable
fun CreateListScreen(
    onCreate: (String, Long) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(DaylineListPalette.first()) }
    var showValidation by remember { mutableStateOf(false) }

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
                backLabel = "Lists",
                onBack = onBack,
                title = "New list.",
                subtitle = "Give your tasks a home."
            )
            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box {
                    if (name.isEmpty()) {
                        Text(
                            text = "Weekend plans",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.mut
                        )
                    }
                    BasicTextField(
                        value = name,
                        onValueChange = {
                            showValidation = false
                            name = it
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = colors.ink
                        ),
                        cursorBrush = SolidColor(colors.lime),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(text = "List name", style = MaterialTheme.typography.bodySmall, color = colors.mut)
            }

            if (showValidation) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Please enter a list name.", style = MaterialTheme.typography.bodySmall, color = colors.accent)
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(text = "Choose a color", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Spacer(modifier = Modifier.height(16.dp))
            DaylineColorPaletteRow(
                selectedHex = selectedColor,
                onSelect = { selectedColor = it }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Create list",
                onClick = {
                    if (name.isBlank()) showValidation = true
                    else onCreate(name, selectedColor)
                },
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 14 / Lists - List Details (node 14:726)
 */
@Composable
fun ListDetailsScreen(
    list: TaskList?,
    uiState: DaylineUiState,
    onBack: () -> Unit,
    onEditList: (String) -> Unit,
    onDeleteList: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (String) -> Unit,
    onAddTaskToList: (String) -> Unit
) {
    val colors = DaylineTheme.colors
    if (list == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
                .statusBarsPadding()
                .padding(26.dp)
        ) {
            DaylineScreenTitleBlock(backLabel = "Lists", onBack = onBack, title = "List not found.")
        }
        return
    }

    val tasksInList = remember(uiState.tasks, list.id) {
        uiState.tasks.filter { it.listId == list.id && !it.isArchived }
            .sortedWith(compareBy({ it.isCompleted }, { it.dueDateIso ?: "9999-12-31" }))
    }
    val remaining = tasksInList.count { it.isActive }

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
                    backLabel = "Lists",
                    onBack = onBack,
                    title = "${list.name}.",
                    subtitle = "$remaining ${if (remaining == 1) "task" else "tasks"} remaining",
                    trailing = {
                        Row {
                            IconButton(onClick = { onEditList(list.id) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit list", tint = colors.ink)
                            }
                            IconButton(onClick = { onDeleteList(list.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete list", tint = colors.accent)
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (tasksInList.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.surface)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No tasks in ${list.name} yet.", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                        Text("Tap + Add task below to get started.", style = MaterialTheme.typography.bodySmall, color = colors.mut)
                    }
                }
            } else {
                items(items = tasksInList, key = { it.id }) { task ->
                    DaylineTaskCard(
                        title = task.title,
                        subtitle = buildList {
                            add(DateTimeUtils.formatRelativeDate(DateTimeUtils.parseDate(task.dueDateIso)))
                            add(task.priority.label)
                        }.joinToString(" · "),
                        completed = task.isCompleted,
                        onToggleComplete = { onToggleTask(task.id) },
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
                text = "+ Add task",
                onClick = { onAddTaskToList(list.id) },
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 24 / Lists - Edit List (node 19:97)
 */
@Composable
fun EditListScreen(
    list: TaskList?,
    onSave: (String, String, Long) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    if (list == null) return
    var name by remember(list.id) { mutableStateOf(list.name) }
    var selectedColor by remember(list.id) { mutableLongStateOf(list.colorHex) }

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
                backLabel = list.name,
                onBack = onBack,
                title = "Edit list.",
                subtitle = "Make this space your own."
            )
            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BasicTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = colors.ink
                    ),
                    cursorBrush = SolidColor(colors.lime),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(text = "List name", style = MaterialTheme.typography.bodySmall, color = colors.mut)
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(text = "List color", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            Spacer(modifier = Modifier.height(16.dp))
            DaylineColorPaletteRow(
                selectedHex = selectedColor,
                onSelect = { selectedColor = it }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Save changes",
                onClick = { if (name.isNotBlank()) onSave(list.id, name, selectedColor) },
                enabled = name.isNotBlank(),
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 25 / Lists - Delete Confirmation (node 19:115)
 */
@Composable
fun DeleteListConfirmationScreen(
    list: TaskList?,
    uiState: DaylineUiState,
    onConfirmDelete: (String, Boolean) -> Unit,
    onCancel: () -> Unit
) {
    val colors = DaylineTheme.colors
    if (list == null) return
    val pendingCount = uiState.tasks.count { it.listId == list.id && it.isActive }
    var deleteTasks by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = list.name,
            onBack = onCancel,
            title = "Delete list?",
            subtitle = "Choose what happens to its tasks."
        )
        Spacer(modifier = Modifier.height(22.dp))
        DaylineOptionRow(
            title = list.name,
            subtitle = "$pendingCount pending ${if (pendingCount == 1) "task" else "tasks"}",
            showChevron = false
        )
        Spacer(modifier = Modifier.height(22.dp))
        DaylineRadioCard(
            title = "Keep tasks",
            subtitle = "Move tasks to the unassigned list",
            selected = !deleteTasks,
            onClick = { deleteTasks = false }
        )
        Spacer(modifier = Modifier.height(10.dp))
        DaylineRadioCard(
            title = "Delete tasks",
            subtitle = "Remove the list and all its tasks",
            selected = deleteTasks,
            onClick = { deleteTasks = true }
        )
        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(
            text = "Delete list",
            onClick = { onConfirmDelete(list.id, deleteTasks) },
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

/**
 * Figma 15 / Calendar - Overview (node 12:705)
 */
@Composable
fun CalendarScreen(
    uiState: DaylineUiState,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onOpenTask: (String) -> Unit,
    onCreateTaskForDate: (LocalDate) -> Unit,
    onSelectTab: (DaylineTab) -> Unit
) {
    val colors = DaylineTheme.colors
    val selectedDate = uiState.selectedCalendarDate
    val displayedMonth = uiState.displayedCalendarMonth
    val today = DateTimeUtils.today()
    var showMonthGrid by remember { mutableStateOf(false) }

    val weekDates = remember(selectedDate, uiState.settings.firstDayOfWeek) {
        DateTimeUtils.weekDatesFor(selectedDate, uiState.settings.firstDayOfWeek)
    }
    val monthCells = remember(displayedMonth, uiState.settings.firstDayOfWeek) {
        DateTimeUtils.monthGridCells(displayedMonth, uiState.settings.firstDayOfWeek)
    }
    val datesWithTasks = remember(uiState.tasks) {
        uiState.tasks.filter { !it.isArchived }.mapNotNull { it.dueDateIso }.toSet()
    }
    val scheduledTasks = remember(uiState.tasks, selectedDate) {
        uiState.tasksForDate(selectedDate)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                DaylineScreenTitleBlock(
                    eyebrow = "PLAN AHEAD",
                    title = "${DateTimeUtils.formatMonthOnly(displayedMonth)}.",
                    subtitle = DateTimeUtils.formatFullDate(selectedDate),
                    largeTitle = true,
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = onJumpToday) {
                                Text("Today", color = colors.lime)
                            }
                            TextButton(onClick = { showMonthGrid = !showMonthGrid }) {
                                Text(if (showMonthGrid) "Week" else "Month", color = colors.mut)
                            }
                        }
                    }
                )
            }

            if (showMonthGrid) {
                item(key = "month_grid") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.surface)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onPreviousMonth) {
                                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month", tint = colors.ink)
                            }
                            Text(
                                text = DateTimeUtils.formatMonthYear(displayedMonth),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            IconButton(onClick = onNextMonth) {
                                Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month", tint = colors.ink)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            DateTimeUtils.orderedDaysOfWeek(uiState.settings.firstDayOfWeek).forEach { dow ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = DateTimeUtils.dayInitial(dow),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mut
                                    )
                                }
                            }
                        }

                        monthCells.chunked(7).forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                week.forEach { cellDate ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (cellDate != null) {
                                            val isSelected = cellDate == selectedDate
                                            val isToday = cellDate == today
                                            val hasTasks = cellDate.toString() in datesWithTasks
                                            Column(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> colors.lime
                                                            isToday -> colors.surfaceActive
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .clickable { onSelectDate(cellDate) },
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = cellDate.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (isSelected) colors.inkDark else colors.ink
                                                )
                                                if (hasTasks) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) colors.inkDark else colors.lime)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "week_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.surface)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        weekDates.forEach { date ->
                            val isSelected = date == selectedDate
                            val hasTasks = date.toString() in datesWithTasks
                            Column(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (isSelected) colors.lime else Color.Transparent)
                                    .clickable(role = Role.Tab) { onSelectDate(date) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = DateTimeUtils.dayInitial(date.dayOfWeek),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) colors.inkDark else colors.mut
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 18.sp,
                                    color = if (isSelected) colors.inkDark else colors.ink
                                )
                                if (hasTasks) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) colors.inkDark else colors.lime)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "schedule_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your schedule",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.ink
                    )
                    TextButton(onClick = { onCreateTaskForDate(selectedDate) }) {
                        Text("+ Add", color = colors.lime)
                    }
                }
            }

            if (scheduledTasks.isEmpty()) {
                item(key = "schedule_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No tasks scheduled for ${DateTimeUtils.formatRelativeDate(selectedDate)}.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.ink
                        )
                        Text(
                            text = "Tap + Add to schedule something on this day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mut
                        )
                    }
                }
            } else {
                items(items = scheduledTasks, key = { it.id }) { task ->
                    val listHex = uiState.listById(task.listId)?.colorHex ?: 0xFF292E28L
                    val blockColor = listColorFromHex(listHex)
                    val blockTextColor = if (isDarkContentOnColor(listHex)) Color(0xFF222720) else colors.ink
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DateTimeUtils.formatTimelineTime(task.dueTimeMinutes),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mut,
                            modifier = Modifier.width(62.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(66.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(blockColor)
                                .clickable(role = Role.Button) { onOpenTask(task.id) }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = blockTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Bottom navigation bar is hosted persistently in DaylineNavHost
    }
}
