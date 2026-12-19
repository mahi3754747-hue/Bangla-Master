package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bmDataStore by preferencesDataStore(name = "bangla_master_prefs")

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    BANGLA("bn", "বাংলা");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

class PreferencesManager(private val context: Context) {
    private val keyDarkTheme = booleanPreferencesKey("is_dark_theme")
    private val keyLanguage = stringPreferencesKey("app_language")

    val isDarkTheme: Flow<Boolean> = context.bmDataStore.data.map { prefs ->
        prefs[keyDarkTheme] ?: false // Light theme by default
    }

    val language: Flow<AppLanguage> = context.bmDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.bmDataStore.edit { prefs ->
            prefs[keyDarkTheme] = enabled
        }
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.bmDataStore.edit { prefs ->
            prefs[keyLanguage] = lang.code
        }
    }
}
