package com.example.droplit.data.hydration.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.hydrationPreferences by preferencesDataStore(name = "hydration_preferences")

class HydrationPreferencesDataSource(
    private val context: Context,
) {
    private val dataStore = context.hydrationPreferences

    val onboardingCompleted: Flow<Boolean> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }

    val dailyGoal: Flow<Int> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            preferences[DAILY_GOAL_KEY] ?: DEFAULT_DAILY_GOAL_ML
        }

    fun observeGoalReached(epochDay: Long): Flow<Boolean> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            preferences[LAST_GOAL_REACHED_EPOCH_DAY] == epochDay
        }

    suspend fun updateDailyGoal(goalMl: Int) {
        dataStore.edit { preferences ->
            preferences[DAILY_GOAL_KEY] = goalMl
        }
    }

    suspend fun completeOnboarding(
        age: Int,
        goalMl: Int,
        usedSuggestion: Boolean,
    ) {
        dataStore.edit { preferences ->
            preferences[PROFILE_AGE_KEY] = age
            preferences[PROFILE_GOAL_KEY] = goalMl
            preferences[PROFILE_USED_SUGGESTION_KEY] = usedSuggestion
            preferences[ONBOARDING_COMPLETED_KEY] = true
        }
    }

    suspend fun markGoalReached(epochDay: Long) {
        dataStore.edit { preferences ->
            preferences[LAST_GOAL_REACHED_EPOCH_DAY] = epochDay
        }
    }

    suspend fun clearGoalReached(epochDay: Long) {
        dataStore.edit { preferences ->
            if (preferences[LAST_GOAL_REACHED_EPOCH_DAY] == epochDay) {
                preferences.remove(LAST_GOAL_REACHED_EPOCH_DAY)
            }
        }
    }

    companion object {
        const val DEFAULT_DAILY_GOAL_ML = 2_400

        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val DAILY_GOAL_KEY = intPreferencesKey("daily_goal_ml")
        private val LAST_GOAL_REACHED_EPOCH_DAY = longPreferencesKey("last_goal_reached_epoch_day")
        private val PROFILE_AGE_KEY = intPreferencesKey("profile_age")
        private val PROFILE_GOAL_KEY = intPreferencesKey("profile_goal_ml")
        private val PROFILE_USED_SUGGESTION_KEY = booleanPreferencesKey("profile_used_suggestion")
    }
}
