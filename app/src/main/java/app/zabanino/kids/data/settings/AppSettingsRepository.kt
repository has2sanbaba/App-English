package app.zabanino.kids.data.settings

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
import app.zabanino.kids.core.security.ParentGateCrypto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "zabanino_settings")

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
    val reduceMotion: Boolean = false,
    val textScaleMultiplier: Float = 1.0f,
    val onboardingCompleted: Boolean = false,
    val activeProfileId: Long = 1L,
    val activeLearningManifestPath: String = "manifest.json",
    val dailyGoalMinutes: Int = 15,
    val maxUnlockedUnitOrder: Int = 9,
    // Specialized Parental Control & Security fields (v3.0.0)
    val parentPinHash: String = "",
    val parentPinSalt: String = "",
    val parentRecoveryAnswerHash: String = "",
    val parentRecoveryAnswerSalt: String = "",
    val dailyTimeLimitMinutes: Int = 0, // 0 = No hard limit; >0 enforces gentle break prompt
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 21,
    val quietHoursEndHour: Int = 7,
    val lockGamesUntilDailyLesson: Boolean = false,
    val lastLessonCompletedDayEpoch: Long = 0L,
    val todayUsageSeconds: Int = 0,
    val todayUsageDayEpoch: Long = 0L,
) {
    val hasParentPin: Boolean get() = parentPinHash.isNotBlank() && parentPinSalt.isNotBlank()
}

