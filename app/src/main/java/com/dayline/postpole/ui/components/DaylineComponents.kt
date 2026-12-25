package com.dayline.postpole.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import com.dayline.postpole.ui.theme.DaylineListPalette
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import com.dayline.postpole.ui.theme.isDarkContentOnColor
import com.dayline.postpole.ui.theme.listColorFromHex

enum class DaylineTab(val label: String) {
    TODAY("Today"),
    TASKS("Tasks"),
    LISTS("Lists"),
    CALENDAR("Calendar")
}

@Composable
fun DaylineBackLink(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "‹  $label",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.mut
        )
    }
}

@Composable
fun DaylineScreenTitleBlock(
    eyebrow: String? = null,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    largeTitle: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (backLabel != null && onBack != null) {
                DaylineBackLink(label = backLabel, onClick = onBack)
            } else if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = colors.mut,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (trailing != null) {
                trailing()
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = if (largeTitle) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displayMedium,
            color = colors.ink
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleSmall,
                color = colors.mut
            )
        }
    }
}

@Composable
fun DaylineTaskCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    reducedMotion: Boolean = false
) {
    val colors = DaylineTheme.colors
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.0f else 0.96f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkbox_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (checked) colors.lime else Color.Transparent,
        animationSpec = tween(if (reducedMotion) 0 else 180),
        label = "checkbox_bg"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Checkbox,
                onClickLabel = if (checked) "Mark task incomplete" else "Mark task complete"
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            }
            .semantics {
                contentDescription = if (checked) "Completed" else "Not completed"
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .size(size)
                .clip(CircleShape)
                .background(bgColor)
                .then(
                    if (!checked) {
                        Modifier.border(1.5.dp, colors.checkboxBorder, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.inkDark
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DaylineTaskCard(
    title: String,
    subtitle: String,
    completed: Boolean,
    selected: Boolean = false,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val cardBg by animateColorAsState(
        targetValue = if (selected) colors.surfaceActive else colors.surface,
        animationSpec = tween(if (reducedMotion) 0 else 180),
        label = "task_card_bg"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .then(
                if (selected) Modifier.border(1.5.dp, colors.lime, RoundedCornerShape(18.dp))
                else Modifier
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(start = 4.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DaylineTaskCheckbox(
            checked = completed,
            onToggle = onToggleComplete,
            reducedMotion = reducedMotion
        )
        Spacer(modifier = Modifier.width(2.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (completed) colors.mut else colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mut,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DaylineOptionRow(
    title: String,
    subtitle: String,
    showChevron: Boolean = true,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val bgColor = if (highlighted) colors.surfaceActive else colors.surface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (highlighted) colors.lime else colors.mut,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showChevron) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "›",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 22.sp,
                color = colors.mut
            )
        }
    }
}

@Composable
fun DaylineRadioCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val indicator = if (selected) "●" else "○"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) colors.surfaceActive else colors.surface)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$indicator  $title",
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mut
            )
        }
    }
}

enum class DaylineButtonStyle {
    LIME,
    ACCENT,
    SURFACE_ACTIVE,
    SURFACE
}

@Composable
fun DaylinePrimaryButton(
    text: String,
    onClick: () -> Unit,
    style: DaylineButtonStyle = DaylineButtonStyle.LIME,
    pillRadius: Dp = 27.dp,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val containerColor = when (style) {
        DaylineButtonStyle.LIME -> colors.lime
        DaylineButtonStyle.ACCENT -> colors.accent
        DaylineButtonStyle.SURFACE_ACTIVE -> colors.surfaceActive
        DaylineButtonStyle.SURFACE -> colors.surface
    }.copy(alpha = if (enabled) 1f else 0.45f)

    val contentColor = when (style) {
        DaylineButtonStyle.LIME -> colors.inkDark
        DaylineButtonStyle.ACCENT -> colors.onAccent
        DaylineButtonStyle.SURFACE_ACTIVE -> colors.ink
        DaylineButtonStyle.SURFACE -> colors.ink
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(pillRadius))
            .background(containerColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = if (pillRadius < 22.dp) 14.sp else 16.sp,
                fontWeight = if (pillRadius < 22.dp) FontWeight.Medium else FontWeight.SemiBold
            ),
            color = contentColor
        )
    }
}

