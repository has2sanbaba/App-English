package app.petalspeak.kids.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "petalspeak_settings")

enum class UiLanguage(val code: String) {
    PERSIAN("fa"),
    ENGLISH("en"),
}

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM,
}

data class AppSettings(
    val language: UiLanguage = UiLanguage.PERSIAN,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val soundEffectsEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val slowSpeechDefault: Boolean = false,
    val reduceMotion: Boolean = false,
    val textScaleMultiplier: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val activeProfileId: Long = 1L,
    val dailyGoalMinutes: Int = 15,
    val maxUnlockedUnitOrder: Int = 9, // All units accessible for guided study; parent can limit!
)

class AppSettingsRepository(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.settingsDataStore)

    val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            language = prefs[KEY_LANGUAGE]?.let { code ->
                UiLanguage.entries.firstOrNull { it.code == code }
            } ?: UiLanguage.PERSIAN,
            themeMode = prefs[KEY_THEME]?.let { name ->
                runCatching { ThemeMode.valueOf(name) }.getOrNull()
            } ?: ThemeMode.LIGHT,
            soundEffectsEnabled = prefs[KEY_SOUND] ?: true,
            musicEnabled = prefs[KEY_MUSIC] ?: false,
            slowSpeechDefault = prefs[KEY_SLOW_SPEECH] ?: false,
            reduceMotion = prefs[KEY_REDUCE_MOTION] ?: false,
            textScaleMultiplier = (prefs[KEY_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            onboardingCompleted = prefs[KEY_ONBOARDING] ?: false,
            activeProfileId = prefs[KEY_ACTIVE_PROFILE] ?: 1L,
            dailyGoalMinutes = (prefs[KEY_DAILY_GOAL] ?: 15).coerceIn(5, 60),
            maxUnlockedUnitOrder = (prefs[KEY_MAX_UNIT] ?: 9).coerceIn(0, 9),
        )
    }

    suspend fun setLanguage(language: UiLanguage) {
        dataStore.edit { it[KEY_LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[KEY_THEME] = mode.name }
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        dataStore.edit { it[KEY_SOUND] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_MUSIC] = enabled }
    }

    suspend fun setSlowSpeechDefault(enabled: Boolean) {
        dataStore.edit { it[KEY_SLOW_SPEECH] = enabled }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        dataStore.edit { it[KEY_REDUCE_MOTION] = enabled }
    }

    suspend fun setTextScale(multiplier: Float) {
        dataStore.edit { it[KEY_TEXT_SCALE] = multiplier.coerceIn(0.85f, 1.4f) }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING] = done }
    }

    suspend fun setActiveProfileId(id: Long) {
        dataStore.edit { it[KEY_ACTIVE_PROFILE] = id }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        dataStore.edit { it[KEY_DAILY_GOAL] = minutes.coerceIn(5, 60) }
    }

    suspend fun setMaxUnlockedUnitOrder(order: Int) {
        dataStore.edit { it[KEY_MAX_UNIT] = order.coerceIn(0, 9) }
    }

    suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("ui_language")
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_SOUND = booleanPreferencesKey("sound_enabled")
        private val KEY_MUSIC = booleanPreferencesKey("music_enabled")
        private val KEY_SLOW_SPEECH = booleanPreferencesKey("slow_speech")
        private val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        private val KEY_TEXT_SCALE = floatPreferencesKey("text_scale")
        private val KEY_ONBOARDING = booleanPreferencesKey("onboarding_done")
        private val KEY_ACTIVE_PROFILE = longPreferencesKey("active_profile_id")
        private val KEY_DAILY_GOAL = intPreferencesKey("daily_goal_minutes")
        private val KEY_MAX_UNIT = intPreferencesKey("max_unlocked_unit_order")
    }
}
