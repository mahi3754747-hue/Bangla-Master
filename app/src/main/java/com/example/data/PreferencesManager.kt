package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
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

enum class SkyPalette(val id: String, val label: String, val labelBn: String) {
    CORAL("CORAL", "Coral", "কোরাল"),
    AMBER("AMBER", "Amber", "অ্যাম্বার"),
    TEAL("TEAL", "Teal", "টিল"),
    PURPLE("PURPLE", "Purple", "পার্পল");

    companion object {
        fun fromId(id: String?): SkyPalette =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: TEAL
    }
}

data class SkySettings(
    val isDark: Boolean = false,
    val duneCount: Int = 4,
    val sunAngle: Float = 42f,
    val palette: SkyPalette = SkyPalette.TEAL
)

class PreferencesManager(private val context: Context) {
    private val keyDarkTheme = booleanPreferencesKey("is_dark_theme")
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keySkyDuneCount = intPreferencesKey("sky_dune_count")
    private val keySkySunAngle = floatPreferencesKey("sky_sun_angle")
    private val keySkyPalette = stringPreferencesKey("sky_palette")

    val isDarkTheme: Flow<Boolean> = context.bmDataStore.data.map { prefs ->
        prefs[keyDarkTheme] ?: false // Light (Day) theme by default
    }

    val language: Flow<AppLanguage> = context.bmDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage])
    }

    val skyDuneCount: Flow<Int> = context.bmDataStore.data.map { prefs ->
        (prefs[keySkyDuneCount] ?: 4).coerceIn(3, 5)
    }

    val skySunAngle: Flow<Float> = context.bmDataStore.data.map { prefs ->
        (prefs[keySkySunAngle] ?: 42f).coerceIn(0f, 90f)
    }

    val skyPalette: Flow<SkyPalette> = context.bmDataStore.data.map { prefs ->
        SkyPalette.fromId(prefs[keySkyPalette])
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

    suspend fun setSkyDuneCount(count: Int) {
        context.bmDataStore.edit { prefs ->
            prefs[keySkyDuneCount] = count.coerceIn(3, 5)
        }
    }

    suspend fun setSkySunAngle(angle: Float) {
        context.bmDataStore.edit { prefs ->
            prefs[keySkySunAngle] = angle.coerceIn(0f, 90f)
        }
    }

    suspend fun setSkyPalette(palette: SkyPalette) {
        context.bmDataStore.edit { prefs ->
            prefs[keySkyPalette] = palette.id
        }
    }
}
