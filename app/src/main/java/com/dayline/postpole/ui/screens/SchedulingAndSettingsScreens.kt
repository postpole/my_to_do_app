package com.dayline.postpole.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayline.postpole.BuildConfig
import com.dayline.postpole.data.model.AppThemeMode
import com.dayline.postpole.data.model.CustomRecurrenceUnit
import com.dayline.postpole.data.model.FirstDayOfWeek
import com.dayline.postpole.data.model.ImportMode
import com.dayline.postpole.data.model.RecurrenceFrequency
import com.dayline.postpole.data.model.RecurrenceRule
import com.dayline.postpole.data.model.ReminderType
import com.dayline.postpole.data.model.TaskReminder
import com.dayline.postpole.data.model.TaskSortOption
import com.dayline.postpole.ui.components.DaylineBottomModalSheet
import com.dayline.postpole.ui.components.DaylineButtonStyle
import com.dayline.postpole.ui.components.DaylineOptionRow
import com.dayline.postpole.ui.components.DaylinePrimaryButton
import com.dayline.postpole.ui.components.DaylineRadioCard
import com.dayline.postpole.ui.components.DaylineScreenTitleBlock
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import com.dayline.postpole.ui.viewmodel.DaylineUiState
import com.dayline.postpole.utils.DateTimeUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * Figma 16 / Calendar - Date Picker (node 14:749)
 */
