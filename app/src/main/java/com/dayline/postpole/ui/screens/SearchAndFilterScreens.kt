package com.dayline.postpole.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayline.postpole.data.model.TaskFilterStatus
import com.dayline.postpole.data.model.TaskPriority
import com.dayline.postpole.data.model.TaskSortOption
import com.dayline.postpole.ui.components.DaylineBottomModalSheet
import com.dayline.postpole.ui.components.DaylineButtonStyle
import com.dayline.postpole.ui.components.DaylineOptionRow
import com.dayline.postpole.ui.components.DaylinePrimaryButton
import com.dayline.postpole.ui.components.DaylineRadioCard
import com.dayline.postpole.ui.components.DaylineScreenTitleBlock
import com.dayline.postpole.ui.components.DaylineTaskCard
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import com.dayline.postpole.ui.viewmodel.DaylineUiState
import com.dayline.postpole.ui.viewmodel.FilterSortState

/**
 * Figma 09 / Search - Task Search (node 14:608) & 11 / Search - No Results (node 14:932)
 */
@Composable
fun SearchScreen(
    uiState: DaylineUiState,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenTask: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val results = remember(uiState.tasks, uiState.searchQuery, uiState.lists) {
        uiState.searchResults()
    }
    val isNoResults = uiState.searchQuery.isNotBlank() && results.isEmpty()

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
                    backLabel = if (isNoResults) "Search" else "Tasks",
                    onBack = if (isNoResults) onClearSearch else onBack,
                    title = if (isNoResults) "Nothing found." else "Find a task.",
                    subtitle = if (isNoResults) "Try another word or clear your filters." else "Search your entire planner."
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "search_input") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search tasks",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.mut
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = onQueryChange,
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
                        Text(
                            text = if (isNoResults) "No matching results" else "Search tasks or notes",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mut
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = onClearSearch) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = colors.mut)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!isNoResults) {
                item(key = "result_count") {
                    Text(
                        text = "${results.size} ${if (results.size == 1) "result" else "results"}",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                        color = colors.mut
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                items(items = results, key = { it.id }) { task ->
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

        if (isNoResults) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 26.dp, vertical = 22.dp)
            ) {
                DaylinePrimaryButton(
                    text = "Clear search",
                    onClick = onClearSearch,
                    style = DaylineButtonStyle.LIME
                )
            }
        }
    }
}

/**
 * Figma 10 / Search - Filter and Sort (node 14:629)
 */
@Composable
fun FilterSortScreen(
    uiState: DaylineUiState,
    onUpdateFilter: ((FilterSortState) -> FilterSortState) -> Unit,
    onApply: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val filter = uiState.filterSort
    var activePicker by remember { mutableStateOf<String?>(null) }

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
                backLabel = "Tasks",
                onBack = onBack,
                title = "Make it yours.",
                subtitle = "Choose what appears in your list."
            )
            Spacer(modifier = Modifier.height(10.dp))

            DaylineOptionRow(
                title = "Sort by",
                subtitle = filter.sortOption.label,
                onClick = { activePicker = "sort" }
            )
            DaylineOptionRow(
                title = "Priority",
                subtitle = filter.priorityFilter?.label ?: "All priorities",
                onClick = { activePicker = "priority" }
            )
            DaylineOptionRow(
                title = "List",
                subtitle = uiState.listById(filter.listFilterId)?.name ?: "All lists",
                onClick = { activePicker = "list" }
            )
            DaylineOptionRow(
                title = "Status",
                subtitle = filter.statusFilter.label,
                onClick = { activePicker = "status" }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Apply filters",
                onClick = onApply,
                style = DaylineButtonStyle.LIME
            )
        }
    }

    DaylineBottomModalSheet(
        visible = activePicker != null,
        title = when (activePicker) {
            "sort" -> "Sort by"
            "priority" -> "Priority"
            "list" -> "List"
            "status" -> "Status"
            else -> ""
        },
        onDismiss = { activePicker = null },
        reducedMotion = uiState.settings.reducedMotion
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (activePicker) {
                "sort" -> TaskSortOption.entries.forEach { opt ->
                    DaylineRadioCard(
                        title = opt.label,
                        subtitle = if (filter.sortOption == opt) "Selected" else "Tap to select",
                        selected = filter.sortOption == opt,
                        onClick = {
                            onUpdateFilter { it.copy(sortOption = opt) }
                            activePicker = null
                        }
                    )
                }
                "priority" -> {
                    DaylineRadioCard(
                        title = "All priorities",
                        subtitle = if (filter.priorityFilter == null) "Selected" else "Show every priority",
                        selected = filter.priorityFilter == null,
                        onClick = {
                            onUpdateFilter { it.copy(priorityFilter = null) }
                            activePicker = null
                        }
                    )
                    TaskPriority.entries.forEach { p ->
                        DaylineRadioCard(
                            title = p.label,
                            subtitle = if (filter.priorityFilter == p) "Selected" else "Filter by ${p.label.lowercase()}",
                            selected = filter.priorityFilter == p,
                            onClick = {
                                onUpdateFilter { it.copy(priorityFilter = p) }
                                activePicker = null
                            }
                        )
                    }
                }
                "list" -> {
                    DaylineRadioCard(
                        title = "All lists",
                        subtitle = if (filter.listFilterId == null) "Selected" else "Show every list",
                        selected = filter.listFilterId == null,
                        onClick = {
                            onUpdateFilter { it.copy(listFilterId = null) }
                            activePicker = null
                        }
                    )
                    uiState.lists.forEach { list ->
                        DaylineRadioCard(
                            title = list.name,
                            subtitle = if (filter.listFilterId == list.id) "Selected" else "Filter by ${list.name}",
                            selected = filter.listFilterId == list.id,
                            onClick = {
                                onUpdateFilter { it.copy(listFilterId = list.id) }
                                activePicker = null
                            }
                        )
                    }
                }
                "status" -> TaskFilterStatus.entries.forEach { status ->
                    DaylineRadioCard(
                        title = status.label,
                        subtitle = if (filter.statusFilter == status) "Selected" else "Show ${status.label.lowercase()}",
                        selected = filter.statusFilter == status,
                        onClick = {
                            onUpdateFilter { it.copy(statusFilter = status) }
                            activePicker = null
                        }
                    )
                }
            }
        }
    }
}
