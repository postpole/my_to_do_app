package com.dayline.postpole.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.dayline.postpole.data.model.AppThemeMode

@Immutable
data class DaylineColors(
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceActive: Color,
    val line: Color,
    val checkboxBorder: Color,
    val ink: Color,
    val mut: Color,
    val inkDark: Color,
    val accent: Color,
    val onAccent: Color,
    val lime: Color,
    val peach: Color,
    val blue: Color,
    val butter: Color,
    val isDark: Boolean
)

val DaylineDarkColors = DaylineColors(
    bg = Color(0xFF151815),
    surface = Color(0xFF292E28),
    surfaceElevated = Color(0xFF20251F),
    surfaceActive = Color(0xFF353D32),
    line = Color(0xFF3B4339),
    checkboxBorder = Color(0xFFA3AA98),
    ink = Color(0xFFF4F5EF),
    mut = Color(0xFFB5B9B0),
    inkDark = Color(0xFF151815),
    accent = Color(0xFFD94B2B),
    onAccent = Color(0xFFFFFFFF),
    lime = Color(0xFFDDF0A7),
    peach = Color(0xFFF6D8C5),
    blue = Color(0xFFDCE8F0),
    butter = Color(0xFFF4E6B7),
    isDark = true
)

val DaylineLightColors = DaylineColors(
    bg = Color(0xFFF5F6F1),
    surface = Color(0xFFE9ECE2),
    surfaceElevated = Color(0xFFDFE4D7),
    surfaceActive = Color(0xFFD5DCC9),
    line = Color(0xFFC5CCB9),
    checkboxBorder = Color(0xFF6B7364),
    ink = Color(0xFF151815),
    mut = Color(0xFF5A6154),
    inkDark = Color(0xFF151815),
    accent = Color(0xFFD94B2B),
    onAccent = Color(0xFFFFFFFF),
    lime = Color(0xFFDDF0A7),
    peach = Color(0xFFF6D8C5),
    blue = Color(0xFFDCE8F0),
    butter = Color(0xFFF4E6B7),
    isDark = false
)

val DaylineListPalette: List<Long> = listOf(
    0xFFDDF0A7, // Lime
    0xFFF6D8C5, // Peach
    0xFFDCE8F0, // Blue
    0xFFF4E6B7, // Butter
    0xFFD94B2B  // Terracotta Accent
)

val LocalDaylineColors = staticCompositionLocalOf { DaylineDarkColors }

object DaylineTheme {
    val colors: DaylineColors
        @Composable
        get() = LocalDaylineColors.current
}

fun listColorFromHex(hex: Long): Color = Color(hex)

fun isDarkContentOnColor(hex: Long): Boolean {
    return hex != 0xFFD94B2BL && hex != 0xFF292E28L
}

@Composable
fun DaylineAppTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val daylineColors = if (useDark) DaylineDarkColors else DaylineLightColors

    val materialScheme = if (useDark) {
        darkColorScheme(
            primary = daylineColors.lime,
            onPrimary = daylineColors.inkDark,
            secondary = daylineColors.peach,
            onSecondary = daylineColors.inkDark,
            tertiary = daylineColors.blue,
            onTertiary = daylineColors.inkDark,
            background = daylineColors.bg,
            onBackground = daylineColors.ink,
            surface = daylineColors.surface,
            onSurface = daylineColors.ink,
            surfaceVariant = daylineColors.surfaceActive,
            onSurfaceVariant = daylineColors.mut,
            outline = daylineColors.line,
            error = daylineColors.accent,
            onError = daylineColors.onAccent
        )
    } else {
        lightColorScheme(
            primary = daylineColors.accent,
            onPrimary = daylineColors.onAccent,
            secondary = daylineColors.lime,
            onSecondary = daylineColors.inkDark,
            tertiary = daylineColors.blue,
            onTertiary = daylineColors.inkDark,
            background = daylineColors.bg,
            onBackground = daylineColors.ink,
            surface = daylineColors.surface,
            onSurface = daylineColors.ink,
            surfaceVariant = daylineColors.surfaceActive,
            onSurfaceVariant = daylineColors.mut,
            outline = daylineColors.line,
            error = daylineColors.accent,
            onError = daylineColors.onAccent
        )
    }

    CompositionLocalProvider(LocalDaylineColors provides daylineColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = DaylineTypography,
            content = content
        )
    }
}
