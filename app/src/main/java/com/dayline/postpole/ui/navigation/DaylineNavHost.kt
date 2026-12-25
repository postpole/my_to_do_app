package com.dayline.postpole.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dayline.postpole.data.model.ReminderType
import com.dayline.postpole.ui.components.DaylineBottomNavBar
import com.dayline.postpole.ui.components.DaylineTab
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.screens.AllListsScreen
import com.dayline.postpole.ui.screens.AllTasksScreen
import com.dayline.postpole.ui.screens.BackupErrorScreen
import com.dayline.postpole.ui.screens.BackupSuccessScreen
import com.dayline.postpole.ui.screens.CalendarScreen
import com.dayline.postpole.ui.screens.CompletedTasksScreen
import com.dayline.postpole.ui.screens.CreateListScreen
import com.dayline.postpole.ui.screens.CreateTaskScreen
import com.dayline.postpole.ui.screens.CustomRecurrenceScreen
import com.dayline.postpole.ui.screens.DataAndPrivacyScreen
import com.dayline.postpole.ui.screens.PrivacyPolicyScreen
import com.dayline.postpole.ui.screens.DatePickerScreen
import com.dayline.postpole.ui.screens.DeleteAllConfirmationScreen
import com.dayline.postpole.ui.screens.DeleteListConfirmationScreen
import com.dayline.postpole.ui.screens.DeleteTaskConfirmationScreen
import com.dayline.postpole.ui.screens.EditListScreen
import com.dayline.postpole.ui.screens.EditTaskScreen
import com.dayline.postpole.ui.screens.ExportBackupScreen
import com.dayline.postpole.ui.screens.FilterSortScreen
import com.dayline.postpole.ui.screens.HomeScreen
import com.dayline.postpole.ui.screens.ImportBackupScreen
import com.dayline.postpole.ui.screens.ListDetailsScreen
import com.dayline.postpole.ui.screens.NotificationPermissionScreen
import com.dayline.postpole.ui.screens.NotificationsDisabledScreen
import com.dayline.postpole.ui.screens.OnboardingScreen
import com.dayline.postpole.ui.screens.ReminderPickerScreen
import com.dayline.postpole.ui.screens.RepeatPickerScreen
import com.dayline.postpole.ui.screens.SearchScreen
import com.dayline.postpole.ui.screens.SettingsScreen
import com.dayline.postpole.ui.screens.SplashScreen
import com.dayline.postpole.ui.screens.TaskDetailsScreen
import com.dayline.postpole.ui.screens.TimePickerScreen
import com.dayline.postpole.ui.screens.UpcomingTasksScreen
import com.dayline.postpole.ui.viewmodel.DaylineViewModel
import com.dayline.postpole.utils.DateTimeUtils

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TASKS = "tasks"
    const val LISTS = "lists"
    const val CALENDAR = "calendar"
    const val CREATE_TASK = "create_task"
    const val TASK_DETAILS = "task_details/{taskId}"
    const val EDIT_TASK = "edit_task/{taskId}"
    const val DELETE_TASK = "delete_task/{taskId}"
    const val COMPLETED_TASKS = "completed_tasks"
    const val UPCOMING_TASKS = "upcoming_tasks"
    const val SEARCH = "search"
    const val FILTER_SORT = "filter_sort"
    const val CREATE_LIST = "create_list"
    const val LIST_DETAILS = "list_details/{listId}"
    const val EDIT_LIST = "edit_list/{listId}"
    const val DELETE_LIST = "delete_list/{listId}"
    const val DATE_PICKER = "date_picker"
    const val TIME_PICKER = "time_picker/{target}"
    const val REMINDER_PICKER = "reminder_picker"
    const val REPEAT_PICKER = "repeat_picker"
    const val CUSTOM_RECURRENCE = "custom_recurrence"
    const val SETTINGS = "settings"
    const val NOTIFICATION_PERMISSION = "notification_permission"
    const val NOTIFICATIONS_DISABLED = "notifications_disabled"
    const val DATA_PRIVACY = "data_privacy"
    const val PRIVACY_POLICY = "privacy_policy"
    const val EXPORT_BACKUP = "export_backup"
    const val IMPORT_BACKUP = "import_backup"
    const val BACKUP_SUCCESS = "backup_success"
    const val BACKUP_ERROR = "backup_error"
    const val DELETE_ALL = "delete_all"

    fun taskDetails(taskId: String) = "task_details/$taskId"
    fun editTask(taskId: String) = "edit_task/$taskId"
    fun deleteTask(taskId: String) = "delete_task/$taskId"
    fun listDetails(listId: String) = "list_details/$listId"
    fun editList(listId: String) = "edit_list/$listId"
    fun deleteList(listId: String) = "delete_list/$listId"
    fun timePicker(target: String) = "time_picker/$target"
}

