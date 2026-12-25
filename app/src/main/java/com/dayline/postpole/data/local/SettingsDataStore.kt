package com.dayline.postpole.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dayline.postpole.data.model.AppThemeMode
import com.dayline.postpole.data.model.ApplicationSettings
import com.dayline.postpole.data.model.FirstDayOfWeek
import com.dayline.postpole.data.model.ReminderType
import com.dayline.postpole.data.model.TaskSortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.daylineDataStore: DataStore<Preferences> by preferencesDataStore(name = "dayline_settings")

interface SettingsStorage {
    val settingsFlow: Flow<ApplicationSettings>
    suspend fun updateSettings(transform: (ApplicationSettings) -> ApplicationSettings)
    suspend fun replaceSettings(settings: ApplicationSettings)
    suspend fun clear()
}

class SettingsDataStore(private val context: Context) : SettingsStorage {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        val DEFAULT_SORT = stringPreferencesKey("default_sort")
        val DEFAULT_REMINDER = stringPreferencesKey("default_reminder")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val USE_24_HOUR_TIME = booleanPreferencesKey("use_24_hour_time")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    override val settingsFlow: Flow<ApplicationSettings> = context.daylineDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            ApplicationSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.DARK,
                firstDayOfWeek = prefs[Keys.FIRST_DAY_OF_WEEK]?.let { runCatching { FirstDayOfWeek.valueOf(it) }.getOrNull() }
                    ?: FirstDayOfWeek.MONDAY,
                defaultSort = prefs[Keys.DEFAULT_SORT]?.let { runCatching { TaskSortOption.valueOf(it) }.getOrNull() }
                    ?: TaskSortOption.DUE_DATE,
                defaultReminder = prefs[Keys.DEFAULT_REMINDER]?.let { runCatching { ReminderType.valueOf(it) }.getOrNull() }
                    ?: ReminderType.NONE,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                use24HourTime = prefs[Keys.USE_24_HOUR_TIME] ?: false,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false
            )
        }

    override suspend fun updateSettings(transform: (ApplicationSettings) -> ApplicationSettings) {
        context.daylineDataStore.edit { prefs ->
            val current = ApplicationSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                    ?: AppThemeMode.DARK,
                firstDayOfWeek = prefs[Keys.FIRST_DAY_OF_WEEK]?.let { runCatching { FirstDayOfWeek.valueOf(it) }.getOrNull() }
                    ?: FirstDayOfWeek.MONDAY,
                defaultSort = prefs[Keys.DEFAULT_SORT]?.let { runCatching { TaskSortOption.valueOf(it) }.getOrNull() }
                    ?: TaskSortOption.DUE_DATE,
                defaultReminder = prefs[Keys.DEFAULT_REMINDER]?.let { runCatching { ReminderType.valueOf(it) }.getOrNull() }
                    ?: ReminderType.NONE,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                use24HourTime = prefs[Keys.USE_24_HOUR_TIME] ?: false,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false
            )
            val updated = transform(current)
            writeToPrefs(prefs, updated)
        }
    }

    override suspend fun replaceSettings(settings: ApplicationSettings) {
        context.daylineDataStore.edit { prefs ->
            writeToPrefs(prefs, settings)
        }
    }

    override suspend fun clear() {
        context.daylineDataStore.edit { it.clear() }
    }

    private fun writeToPrefs(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        settings: ApplicationSettings
    ) {
        prefs[Keys.THEME_MODE] = settings.themeMode.name
        prefs[Keys.FIRST_DAY_OF_WEEK] = settings.firstDayOfWeek.name
        prefs[Keys.DEFAULT_SORT] = settings.defaultSort.name
        prefs[Keys.DEFAULT_REMINDER] = settings.defaultReminder.name
        prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
        prefs[Keys.USE_24_HOUR_TIME] = settings.use24HourTime
        prefs[Keys.REDUCED_MOTION] = settings.reducedMotion
    }
}
