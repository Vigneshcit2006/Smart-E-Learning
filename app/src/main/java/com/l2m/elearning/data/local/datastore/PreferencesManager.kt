package com.l2m.elearning.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "elearning_prefs")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")
        private val KEY_LAST_EMAIL = stringPreferencesKey("last_email")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val themeMode: Flow<String> = context.dataStore.data.map { it[KEY_THEME_MODE] ?: THEME_SYSTEM }

    suspend fun getThemeModeOnce(): String = themeMode.first()

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[KEY_THEME_MODE] = mode }
    }

    val rememberMe: Flow<Boolean> = context.dataStore.data.map { it[KEY_REMEMBER_ME] ?: false }

    suspend fun setRememberMe(remember: Boolean, email: String) {
        context.dataStore.edit {
            it[KEY_REMEMBER_ME] = remember
            it[KEY_LAST_EMAIL] = if (remember) email else ""
        }
    }

    val lastEmail: Flow<String> = context.dataStore.data.map { it[KEY_LAST_EMAIL] ?: "" }

    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { it[KEY_ONBOARDING_DONE] ?: false }

    suspend fun setOnboardingDone() {
        context.dataStore.edit { it[KEY_ONBOARDING_DONE] = true }
    }
}