private fun isSafeLearningManifestPath(path: String): Boolean =
    path == "manifest.json" || Regex("^series/[a-z0-9_-]+/manifest\\.json$").matches(path)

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
            reduceMotion = prefs[KEY_REDUCE_MOTION] ?: false,
            textScaleMultiplier = (prefs[KEY_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            onboardingCompleted = prefs[KEY_ONBOARDING] ?: false,
            activeProfileId = prefs[KEY_ACTIVE_PROFILE] ?: 1L,
            activeLearningManifestPath = prefs[KEY_ACTIVE_LEARNING_MANIFEST]
                ?.takeIf(::isSafeLearningManifestPath) ?: "manifest.json",
            dailyGoalMinutes = (prefs[KEY_DAILY_GOAL] ?: 15).coerceIn(5, 60),
            maxUnlockedUnitOrder = (prefs[KEY_MAX_UNIT] ?: 9).coerceIn(0, 9),
            parentPinHash = prefs[KEY_PARENT_PIN_HASH] ?: "",
            parentPinSalt = prefs[KEY_PARENT_PIN_SALT] ?: "",
            parentRecoveryAnswerHash = prefs[KEY_PARENT_RECOVERY_HASH] ?: "",
            parentRecoveryAnswerSalt = prefs[KEY_PARENT_RECOVERY_SALT] ?: "",
            dailyTimeLimitMinutes = (prefs[KEY_DAILY_TIME_LIMIT] ?: 0).coerceIn(0, 120),
            quietHoursEnabled = prefs[KEY_QUIET_HOURS_ENABLED] ?: false,
            quietHoursStartHour = (prefs[KEY_QUIET_START] ?: 21).coerceIn(0, 23),
            quietHoursEndHour = (prefs[KEY_QUIET_END] ?: 7).coerceIn(0, 23),
            lockGamesUntilDailyLesson = prefs[KEY_LOCK_GAMES_LESSON] ?: false,
            lastLessonCompletedDayEpoch = prefs[KEY_LAST_LESSON_DAY] ?: 0L,
            todayUsageSeconds = (prefs[KEY_TODAY_USAGE_SEC] ?: 0).coerceAtLeast(0),
            todayUsageDayEpoch = prefs[KEY_TODAY_USAGE_DAY] ?: 0L,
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

    suspend fun setActiveLearningManifestPath(path: String) {
        if (!isSafeLearningManifestPath(path)) return
        dataStore.edit { it[KEY_ACTIVE_LEARNING_MANIFEST] = path }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        dataStore.edit { it[KEY_DAILY_GOAL] = minutes.coerceIn(5, 60) }
    }

    suspend fun setMaxUnlockedUnitOrder(order: Int) {
        dataStore.edit { it[KEY_MAX_UNIT] = order.coerceIn(0, 9) }
    }

    suspend fun setParentPin(pin: String, recoveryAnswer: String) {
        val cleanPin = ParentGateCrypto.normalizeDigits(pin.trim())
        val cleanAnswer = ParentGateCrypto.normalizeRecoveryAnswer(recoveryAnswer)
        if (cleanPin.length != 4 || !cleanPin.all { it.isDigit() } || cleanAnswer.length < 2) return
        val pinSalt = ParentGateCrypto.generateSalt()
        val answerSalt = ParentGateCrypto.generateSalt()
        dataStore.edit {
            it[KEY_PARENT_PIN_SALT] = pinSalt
            it[KEY_PARENT_PIN_HASH] = ParentGateCrypto.hashPin(cleanPin, pinSalt)
            it[KEY_PARENT_RECOVERY_SALT] = answerSalt
            it[KEY_PARENT_RECOVERY_HASH] = ParentGateCrypto.hashRecoveryAnswer(cleanAnswer, answerSalt)
        }
    }

    suspend fun clearParentPin() {
        dataStore.edit {
            it.remove(KEY_PARENT_PIN_SALT)
            it.remove(KEY_PARENT_PIN_HASH)
            it.remove(KEY_PARENT_RECOVERY_SALT)
            it.remove(KEY_PARENT_RECOVERY_HASH)
        }
    }

    suspend fun setDailyTimeLimitMinutes(minutes: Int) {
        dataStore.edit { it[KEY_DAILY_TIME_LIMIT] = minutes.coerceIn(0, 120) }
    }

    suspend fun setQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        dataStore.edit {
            it[KEY_QUIET_HOURS_ENABLED] = enabled
            it[KEY_QUIET_START] = startHour.coerceIn(0, 23)
            it[KEY_QUIET_END] = endHour.coerceIn(0, 23)
        }
    }

    suspend fun setLockGamesUntilDailyLesson(locked: Boolean) {
        dataStore.edit { it[KEY_LOCK_GAMES_LESSON] = locked }
    }

    suspend fun markLessonCompletedToday(todayEpochDay: Long) {
        dataStore.edit { it[KEY_LAST_LESSON_DAY] = todayEpochDay }
    }

    suspend fun addUsageSeconds(deltaSeconds: Int, todayEpochDay: Long) {
        if (deltaSeconds <= 0) return
        dataStore.edit { prefs ->
            val prevDay = prefs[KEY_TODAY_USAGE_DAY] ?: 0L
            val prevSec = if (prevDay == todayEpochDay) (prefs[KEY_TODAY_USAGE_SEC] ?: 0) else 0
            prefs[KEY_TODAY_USAGE_DAY] = todayEpochDay
            prefs[KEY_TODAY_USAGE_SEC] = prevSec + deltaSeconds
        }
    }

    suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("ui_language")
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_SOUND = booleanPreferencesKey("sound_enabled")
        private val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        private val KEY_TEXT_SCALE = floatPreferencesKey("text_scale")
        private val KEY_ONBOARDING = booleanPreferencesKey("onboarding_done")
        private val KEY_ACTIVE_PROFILE = longPreferencesKey("active_profile_id")
        private val KEY_ACTIVE_LEARNING_MANIFEST = stringPreferencesKey("active_learning_manifest")
        private val KEY_DAILY_GOAL = intPreferencesKey("daily_goal_minutes")
        private val KEY_MAX_UNIT = intPreferencesKey("max_unlocked_unit_order")
        private val KEY_PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        private val KEY_PARENT_PIN_SALT = stringPreferencesKey("parent_pin_salt")
        private val KEY_PARENT_RECOVERY_HASH = stringPreferencesKey("parent_recovery_hash")
        private val KEY_PARENT_RECOVERY_SALT = stringPreferencesKey("parent_recovery_salt")
        private val KEY_DAILY_TIME_LIMIT = intPreferencesKey("daily_time_limit_minutes")
        private val KEY_QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        private val KEY_QUIET_START = intPreferencesKey("quiet_hours_start_hour")
        private val KEY_QUIET_END = intPreferencesKey("quiet_hours_end_hour")
        private val KEY_LOCK_GAMES_LESSON = booleanPreferencesKey("lock_games_until_lesson")
        private val KEY_LAST_LESSON_DAY = longPreferencesKey("last_lesson_completed_day")
        private val KEY_TODAY_USAGE_SEC = intPreferencesKey("today_usage_seconds")
        private val KEY_TODAY_USAGE_DAY = longPreferencesKey("today_usage_day_epoch")
    }
}