@Composable
fun DatePickerScreen(
    uiState: DaylineUiState,
    backLabel: String,
    onOpenTimePicker: () -> Unit,
    onConfirmDate: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val initialDate = DateTimeUtils.parseDate(uiState.draft.dueDateIso) ?: DateTimeUtils.today()
    var selectedDate by remember { mutableStateOf(initialDate) }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(initialDate)) }
    val monthCells = remember(displayedMonth, uiState.settings.firstDayOfWeek) {
        DateTimeUtils.monthGridCells(displayedMonth, uiState.settings.firstDayOfWeek)
    }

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
                .padding(top = 12.dp, bottom = 104.dp)
        ) {
            DaylineScreenTitleBlock(
                backLabel = backLabel,
                onBack = onBack,
                title = "Pick a date.",
                subtitle = DateTimeUtils.formatMonthYear(displayedMonth),
                trailing = {
                    Row {
                        IconButton(onClick = { displayedMonth = displayedMonth.minusMonths(1) }) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month", tint = colors.ink)
                        }
                        IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(1) }) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month", tint = colors.ink)
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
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
                Spacer(modifier = Modifier.height(4.dp))
                monthCells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { cell ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (cell != null) {
                                    val isSelected = cell == selectedDate
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) colors.lime else Color.Transparent)
                                            .clickable { selectedDate = cell },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cell.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (isSelected) colors.inkDark else colors.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            DaylineOptionRow(
                title = DateTimeUtils.formatTime(uiState.draft.dueTimeMinutes, uiState.settings.use24HourTime) ?: "Anytime",
                subtitle = "Optional time",
                onClick = onOpenTimePicker
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Confirm date",
                onClick = { onConfirmDate(selectedDate) },
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 27 / Scheduling - Time Picker (node 19:160)
 */
@Composable
fun TimePickerScreen(
    initialTimeMinutes: Int?,
    backLabel: String,
    onConfirmTime: (Int) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val initialTotal = initialTimeMinutes ?: (10 * 60 + 30)
    var hour24 by remember { mutableIntStateOf((initialTotal / 60).coerceIn(0, 23)) }
    var minute by remember { mutableIntStateOf((initialTotal % 60).coerceIn(0, 59)) }

    val isPm = hour24 >= 12
    val displayHour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }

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
                .padding(horizontal = 26.dp)
                .padding(top = 12.dp, bottom = 104.dp)
        ) {
            DaylineScreenTitleBlock(
                backLabel = backLabel,
                onBack = onBack,
                title = "Pick a time.",
                subtitle = "Set a time for your task or reminder."
            )
            Spacer(modifier = Modifier.height(36.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${displayHour12.toString().padStart(2, '0')} : ${minute.toString().padStart(2, '0')}",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 60.sp,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    Text(
                        text = "AM",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = if (!isPm) colors.lime else colors.mut,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { if (isPm) hour24 -= 12 }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Text(
                        text = "PM",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = if (isPm) colors.lime else colors.mut,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { if (!isPm) hour24 += 12 }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Hours", style = MaterialTheme.typography.bodyMedium, color = colors.mut)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { hour24 = (hour24 + 23) % 24 },
                            modifier = Modifier.clip(CircleShape).background(colors.surface)
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease hour", tint = colors.ink)
                        }
                        IconButton(
                            onClick = { hour24 = (hour24 + 1) % 24 },
                            modifier = Modifier.clip(CircleShape).background(colors.surface)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase hour", tint = colors.ink)
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Minutes", style = MaterialTheme.typography.bodyMedium, color = colors.mut)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { minute = (minute + 55) % 60 },
                            modifier = Modifier.clip(CircleShape).background(colors.surface)
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease minutes", tint = colors.ink)
                        }
                        IconButton(
                            onClick = { minute = (minute + 5) % 60 },
                            modifier = Modifier.clip(CircleShape).background(colors.surface)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase minutes", tint = colors.ink)
                        }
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
                text = "Confirm time",
                onClick = { onConfirmTime(hour24 * 60 + minute) },
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 17 / Scheduling - Reminder (node 14:801)
 */
@Composable
fun ReminderPickerScreen(
    currentReminder: TaskReminder,
    backLabel: String,
    onOpenCustomTime: () -> Unit,
    onSave: (TaskReminder) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    var selectedType by remember { mutableStateOf(currentReminder.type) }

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
                backLabel = backLabel,
                onBack = onBack,
                title = "A little nudge.",
                subtitle = "Reminders are stored on this device."
            )
            Spacer(modifier = Modifier.height(10.dp))

            val options = listOf(
                ReminderType.AT_DUE_TIME,
                ReminderType.TEN_MINUTES_BEFORE,
                ReminderType.ONE_HOUR_BEFORE,
                ReminderType.ONE_DAY_BEFORE,
                ReminderType.CUSTOM,
                ReminderType.NONE
            )
            options.forEach { type ->
                val isSelected = selectedType == type
                DaylineOptionRow(
                    title = type.label,
                    subtitle = if (isSelected) "Selected" else "Tap to select",
                    highlighted = isSelected,
                    onClick = {
                        selectedType = type
                        if (type == ReminderType.CUSTOM) {
                            onOpenCustomTime()
                        }
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Save reminder",
                onClick = { onSave(currentReminder.copy(type = selectedType)) },
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 18 / Scheduling - Repeat Task (node 14:829)
 */
@Composable
fun RepeatPickerScreen(
    currentRule: RecurrenceRule,
    backLabel: String,
    onOpenCustom: () -> Unit,
    onSave: (RecurrenceRule) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    var selectedFreq by remember { mutableStateOf(currentRule.frequency) }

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
                backLabel = backLabel,
                onBack = onBack,
                title = "Make it a habit.",
                subtitle = "Set a recurring schedule."
            )
            Spacer(modifier = Modifier.height(10.dp))

            val options = listOf(
                RecurrenceFrequency.NONE,
                RecurrenceFrequency.DAILY,
                RecurrenceFrequency.WEEKLY,
                RecurrenceFrequency.MONTHLY,
                RecurrenceFrequency.YEARLY,
                RecurrenceFrequency.WEEKDAYS,
                RecurrenceFrequency.CUSTOM
            )
            options.forEach { freq ->
                val isSelected = selectedFreq == freq
                DaylineOptionRow(
                    title = freq.label,
                    subtitle = if (isSelected) "Selected" else "Tap to select",
                    highlighted = isSelected,
                    onClick = {
                        selectedFreq = freq
                        if (freq == RecurrenceFrequency.CUSTOM) onOpenCustom()
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Save repeat",
                onClick = { onSave(currentRule.copy(frequency = selectedFreq)) },
                style = DaylineButtonStyle.LIME
            )
        }
    }
}

/**
 * Figma 34 / Scheduling - Custom Recurrence (node 19:256)
 */
@Composable
fun CustomRecurrenceScreen(
    currentRule: RecurrenceRule,
    anchorDate: LocalDate,
    onSave: (RecurrenceRule) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    var interval by remember { mutableIntStateOf(currentRule.interval.coerceAtLeast(1)) }
    var unit by remember { mutableStateOf(currentRule.unit) }
    var selectedDays by remember {
        mutableStateOf(
            currentRule.daysOfWeek.ifEmpty { setOf(DayOfWeek.MONDAY.value, DayOfWeek.WEDNESDAY.value, DayOfWeek.FRIDAY.value) }
        )
    }
    var endDateIso by remember { mutableStateOf(currentRule.endDateIso) }
    var showIntervalDialog by remember { mutableStateOf(false) }
    var showEndDialog by remember { mutableStateOf(false) }

    val previewRule = RecurrenceRule(
        frequency = RecurrenceFrequency.CUSTOM,
        interval = interval,
        unit = unit,
        daysOfWeek = if (unit == CustomRecurrenceUnit.WEEKS) selectedDays else emptySet(),
        endDateIso = endDateIso
    )
    val nextDate = DateTimeUtils.computeNextOccurrence(anchorDate, previewRule)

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DaylineScreenTitleBlock(
                backLabel = "Repeat task",
                onBack = onBack,
                title = "Repeat your way.",
                subtitle = "Build a schedule that works for you."
            )
            Spacer(modifier = Modifier.height(6.dp))

            DaylineOptionRow(
                title = previewRule.summaryLabel(),
                subtitle = "Frequency and interval",
                onClick = { showIntervalDialog = true }
            )

            if (unit == CustomRecurrenceUnit.WEEKS) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Repeat on",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val dows = listOf(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
                    )
                    dows.forEach { dow ->
                        val isSelected = dow.value in selectedDays
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) colors.lime else colors.surface)
                                .clickable(role = Role.Checkbox) {
                                    selectedDays = if (isSelected && selectedDays.size > 1) {
                                        selectedDays - dow.value
                                    } else {
                                        selectedDays + dow.value
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DateTimeUtils.dayInitial(dow),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) colors.inkDark else colors.ink
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            DaylineOptionRow(
                title = endDateIso?.let { DateTimeUtils.formatFullDate(LocalDate.parse(it)) } ?: "Never",
                subtitle = "End condition",
                onClick = { showEndDialog = true }
            )
            DaylineOptionRow(
                title = nextDate?.let { "Next: ${DateTimeUtils.formatFullDate(it)}" } ?: "No upcoming occurrences",
                subtitle = "Schedule preview",
                showChevron = false
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 26.dp, vertical = 22.dp)
        ) {
            DaylinePrimaryButton(
                text = "Save repeat",
                onClick = { onSave(previewRule) },
                style = DaylineButtonStyle.LIME
            )
        }
    }

    if (showIntervalDialog) {
        AlertDialog(
            onDismissRequest = { showIntervalDialog = false },
            containerColor = colors.surface,
            title = { Text("Frequency & interval", color = colors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Every", color = colors.mut)
                        IconButton(onClick = { if (interval > 1) interval-- }) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Decrease interval", tint = colors.ink)
                        }
                        Text("$interval", color = colors.lime, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { if (interval < 30) interval++ }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Increase interval", tint = colors.ink)
                        }
                    }
                    CustomRecurrenceUnit.entries.forEach { u ->
                        TextButton(onClick = { unit = u }) {
                            Text(
                                text = u.plural.replaceFirstChar { it.uppercase() },
                                color = if (unit == u) colors.lime else colors.ink
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalDialog = false }) {
                    Text("Done", color = colors.lime)
                }
            }
        )
    }

    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            containerColor = colors.surface,
            title = { Text("End condition", color = colors.ink) },
            text = {
                Column {
                    TextButton(onClick = { endDateIso = null; showEndDialog = false }) {
                        Text("Never", color = if (endDateIso == null) colors.lime else colors.ink)
                    }
                    TextButton(onClick = { endDateIso = anchorDate.plusMonths(1).toString(); showEndDialog = false }) {
                        Text("In 1 month", color = colors.ink)
                    }
                    TextButton(onClick = { endDateIso = anchorDate.plusMonths(3).toString(); showEndDialog = false }) {
                        Text("In 3 months", color = colors.ink)
                    }
                    TextButton(onClick = { endDateIso = anchorDate.plusYears(1).toString(); showEndDialog = false }) {
                        Text("In 1 year", color = colors.ink)
                    }
                }
            },
            confirmButton = {}
        )
    }
}

/**
 * Figma 19 / Settings - Overview (node 14:857)
 */
@Composable
fun SettingsScreen(
    uiState: DaylineUiState,
    onOpenNotifications: () -> Unit,
    onOpenDataPrivacy: () -> Unit,
    onOpenWelcomeTour: () -> Unit,
    onSelectFirstDay: (FirstDayOfWeek) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectDefaultSort: (TaskSortOption) -> Unit,
    onSelectDefaultReminder: (ReminderType) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val settings = uiState.settings
    var activeDialog by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Dayline",
            onBack = onBack,
            title = "Your space.",
            subtitle = "Private. Simple. Always yours."
        )
        Spacer(modifier = Modifier.height(10.dp))

        DaylineOptionRow(
            title = "Notifications",
            subtitle = if (settings.notificationsEnabled) "Manage local reminders" else "Reminders disabled",
            onClick = onOpenNotifications
        )
        DaylineOptionRow(
            title = "Start of week",
            subtitle = settings.firstDayOfWeek.label,
            onClick = { activeDialog = "week" }
        )
        DaylineOptionRow(
            title = "Appearance",
            subtitle = settings.themeMode.label,
            onClick = { activeDialog = "theme" }
        )
        DaylineOptionRow(
            title = "Default sorting",
            subtitle = settings.defaultSort.label,
            onClick = { activeDialog = "sort" }
        )
        DaylineOptionRow(
            title = "Default reminder",
            subtitle = settings.defaultReminder.label,
            onClick = { activeDialog = "reminder" }
        )
        DaylineOptionRow(
            title = "Time format",
            subtitle = if (settings.use24HourTime) "24-hour clock" else "12-hour clock",
            onClick = { onToggle24Hour(!settings.use24HourTime) }
        )
        DaylineOptionRow(
            title = "Reduced motion",
            subtitle = if (settings.reducedMotion) "On" else "Off",
            onClick = { onToggleReducedMotion(!settings.reducedMotion) }
        )
        DaylineOptionRow(
            title = "Data and privacy",
            subtitle = "Stored on this device",
            onClick = onOpenDataPrivacy
        )
        DaylineOptionRow(
            title = "About Dayline",
            subtitle = "Version ${BuildConfig.VERSION_NAME}",
            onClick = { activeDialog = "about" }
        )
        Spacer(modifier = Modifier.height(16.dp))
    }

    DaylineBottomModalSheet(
        visible = activeDialog != null,
        title = when (activeDialog) {
            "week" -> "Start of week"
            "theme" -> "Appearance"
            "sort" -> "Default sorting"
            "reminder" -> "Default reminder"
            "about" -> "Dayline"
            else -> ""
        },
        onDismiss = { activeDialog = null },
        reducedMotion = settings.reducedMotion
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (activeDialog) {
                "week" -> FirstDayOfWeek.entries.forEach { d ->
                    DaylineRadioCard(
                        title = d.label,
                        subtitle = if (settings.firstDayOfWeek == d) "Selected" else "Start calendar on ${d.label}",
                        selected = settings.firstDayOfWeek == d,
                        onClick = { onSelectFirstDay(d); activeDialog = null }
                    )
                }
                "theme" -> AppThemeMode.entries.forEach { mode ->
                    DaylineRadioCard(
                        title = mode.label,
                        subtitle = if (settings.themeMode == mode) "Selected" else "Switch appearance",
                        selected = settings.themeMode == mode,
                        onClick = { onSelectTheme(mode); activeDialog = null }
                    )
                }
                "sort" -> TaskSortOption.entries.forEach { sort ->
                    DaylineRadioCard(
                        title = sort.label,
                        subtitle = if (settings.defaultSort == sort) "Selected" else "Sort tasks by ${sort.label.lowercase()}",
                        selected = settings.defaultSort == sort,
                        onClick = { onSelectDefaultSort(sort); activeDialog = null }
                    )
                }
                "reminder" -> ReminderType.entries.filter { it != ReminderType.CUSTOM }.forEach { rem ->
                    DaylineRadioCard(
                        title = rem.label,
                        subtitle = if (settings.defaultReminder == rem) "Selected" else "Default for new tasks",
                        selected = settings.defaultReminder == rem,
                        onClick = { onSelectDefaultReminder(rem); activeDialog = null }
                    )
                }
                "about" -> {
                    Text(
                        "Version ${BuildConfig.VERSION_NAME}\n\nOffline by design. All tasks, lists, and reminders stay privately on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mut
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DaylinePrimaryButton(
                        text = "View welcome screen",
                        onClick = { activeDialog = null; onOpenWelcomeTour() },
                        style = DaylineButtonStyle.LIME
                    )
                    DaylinePrimaryButton(
                        text = "Close",
                        onClick = { activeDialog = null },
                        style = DaylineButtonStyle.SURFACE
                    )
                }
            }
        }
    }
}