@Composable
fun DaylineNavHost(
    viewModel: DaylineViewModel,
    initialTaskIdFromNotification: String? = null,
    startDestination: String = Routes.SPLASH,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reducedMotion = uiState.settings.reducedMotion
    val slideDuration = if (reducedMotion) 0 else 300
    val modalExitDuration = if (reducedMotion) 0 else 260

    val tabOrder = mapOf(
        Routes.HOME to 0,
        Routes.TASKS to 1,
        Routes.LISTS to 2,
        Routes.CALENDAR to 3
    )

    val modalRoutes = setOf(
        Routes.CREATE_TASK,
        Routes.CREATE_LIST,
        Routes.DATE_PICKER,
        Routes.TIME_PICKER,
        Routes.REMINDER_PICKER,
        Routes.REPEAT_PICKER,
        Routes.CUSTOM_RECURRENCE,
        Routes.DELETE_TASK,
        Routes.DELETE_LIST,
        Routes.DELETE_ALL
    )

    fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
        initialState.destination.route in tabOrder && targetState.destination.route in tabOrder

    fun AnimatedContentTransitionScope<NavBackStackEntry>.isTargetModal(): Boolean =
        targetState.destination.route in modalRoutes

    fun AnimatedContentTransitionScope<NavBackStackEntry>.isInitialModal(): Boolean =
        initialState.destination.route in modalRoutes

    fun modalEnter(): EnterTransition = if (reducedMotion) {
        fadeIn(tween(0))
    } else {
        slideInVertically(
            animationSpec = spring(
                dampingRatio = 0.86f,
                stiffness = Spring.StiffnessMediumLow
            ),
            initialOffsetY = { it }
        ) + fadeIn(tween(200))
    }

    fun modalExit(): ExitTransition = if (reducedMotion) {
        fadeOut(tween(0))
    } else {
        slideOutVertically(
            animationSpec = tween(modalExitDuration, easing = FastOutSlowInEasing),
            targetOffsetY = { it }
        ) + fadeOut(tween(200))
    }

    LaunchedEffect(initialTaskIdFromNotification, uiState.isLoaded) {
        if (!initialTaskIdFromNotification.isNullOrBlank() && uiState.isLoaded) {
            navController.navigate(Routes.HOME) {
                popUpTo(0) { inclusive = true }
            }
            navController.navigate(Routes.taskDetails(initialTaskIdFromNotification))
        }
    }

    fun navigateToTab(tab: DaylineTab) {
        val route = when (tab) {
            DaylineTab.TODAY -> Routes.HOME
            DaylineTab.TASKS -> Routes.TASKS
            DaylineTab.LISTS -> Routes.LISTS
            DaylineTab.CALENDAR -> Routes.CALENDAR
        }
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentTab: DaylineTab? = when (currentRoute) {
        Routes.HOME -> DaylineTab.TODAY
        Routes.TASKS -> DaylineTab.TASKS
        Routes.LISTS -> DaylineTab.LISTS
        Routes.CALENDAR -> DaylineTab.CALENDAR
        else -> null
    }
    var lastSelectedTab by remember { mutableStateOf(DaylineTab.TODAY) }
    if (currentTab != null) {
        lastSelectedTab = currentTab
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DaylineTheme.colors.bg)
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
        enterTransition = {
            when {
                reducedMotion -> fadeIn(tween(0))
                isTargetModal() -> modalEnter()
                isTabSwitch() -> {
                    val fromIdx = tabOrder[initialState.destination.route] ?: 0
                    val toIdx = tabOrder[targetState.destination.route] ?: 0
                    val dir = if (toIdx >= fromIdx) 1 else -1
                    slideInHorizontally(
                        animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                        initialOffsetX = { dir * it }
                    ) + fadeIn(tween(slideDuration))
                }
                else -> slideInHorizontally(
                    animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                    initialOffsetX = { it }
                ) + fadeIn(tween(slideDuration))
            }
        },
        exitTransition = {
            when {
                reducedMotion -> fadeOut(tween(0))
                isTargetModal() -> fadeOut(tween(220), targetAlpha = 0.75f)
                isTabSwitch() -> {
                    val fromIdx = tabOrder[initialState.destination.route] ?: 0
                    val toIdx = tabOrder[targetState.destination.route] ?: 0
                    val dir = if (toIdx >= fromIdx) -1 else 1
                    slideOutHorizontally(
                        animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                        targetOffsetX = { dir * (it / 3) }
                    ) + fadeOut(tween(slideDuration))
                }
                else -> slideOutHorizontally(
                    animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                    targetOffsetX = { -it / 4 }
                ) + fadeOut(tween(slideDuration))
            }
        },
        popEnterTransition = {
            when {
                reducedMotion -> fadeIn(tween(0))
                isInitialModal() -> fadeIn(tween(220), initialAlpha = 0.75f)
                isTabSwitch() -> {
                    val fromIdx = tabOrder[initialState.destination.route] ?: 0
                    val toIdx = tabOrder[targetState.destination.route] ?: 0
                    val dir = if (toIdx >= fromIdx) 1 else -1
                    slideInHorizontally(
                        animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                        initialOffsetX = { dir * it }
                    ) + fadeIn(tween(slideDuration))
                }
                else -> slideInHorizontally(
                    animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                    initialOffsetX = { -it / 4 }
                ) + fadeIn(tween(slideDuration))
            }
        },
        popExitTransition = {
            when {
                reducedMotion -> fadeOut(tween(0))
                isInitialModal() -> modalExit()
                isTabSwitch() -> {
                    val fromIdx = tabOrder[initialState.destination.route] ?: 0
                    val toIdx = tabOrder[targetState.destination.route] ?: 0
                    val dir = if (toIdx >= fromIdx) -1 else 1
                    slideOutHorizontally(
                        animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                        targetOffsetX = { dir * (it / 3) }
                    ) + fadeOut(tween(slideDuration))
                }
                else -> slideOutHorizontally(
                    animationSpec = tween(slideDuration, easing = FastOutSlowInEasing),
                    targetOffsetX = { it }
                ) + fadeOut(tween(slideDuration))
            }
        }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                reducedMotion = uiState.settings.reducedMotion,
                onFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                uiState = uiState,
                onSelectDate = viewModel::selectHomeDate,
                onToggleTask = viewModel::toggleTaskCompletion,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) },
                onCreateTask = {
                    viewModel.startNewTaskDraft(preselectedDate = uiState.selectedHomeDate)
                    navController.navigate(Routes.CREATE_TASK)
                },
                onViewAllTasks = { navigateToTab(DaylineTab.TASKS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onSelectTab = ::navigateToTab,
                onUndo = viewModel::performUndo,
                onDismissStorageError = viewModel::dismissStorageError
            )
        }

        composable(Routes.TASKS) {
            AllTasksScreen(
                uiState = uiState,
                onSelectQuickFilter = viewModel::setQuickFilter,
                onToggleTask = viewModel::toggleTaskCompletion,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) },
                onToggleSelectTask = viewModel::toggleTaskSelection,
                onClearSelection = viewModel::clearTaskSelection,
                onBulkComplete = viewModel::bulkCompleteSelected,
                onBulkDelete = viewModel::bulkDeleteSelected,
                onBulkMoveToList = viewModel::bulkMoveSelectedToList,
                onCreateTask = {
                    viewModel.startNewTaskDraft()
                    navController.navigate(Routes.CREATE_TASK)
                },
                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                onOpenFilterSort = { navController.navigate(Routes.FILTER_SORT) },
                onOpenUpcoming = { navController.navigate(Routes.UPCOMING_TASKS) },
                onOpenCompleted = { navController.navigate(Routes.COMPLETED_TASKS) },
                onSelectTab = ::navigateToTab,
                onUndo = viewModel::performUndo
            )
        }

        composable(Routes.LISTS) {
            AllListsScreen(
                uiState = uiState,
                onOpenList = { navController.navigate(Routes.listDetails(it)) },
                onCreateList = { navController.navigate(Routes.CREATE_LIST) },
                onSelectTab = ::navigateToTab
            )
        }

        composable(Routes.CALENDAR) {
            CalendarScreen(
                uiState = uiState,
                onSelectDate = viewModel::selectCalendarDate,
                onPreviousMonth = viewModel::previousCalendarMonth,
                onNextMonth = viewModel::nextCalendarMonth,
                onJumpToday = viewModel::jumpCalendarToToday,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) },
                onCreateTaskForDate = { date ->
                    viewModel.startNewTaskDraft(preselectedDate = date)
                    navController.navigate(Routes.CREATE_TASK)
                },
                onSelectTab = ::navigateToTab
            )
        }

        composable(route = Routes.CREATE_TASK) {
            CreateTaskScreen(
                uiState = uiState,
                onUpdateDraft = viewModel::updateDraft,
                onPickDate = { navController.navigate(Routes.DATE_PICKER) },
                onPickReminder = { navController.navigate(Routes.REMINDER_PICKER) },
                onPickRepeat = { navController.navigate(Routes.REPEAT_PICKER) },
                onSave = {
                    viewModel.saveDraft {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TASK_DETAILS,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            val task = uiState.tasks.find { it.id == taskId }
            TaskDetailsScreen(
                task = task,
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onEdit = { t ->
                    viewModel.startEditTaskDraft(t)
                    navController.navigate(Routes.editTask(t.id))
                },
                onDelete = { id -> navController.navigate(Routes.deleteTask(id)) },
                onDuplicate = { id ->
                    viewModel.duplicateTask(id)
                    navController.popBackStack()
                },
                onArchive = viewModel::archiveTask,
                onToggleComplete = viewModel::toggleTaskCompletion,
                onAddSubtask = viewModel::addSubtask,
                onToggleSubtask = viewModel::toggleSubtask,
                onDeleteSubtask = viewModel::deleteSubtask,
                onMoveSubtaskUp = viewModel::moveSubtaskUp
            )
        }

        composable(
            route = Routes.EDIT_TASK,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) {
            EditTaskScreen(
                uiState = uiState,
                onUpdateDraft = viewModel::updateDraft,
                onPickDate = { navController.navigate(Routes.DATE_PICKER) },
                onPickReminder = { navController.navigate(Routes.REMINDER_PICKER) },
                onPickRepeat = { navController.navigate(Routes.REPEAT_PICKER) },
                onSave = {
                    viewModel.saveDraft {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DELETE_TASK,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            val task = uiState.tasks.find { it.id == taskId }
            DeleteTaskConfirmationScreen(
                task = task,
                uiState = uiState,
                onConfirmDelete = { id ->
                    viewModel.deleteTask(id, allowUndo = true)
                    navController.popBackStack(Routes.TASK_DETAILS, inclusive = true)
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Routes.COMPLETED_TASKS) {
            CompletedTasksScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onRestoreTask = viewModel::restoreTask,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) },
                onClearCompleted = viewModel::clearCompletedTasks
            )
        }

        composable(Routes.UPCOMING_TASKS) {
            UpcomingTasksScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onToggleTask = viewModel::toggleTaskCompletion,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                uiState = uiState,
                onQueryChange = viewModel::setSearchQuery,
                onClearSearch = viewModel::clearSearch,
                onToggleTask = viewModel::toggleTaskCompletion,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FILTER_SORT) {
            FilterSortScreen(
                uiState = uiState,
                onUpdateFilter = viewModel::updateFilterSort,
                onApply = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CREATE_LIST) {
            CreateListScreen(
                onCreate = { name, color ->
                    viewModel.createList(name, color) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.LIST_DETAILS,
            arguments = listOf(navArgument("listId") { type = NavType.StringType })
        ) { backStackEntry ->
            val listId = backStackEntry.arguments?.getString("listId")
            val list = uiState.lists.find { it.id == listId }
            ListDetailsScreen(
                list = list,
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onEditList = { navController.navigate(Routes.editList(it)) },
                onDeleteList = { navController.navigate(Routes.deleteList(it)) },
                onToggleTask = viewModel::toggleTaskCompletion,
                onOpenTask = { navController.navigate(Routes.taskDetails(it)) },
                onAddTaskToList = { id ->
                    viewModel.startNewTaskDraft(preselectedListId = id)
                    navController.navigate(Routes.CREATE_TASK)
                }
            )
        }

        composable(
            route = Routes.EDIT_LIST,
            arguments = listOf(navArgument("listId") { type = NavType.StringType })
        ) { backStackEntry ->
            val listId = backStackEntry.arguments?.getString("listId")
            val list = uiState.lists.find { it.id == listId }
            EditListScreen(
                list = list,
                onSave = { id, name, color ->
                    viewModel.updateList(id, name, color)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DELETE_LIST,
            arguments = listOf(navArgument("listId") { type = NavType.StringType })
        ) { backStackEntry ->
            val listId = backStackEntry.arguments?.getString("listId")
            val list = uiState.lists.find { it.id == listId }
            DeleteListConfirmationScreen(
                list = list,
                uiState = uiState,
                onConfirmDelete = { id, deleteTasks ->
                    viewModel.deleteList(id, deleteTasks)
                    navController.popBackStack(Routes.LISTS, inclusive = false)
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Routes.DATE_PICKER) {
            val backLabel = if (uiState.draft.editingTaskId == null) "New task" else "Edit task"
            DatePickerScreen(
                uiState = uiState,
                backLabel = backLabel,
                onOpenTimePicker = { navController.navigate(Routes.timePicker("due")) },
                onConfirmDate = { date ->
                    viewModel.updateDraft { it.copy(dueDateIso = date.toString()) }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TIME_PICKER,
            arguments = listOf(navArgument("target") { type = NavType.StringType })
        ) { backStackEntry ->
            val target = backStackEntry.arguments?.getString("target") ?: "due"
            val initialMin = if (target == "reminder") {
                uiState.draft.reminder.customTimeMinutes ?: uiState.draft.dueTimeMinutes
            } else {
                uiState.draft.dueTimeMinutes
            }
            TimePickerScreen(
                initialTimeMinutes = initialMin,
                backLabel = if (target == "reminder") "Reminder" else "Pick date",
                onConfirmTime = { minutes ->
                    if (target == "reminder") {
                        viewModel.updateDraft {
                            it.copy(reminder = it.reminder.copy(type = ReminderType.CUSTOM, customTimeMinutes = minutes))
                        }
                    } else {
                        viewModel.updateDraft { it.copy(dueTimeMinutes = minutes) }
                    }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REMINDER_PICKER) {
            val backLabel = if (uiState.draft.editingTaskId == null) "New task" else "Edit task"
            ReminderPickerScreen(
                currentReminder = uiState.draft.reminder,
                backLabel = backLabel,
                onOpenCustomTime = { navController.navigate(Routes.timePicker("reminder")) },
                onSave = { reminder ->
                    viewModel.updateDraft { it.copy(reminder = reminder) }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REPEAT_PICKER) {
            val backLabel = if (uiState.draft.editingTaskId == null) "New task" else "Edit task"
            RepeatPickerScreen(
                currentRule = uiState.draft.recurrence,
                backLabel = backLabel,
                onOpenCustom = { navController.navigate(Routes.CUSTOM_RECURRENCE) },
                onSave = { rule ->
                    viewModel.updateDraft { it.copy(recurrence = rule) }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CUSTOM_RECURRENCE) {
            val anchor = DateTimeUtils.parseDate(uiState.draft.dueDateIso) ?: DateTimeUtils.today()
            CustomRecurrenceScreen(
                currentRule = uiState.draft.recurrence,
                anchorDate = anchor,
                onSave = { rule ->
                    viewModel.updateDraft { it.copy(recurrence = rule) }
                    navController.popBackStack(Routes.REPEAT_PICKER, inclusive = true)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATION_PERMISSION) },
                onOpenDataPrivacy = { navController.navigate(Routes.DATA_PRIVACY) },
                onOpenWelcomeTour = { navController.navigate(Routes.ONBOARDING) },
                onSelectFirstDay = viewModel::setFirstDayOfWeek,
                onSelectTheme = viewModel::setThemeMode,
                onSelectDefaultSort = viewModel::setDefaultSort,
                onSelectDefaultReminder = viewModel::setDefaultReminder,
                onToggle24Hour = viewModel::setUse24HourTime,
                onToggleReducedMotion = viewModel::setReducedMotion,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.NOTIFICATION_PERMISSION) {
            NotificationPermissionScreen(
                onEnabled = {
                    viewModel.setNotificationsEnabled(true)
                    navController.popBackStack()
                },
                onNotNow = {
                    viewModel.setNotificationsEnabled(false)
                    navController.navigate(Routes.NOTIFICATIONS_DISABLED)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.NOTIFICATIONS_DISABLED) {
            NotificationsDisabledScreen(
                onBack = { navController.popBackStack(Routes.SETTINGS, inclusive = false) }
            )
        }

        composable(Routes.DATA_PRIVACY) {
            DataAndPrivacyScreen(
                completedCount = uiState.completedTasks.size,
                onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY_POLICY) },
                onExport = { navController.navigate(Routes.EXPORT_BACKUP) },
                onImport = { navController.navigate(Routes.IMPORT_BACKUP) },
                onClearCompleted = viewModel::clearCompletedTasks,
                onDeleteAll = { navController.navigate(Routes.DELETE_ALL) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PRIVACY_POLICY) {
            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.EXPORT_BACKUP) {
            ExportBackupScreen(
                buildExportJson = viewModel::buildExportJson,
                onSuccess = { msg ->
                    viewModel.setBackupSuccess(msg)
                    navController.navigate(Routes.BACKUP_SUCCESS)
                },
                onError = { err ->
                    viewModel.setBackupError(err)
                    navController.navigate(Routes.BACKUP_ERROR)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.IMPORT_BACKUP) {
            ImportBackupScreen(
                uiState = uiState,
                onInspectJson = { name, raw -> viewModel.inspectImportJson(name, raw).isValid },
                onSelectMode = viewModel::setImportMode,
                onConfirmImport = {
                    viewModel.confirmImport(
                        onSuccess = { navController.navigate(Routes.BACKUP_SUCCESS) },
                        onError = { navController.navigate(Routes.BACKUP_ERROR) }
                    )
                },
                onInvalidFile = { navController.navigate(Routes.BACKUP_ERROR) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BACKUP_SUCCESS) {
            BackupSuccessScreen(
                message = uiState.backup.lastSuccessMessage,
                onDone = { navController.popBackStack(Routes.DATA_PRIVACY, inclusive = false) }
            )
        }

        composable(Routes.BACKUP_ERROR) {
            BackupErrorScreen(
                errorMessage = uiState.backup.lastErrorMessage,
                onChooseAnother = { navController.popBackStack(Routes.IMPORT_BACKUP, inclusive = false) },
                onCancel = { navController.popBackStack(Routes.DATA_PRIVACY, inclusive = false) }
            )
        }

        composable(Routes.DELETE_ALL) {
            DeleteAllConfirmationScreen(
                onConfirmErase = {
                    viewModel.eraseAllData()
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
        }

        // Persistent stationary floating navigation bar across the 4 main tabs
        AnimatedVisibility(
            visible = currentTab != null,
            enter = slideInVertically(
                animationSpec = tween(if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing),
                initialOffsetY = { it }
            ) + fadeIn(tween(if (reducedMotion) 0 else 180)),
            exit = slideOutVertically(
                animationSpec = tween(if (reducedMotion) 0 else 200, easing = FastOutSlowInEasing),
                targetOffsetY = { it }
            ) + fadeOut(tween(if (reducedMotion) 0 else 160)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 18.dp)
        ) {
            DaylineBottomNavBar(
                selectedTab = currentTab ?: lastSelectedTab,
                onTabSelected = ::navigateToTab,
                reducedMotion = reducedMotion
            )
        }
    }
}
