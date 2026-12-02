package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.careerDataStore: DataStore<Preferences> by preferencesDataStore(name = "careeros_prefs")

data class WorkspacePreferences(
    val isDarkTheme: Boolean = true,
    val aiCoachTone: String = "Encouraging Mentor",
    val readinessTarget: Int = 85,
    val dailyGoalMinutes: Int = 60,
    val compactCards: Boolean = false
)

class ThemePreferences(private val context: Context) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme_enabled")
    private val coachToneKey = stringPreferencesKey("ai_coach_tone")
    private val readinessTargetKey = intPreferencesKey("readiness_target")
    private val dailyGoalMinutesKey = intPreferencesKey("daily_goal_minutes")
    private val compactCardsKey = booleanPreferencesKey("compact_cards")

    val isDarkTheme: Flow<Boolean> = context.careerDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: true
    }

    val workspacePrefs: Flow<WorkspacePreferences> = context.careerDataStore.data.map { prefs ->
        WorkspacePreferences(
            isDarkTheme = prefs[darkThemeKey] ?: true,
            aiCoachTone = prefs[coachToneKey] ?: "Encouraging Mentor",
            readinessTarget = prefs[readinessTargetKey] ?: 85,
            dailyGoalMinutes = prefs[dailyGoalMinutesKey] ?: 60,
            compactCards = prefs[compactCardsKey] ?: false
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.careerDataStore.edit { prefs ->
            prefs[darkThemeKey] = enabled
        }
    }

    suspend fun setAiCoachTone(tone: String) {
        context.careerDataStore.edit { prefs ->
            prefs[coachToneKey] = tone
        }
    }

    suspend fun setReadinessTarget(target: Int) {
        context.careerDataStore.edit { prefs ->
            prefs[readinessTargetKey] = target.coerceIn(50, 100)
        }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.careerDataStore.edit { prefs ->
            prefs[dailyGoalMinutesKey] = minutes.coerceIn(15, 240)
        }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.careerDataStore.edit { prefs ->
            prefs[compactCardsKey] = compact
        }
    }
}