/**
 * Figma 20 / Settings - Notification Permission (node 14:919)
 */
@Composable
fun NotificationPermissionScreen(
    onEnabled: () -> Unit,
    onNotNow: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onEnabled() else onNotNow()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Settings",
            onBack = onBack,
            title = "Stay on track.",
            subtitle = "Get reminders when tasks are due."
        )
        Spacer(modifier = Modifier.height(34.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surface)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Your time, your rules.",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink
            )
            Text(
                text = "Allow notifications to receive local task reminders. You can change this anytime in Settings.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.mut
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(
            text = "Enable reminders",
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onEnabled()
                }
            },
            style = DaylineButtonStyle.LIME
        )
        Spacer(modifier = Modifier.height(12.dp))
        DaylinePrimaryButton(
            text = "Not now",
            onClick = onNotNow,
            style = DaylineButtonStyle.SURFACE
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

/**
 * Figma 33 / Settings - Notifications Disabled (node 19:243)
 */
@Composable
fun NotificationsDisabledScreen(
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Settings",
            onBack = onBack,
            title = "Reminders are off.",
            subtitle = "You can still plan and complete tasks."
        )
        Spacer(modifier = Modifier.height(34.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Notifications disabled",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink
            )
            Text(
                text = "Allow notifications in Android settings to receive task reminders on this device.",
                style = MaterialTheme.typography.titleSmall,
                color = colors.mut
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(
            text = "Open Android settings",
            onClick = {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                runCatching { context.startActivity(intent) }.onFailure {
                    val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    runCatching { context.startActivity(fallback) }
                }
            },
            style = DaylineButtonStyle.LIME
        )
        Spacer(modifier = Modifier.height(12.dp))
        DaylinePrimaryButton(
            text = "Not now",
            onClick = onBack,
            style = DaylineButtonStyle.SURFACE
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

/**
 * Figma 21 / Settings - Data and Privacy (node 14:883)
 */
@Composable
fun DataAndPrivacyScreen(
    completedCount: Int,
    onOpenPrivacyPolicy: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClearCompleted: () -> Unit,
    onDeleteAll: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Settings",
            onBack = onBack,
            title = "Your data.",
            subtitle = "No account. No cloud."
        )
        Spacer(modifier = Modifier.height(10.dp))

        DaylineOptionRow(title = "Privacy policy", subtitle = "How your data stays private", onClick = onOpenPrivacyPolicy)
        DaylineOptionRow(title = "Export tasks", subtitle = "Save a local copy", onClick = onExport)
        DaylineOptionRow(title = "Import tasks", subtitle = "Restore from a file", onClick = onImport)
        DaylineOptionRow(
            title = "Clear completed tasks",
            subtitle = "Remove completed items ($completedCount)",
            onClick = { showClearConfirm = true }
        )
        DaylineOptionRow(
            title = "Delete all data",
            subtitle = "Permanently erase local tasks",
            onClick = onDeleteAll
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = colors.surface,
            title = { Text("Clear completed tasks?", color = colors.ink) },
            text = { Text("Permanently remove all completed tasks?", color = colors.mut) },
            confirmButton = {
                TextButton(onClick = { onClearCompleted(); showClearConfirm = false }) {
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
 * Figma 28 / Data - Export Backup (node 19:172)
 */
@Composable
fun ExportBackupScreen(
    buildExportJson: () -> String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val context = LocalContext.current

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val content = buildExportJson()
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Unable to open destination file.")
        }.onSuccess {
            onSuccess("Backup saved successfully.")
        }.onFailure {
            onError(it.message ?: "Could not save backup file.")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Data and privacy",
            onBack = onBack,
            title = "Export tasks.",
            subtitle = "Keep a copy of your planner."
        )
        Spacer(modifier = Modifier.height(34.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("JSON backup", style = MaterialTheme.typography.headlineSmall, color = colors.ink)
            Text(
                "Includes tasks, lists, subtasks and schedules. Choose a location on your device.",
                style = MaterialTheme.typography.titleSmall,
                color = colors.mut
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        DaylineOptionRow(
            title = "dayline-backup.json",
            subtitle = "Versioned local backup",
            showChevron = false
        )

        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(
            text = "Choose save location",
            onClick = { createDocLauncher.launch("dayline-backup.json") },
            style = DaylineButtonStyle.LIME
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

/**
 * Figma 29 / Data - Import Backup (node 19:186)
 */
@Composable
fun ImportBackupScreen(
    uiState: DaylineUiState,
    onInspectJson: (String, String) -> Boolean,
    onSelectMode: (ImportMode) -> Unit,
    onConfirmImport: () -> Unit,
    onInvalidFile: () -> Unit,
    onBack: () -> Unit
) {
    val colors = DaylineTheme.colors
    val context = LocalContext.current
    val backupState = uiState.backup
    var showReplaceConfirm by remember { mutableStateOf(false) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
        val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "dayline-backup.json"
        if (raw == null || !onInspectJson(fileName, raw)) {
            onInvalidFile()
        }
    }

    val validation = backupState.validation
    val fileSubtitle = if (validation != null && validation.isValid && validation.backupData != null) {
        val tCount = validation.backupData.tasks.size
        val lCount = validation.backupData.lists.size
        "Valid backup · $tCount tasks · $lCount lists"
    } else {
        "Tap to choose a Dayline JSON file"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Data and privacy",
            onBack = onBack,
            title = "Import tasks.",
            subtitle = "Restore from a Dayline JSON file."
        )
        Spacer(modifier = Modifier.height(22.dp))

        DaylineOptionRow(
            title = backupState.selectedFileName ?: "Choose backup file",
            subtitle = fileSubtitle,
            onClick = { openDocLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
        )

        Spacer(modifier = Modifier.height(20.dp))
        DaylineRadioCard(
            title = "Merge with existing data",
            subtitle = "Keep existing tasks and add new ones",
            selected = backupState.importMode == ImportMode.MERGE,
            onClick = { onSelectMode(ImportMode.MERGE) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        DaylineRadioCard(
            title = "Replace existing data",
            subtitle = "Overwrite current planner after confirmation",
            selected = backupState.importMode == ImportMode.REPLACE,
            onClick = { onSelectMode(ImportMode.REPLACE) }
        )

        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(
            text = if (validation?.isValid == true) "Import backup" else "Choose backup file",
            onClick = {
                if (validation?.isValid != true) {
                    openDocLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                } else if (backupState.importMode == ImportMode.REPLACE) {
                    showReplaceConfirm = true
                } else {
                    onConfirmImport()
                }
            },
            style = DaylineButtonStyle.LIME
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    if (showReplaceConfirm) {
        AlertDialog(
            onDismissRequest = { showReplaceConfirm = false },
            containerColor = colors.surface,
            title = { Text("Replace existing data?", color = colors.ink) },
            text = { Text("Your current tasks and lists will be replaced by the backup file.", color = colors.mut) },
            confirmButton = {
                TextButton(onClick = { showReplaceConfirm = false; onConfirmImport() }) {
                    Text("Replace", color = colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReplaceConfirm = false }) {
                    Text("Cancel", color = colors.ink)
                }
            }
        )
    }
}

/**
 * Figma 30 / Data - Backup Success (node 19:203)
 */
@Composable
fun BackupSuccessScreen(
    message: String,
    onDone: () -> Unit
) {
    val colors = DaylineTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Data and privacy",
            onBack = onDone,
            title = "All set.",
            subtitle = "Your backup operation is complete."
        )
        Spacer(modifier = Modifier.weight(0.7f))
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(colors.lime)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✓",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 54.sp,
                color = colors.inkDark
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(text = "Done", onClick = onDone, style = DaylineButtonStyle.LIME)
        Spacer(modifier = Modifier.height(10.dp))
    }
}

/**
 * Figma 31 / Data - Backup Error (node 19:214)
 */
@Composable
fun BackupErrorScreen(
    errorMessage: String,
    onChooseAnother: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = DaylineTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Data and privacy",
            onBack = onCancel,
            title = "Could not import.",
            subtitle = "Your existing tasks are unchanged."
        )
        Spacer(modifier = Modifier.height(34.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Invalid backup file", style = MaterialTheme.typography.headlineSmall, color = colors.ink)
            Text(errorMessage, style = MaterialTheme.typography.titleSmall, color = colors.mut)
        }
        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(text = "Choose another file", onClick = onChooseAnother, style = DaylineButtonStyle.LIME)
        Spacer(modifier = Modifier.height(12.dp))
        DaylinePrimaryButton(text = "Cancel", onClick = onCancel, style = DaylineButtonStyle.SURFACE)
        Spacer(modifier = Modifier.height(10.dp))
    }
}

/**
 * Figma 32 / Data - Delete All Confirmation (node 19:227)
 */
@Composable
fun DeleteAllConfirmationScreen(
    onConfirmErase: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = DaylineTheme.colors
    var understood by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 12.dp)
    ) {
        DaylineScreenTitleBlock(
            backLabel = "Data and privacy",
            onBack = onCancel,
            title = "Erase all data?",
            subtitle = "This cannot be undone."
        )
        Spacer(modifier = Modifier.height(30.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Everything will be removed", style = MaterialTheme.typography.headlineSmall, color = colors.ink)
            Text(
                "All tasks, lists, reminders and local recovery snapshots will be deleted.",
                style = MaterialTheme.typography.titleSmall,
                color = colors.mut
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        DaylineRadioCard(
            title = "I understand",
            subtitle = "Confirm permanent deletion",
            selected = understood,
            onClick = { understood = !understood }
        )

        Spacer(modifier = Modifier.weight(1f))
        DaylinePrimaryButton(
            text = "Erase all data",
            onClick = onConfirmErase,
            enabled = understood,
            style = DaylineButtonStyle.ACCENT
        )
        Spacer(modifier = Modifier.height(12.dp))
        DaylinePrimaryButton(text = "Cancel", onClick = onCancel, style = DaylineButtonStyle.SURFACE)
        Spacer(modifier = Modifier.height(10.dp))
    }
}
