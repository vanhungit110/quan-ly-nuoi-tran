package com.nongnghiepviet.tranviet.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nongnghiepviet.tranviet.domain.model.AppSettings
import com.nongnghiepviet.tranviet.domain.model.FontSizePreference
import com.nongnghiepviet.tranviet.domain.model.ThemeModePreference
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tranviet_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("is_onboarding_done")
        val THEME_MODE = intPreferencesKey("theme_mode")
        val FONT_SIZE = intPreferencesKey("font_size")
        val LAST_REMINDER_CHECK = longPreferencesKey("last_reminder_check")
        val DUE_TODAY_COUNT = intPreferencesKey("due_today_count")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            isOnboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            themeMode = ThemeModePreference.fromInt(prefs[Keys.THEME_MODE] ?: 0),
            fontSize = FontSizePreference.fromInt(prefs[Keys.FONT_SIZE] ?: 1)
        )
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.value }
    }

    suspend fun setFontSize(size: FontSizePreference) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = size.value }
    }

    suspend fun recordReminderCheck(dueCount: Int, timestamp: Long = System.currentTimeMillis()) {
        context.dataStore.edit {
            it[Keys.LAST_REMINDER_CHECK] = timestamp
            it[Keys.DUE_TODAY_COUNT] = dueCount
        }
    }
}