@Composable
fun DaylineFilterPill(
    label: String,
    selected: Boolean,
    selectedColor: Color = DaylineTheme.colors.surfaceActive,
    selectedTextColor: Color = DaylineTheme.colors.ink,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) selectedColor else colors.surface,
        animationSpec = tween(180),
        label = "pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) selectedTextColor else colors.ink,
        animationSpec = tween(180),
        label = "pill_fg"
    )
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun DaylineBottomNavBar(
    selectedTab: DaylineTab,
    onTabSelected: (DaylineTab) -> Unit,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val tabs = DaylineTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(31.dp))
            .background(colors.surface)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val tabWidth = maxWidth / tabs.size
        val pillOffsetX by androidx.compose.animation.core.animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = tween(if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing),
            label = "nav_pill_offset"
        )

        // Sliding lime selection pill
        Box(
            modifier = Modifier
                .offset(x = pillOffsetX)
                .width(tabWidth)
                .height(42.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(colors.lime)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) colors.inkDark else colors.ink,
                    animationSpec = tween(if (reducedMotion) 0 else 220),
                    label = "nav_pill_fg_${tab.name}"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) { onTabSelected(tab) }
                        .semantics {
                            selected = isSelected
                            role = Role.Tab
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = labelColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DaylineDailyRhythmCard(
    completedCount: Int,
    totalCount: Int,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    val targetFraction = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(if (reducedMotion) 0 else 450, easing = FastOutSlowInEasing),
        label = "daily_progress_arc"
    )
    val percent = (animatedFraction * 100).toInt()
    val encouragement = when {
        totalCount == 0 -> "Ready when you are."
        completedCount == 0 -> "Start with one small step."
        completedCount == totalCount -> "All done for today."
        else -> "Small steps add up."
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(158.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(colors.surfaceActive)
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Daily progress: $completedCount of $totalCount tasks completed, $percent percent"
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "YOUR DAILY RHYTHM",
                style = MaterialTheme.typography.labelSmall,
                color = colors.lime
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$completedCount of $totalCount",
                style = MaterialTheme.typography.displayMedium.copy(letterSpacing = (-1.5).sp),
                color = colors.ink
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = encouragement,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mut
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            val trackColor = colors.line
            val progressColor = colors.lime
            Canvas(modifier = Modifier.size(96.dp)) {
                val strokeWidth = 10.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                if (animatedFraction > 0f) {
                    drawArc(
                        color = progressColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = "$percent%",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp,
                color = colors.ink
            )
        }
    }
}

@Composable
fun DaylineUndoSnackbar(
    message: String,
    actionLabel: String = "Undo",
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DaylineTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.lime)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.inkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onAction)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkDark
            )
        }
    }
}

@Composable
fun DaylineColorPaletteRow(
    selectedHex: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DaylineListPalette.forEach { hex ->
            val isSelected = hex == selectedHex
            val checkColor = if (isDarkContentOnColor(hex)) Color(0xFF151815) else Color(0xFFF4F5EF)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(listColorFromHex(hex))
                    .clickable(role = Role.RadioButton) { onSelect(hex) }
                    .semantics {
                        selected = isSelected
                        contentDescription = "Color swatch"
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Text(
                        text = "✓",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        color = checkColor
                    )
                }
            }
        }
    }
}

@Composable
fun DaylineBottomModalSheet(
    visible: Boolean,
    title: String,
    onDismiss: () -> Unit,
    reducedMotion: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = DaylineTheme.colors
    var keepInComposition by remember { mutableStateOf(visible) }
    var animateIn by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            keepInComposition = true
            animateIn = true
        } else {
            animateIn = false
            delay(if (reducedMotion) 0L else 260L)
            keepInComposition = false
        }
    }

    if (!keepInComposition) return

    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = animateIn,
                enter = fadeIn(tween(if (reducedMotion) 0 else 220)),
                exit = fadeOut(tween(if (reducedMotion) 0 else 200)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        )
                )
            }

            AnimatedVisibility(
                visible = animateIn,
                enter = slideInVertically(
                    animationSpec = if (reducedMotion) tween(0) else spring(
                        dampingRatio = 0.86f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetY = { it }
                ) + fadeIn(tween(if (reducedMotion) 0 else 180)),
                exit = slideOutVertically(
                    animationSpec = tween(if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing),
                    targetOffsetY = { it }
                ) + fadeOut(tween(if (reducedMotion) 0 else 180)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(0, dragOffsetY.roundToInt().coerceAtLeast(0)) }
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(colors.surfaceElevated)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (dragOffsetY > 140f) {
                                        onDismiss()
                                    }
                                    dragOffsetY = 0f
                                },
                                onDragCancel = { dragOffsetY = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                                }
                            )
                        }
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.line)
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.ink
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    content()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
