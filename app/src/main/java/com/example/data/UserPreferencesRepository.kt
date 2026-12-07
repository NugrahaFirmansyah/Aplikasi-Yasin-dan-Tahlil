package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.audio.QariOption
import com.example.ui.theme.ReadingThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "yasin_tahlil_prefs")

data class UserPreferences(
    val arabicFontSizeSp: Float = 28f,
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val keepScreenOn: Boolean = true,
    val themeMode: ReadingThemeMode = ReadingThemeMode.SYSTEM,
    val lastReadYasinAyah: Int = 1,
    val lastReadTahlilStep: Int = 1,
    val bookmarkedYasinAyahs: Set<Int> = emptySet(),
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihTotalLifetime: Int = 0,
    val qariOption: QariOption = QariOption.ALAFASY,
    val audioSpeed: Float = 1.0f
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_LATIN = booleanPreferencesKey("show_latin")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_READ_YASIN = intPreferencesKey("last_read_yasin")
        val LAST_READ_TAHLIL = intPreferencesKey("last_read_tahlil")
        val BOOKMARKED_YASIN = stringSetPreferencesKey("bookmarked_yasin")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_TOTAL = intPreferencesKey("tasbih_total")
        val QARI_OPTION = stringPreferencesKey("qari_option")
        val AUDIO_SPEED = floatPreferencesKey("audio_speed")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ReadingThemeMode.SYSTEM.name
        val themeMode = ReadingThemeMode.entries.find { it.name == themeName } ?: ReadingThemeMode.SYSTEM
        val qariName = prefs[Keys.QARI_OPTION] ?: QariOption.ALAFASY.name
        val qariOption = QariOption.entries.find { it.name == qariName } ?: QariOption.ALAFASY
        val bookmarks = prefs[Keys.BOOKMARKED_YASIN]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()

        UserPreferences(
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            showLatin = prefs[Keys.SHOW_LATIN] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            themeMode = themeMode,
            lastReadYasinAyah = (prefs[Keys.LAST_READ_YASIN] ?: 1).coerceIn(1, 83),
            lastReadTahlilStep = (prefs[Keys.LAST_READ_TAHLIL] ?: 1).coerceIn(1, 19),
            bookmarkedYasinAyahs = bookmarks,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihTotalLifetime = prefs[Keys.TASBIH_TOTAL] ?: 0,
            qariOption = qariOption,
            audioSpeed = (prefs[Keys.AUDIO_SPEED] ?: 1.0f).coerceIn(0.75f, 1.5f)
        )
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 42f) }
    }

    suspend fun setShowLatin(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LATIN] = show }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun setKeepScreenOn(keepOn: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = keepOn }
    }

    suspend fun setThemeMode(mode: ReadingThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLastReadYasinAyah(ayahNumber: Int) {
        context.dataStore.edit { it[Keys.LAST_READ_YASIN] = ayahNumber.coerceIn(1, 83) }
    }

    suspend fun setLastReadTahlilStep(stepNumber: Int) {
        context.dataStore.edit { it[Keys.LAST_READ_TAHLIL] = stepNumber.coerceIn(1, 19) }
    }

    suspend fun toggleBookmarkYasinAyah(ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_YASIN]?.toMutableSet() ?: mutableSetOf()
            val key = ayahNumber.toString()
            if (current.contains(key)) {
                current.remove(key)
            } else {
                current.add(key)
            }
            prefs[Keys.BOOKMARKED_YASIN] = current
        }
    }

    suspend fun incrementTasbih() {
        context.dataStore.edit { prefs ->
            val target = prefs[Keys.TASBIH_TARGET] ?: 33
            val current = prefs[Keys.TASBIH_COUNT] ?: 0
            val next = if (current + 1 > target) 1 else current + 1
            prefs[Keys.TASBIH_COUNT] = next
            prefs[Keys.TASBIH_TOTAL] = (prefs[Keys.TASBIH_TOTAL] ?: 0) + 1
        }
    }

    suspend fun resetTasbih() {
        context.dataStore.edit { it[Keys.TASBIH_COUNT] = 0 }
    }

    suspend fun setTasbihTarget(target: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBIH_TARGET] = target
            prefs[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun setQariOption(qari: QariOption) {
        context.dataStore.edit { it[Keys.QARI_OPTION] = qari.name }
    }

    suspend fun setAudioSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.AUDIO_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    }
}
