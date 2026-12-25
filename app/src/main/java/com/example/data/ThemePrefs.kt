package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "spi_club_prefs")

class ThemePreferences(private val context: Context) {
    private val darkKey = booleanPreferencesKey("dark_mode")
    private val hasThemeChoiceKey = booleanPreferencesKey("has_theme_choice")

    val darkModeOverride: Flow<Boolean?> = context.themeDataStore.data.map { prefs ->
        if (prefs[hasThemeChoiceKey] == true) prefs[darkKey] else null
    }

    suspend fun setDarkMode(dark: Boolean) {
        context.themeDataStore.edit { prefs ->
            prefs[hasThemeChoiceKey] = true
            prefs[darkKey] = dark
        }
    }
}
