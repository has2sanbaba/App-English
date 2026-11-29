package app.petalspeak.kids.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.petalspeak.kids.BuildConfig
import app.petalspeak.kids.core.audio.SfxKind
import app.petalspeak.kids.core.network.FeedbackDispatchResult
import app.petalspeak.kids.core.network.PrivateFeedbackClient
import app.petalspeak.kids.data.database.AchievementEntity
import app.petalspeak.kids.data.database.AssessmentResultEntity
import app.petalspeak.kids.data.database.FeedbackCategory
import app.petalspeak.kids.data.database.FeedbackReportEntity
import app.petalspeak.kids.data.database.FeedbackSyncStatus
import app.petalspeak.kids.data.database.LearnerProfileEntity
import app.petalspeak.kids.data.database.LessonProgressEntity
import app.petalspeak.kids.data.database.WordMasteryState
import app.petalspeak.kids.data.database.WordProgressEntity
import app.petalspeak.kids.data.model.CurriculumBundle
import app.petalspeak.kids.data.model.EducationalGameType
import app.petalspeak.kids.data.model.Exercise
import app.petalspeak.kids.data.model.UnitContent
import app.petalspeak.kids.data.model.VocabularyItem
import app.petalspeak.kids.data.settings.AppSettings
import app.petalspeak.kids.data.settings.ThemeMode
import app.petalspeak.kids.data.settings.UiLanguage
import app.petalspeak.kids.domain.exercisegenerator.QuizEvaluator
import app.petalspeak.kids.domain.gamification.BadgeDefinition
import app.petalspeak.kids.domain.gamification.GamificationEngine
import app.petalspeak.kids.domain.spacedrepetition.SpacedRepetitionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppUiState(
    val isLoading: Boolean = true,
    val contentError: String? = null,
    val curriculum: CurriculumBundle? = null,
    val settings: AppSettings = AppSettings(),
    val profiles: List<LearnerProfileEntity> = emptyList(),
    val activeProfile: LearnerProfileEntity? = null,
    val lessonProgress: Map<String, LessonProgressEntity> = emptyMap(),
    val wordProgress: Map<String, WordProgressEntity> = emptyMap(),
    val achievements: Set<String> = emptySet(),
    val recentAssessments: List<AssessmentResultEntity> = emptyList(),
    val newlyUnlockedBadge: BadgeDefinition? = null,
    val feedbackReports: List<FeedbackReportEntity> = emptyList(),
) {
    val allUnits: List<UnitContent>
        get() = curriculum?.units ?: emptyList()

    val allVocab: List<VocabularyItem>
        get() = allUnits.flatMap { it.vocabulary }

    fun dueVocabItems(nowMs: Long = System.currentTimeMillis()): List<VocabularyItem> {
        return allVocab.filter { item ->
            val p = wordProgress[item.id]
            p == null || SpacedRepetitionEngine.isDueForReview(p, nowMs)
        }
    }

    fun weakVocabItems(): List<Pair<VocabularyItem, WordProgressEntity>> {
        return allVocab.mapNotNull { item ->
            val p = wordProgress[item.id]
            if (p != null && (p.wrongCount > 0 || p.stateEnum() == WordMasteryState.NEEDS_REVIEW)) {
                item to p
            } else {
                null
            }
        }.sortedByDescending { it.second.wrongCount }
    }

    fun isGamesLockedToday(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!settings.lockGamesUntilDailyLesson) return false
        val today = nowMs / (24L * 60L * 60L * 1000L)
        return settings.lastLessonCompletedDayEpoch != today
    }

    fun unitCompletionPercent(unitId: String): Float {
        val unit = allUnits.firstOrNull { it.id == unitId } ?: return 0f
        if (unit.lessons.isEmpty()) return 0f
        val done = unit.lessons.count { lessonProgress[it.id]?.completed == true }
        return done.toFloat() / unit.lessons.size.toFloat()
    }

    fun totalMasteredWords(): Int = wordProgress.values.count {
        it.stateEnum() in setOf(WordMasteryState.ALMOST_MASTERED, WordMasteryState.MASTERED)
    }

    fun totalCompletedLessons(): Int = lessonProgress.values.count { it.completed }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    val container: AppContainer,
) : ViewModel() {

    private val curriculumState = MutableStateFlow<CurriculumBundle?>(null)
    private val contentErrorState = MutableStateFlow<String?>(null)
    private val isLoadingState = MutableStateFlow(true)
    private val newlyUnlockedBadgeState = MutableStateFlow<BadgeDefinition?>(null)

    private val profileDao = container.database.profileDao()
    private val lessonDao = container.database.lessonProgressDao()
    private val wordDao = container.database.wordProgressDao()
    private val achievementDao = container.database.achievementDao()
    private val assessmentDao = container.database.assessmentDao()
    private val feedbackDao = container.database.feedbackReportDao()

    private val settingsFlow = container.settingsRepository.settingsFlow
    private val profilesFlow = profileDao.observeAll()
    private val feedbackReportsFlow = feedbackDao.observeAll()

    private val activeProfileFlow = combine(settingsFlow, profilesFlow) { settings, profiles ->
        profiles.firstOrNull { it.id == settings.activeProfileId } ?: profiles.firstOrNull()
    }

    private val activeProfileDataFlow = activeProfileFlow.flatMapLatest { profile ->
        if (profile == null) {
            flowOf(ProfileData())
        } else {
            combine(
                lessonDao.observeForProfile(profile.id),
                wordDao.observeForProfile(profile.id),
                achievementDao.observeForProfile(profile.id),
                assessmentDao.observeForProfile(profile.id),
            ) { lessons, words, badges, assessments ->
                ProfileData(
                    lessons = lessons.associateBy { it.lessonId },
                    words = words.associateBy { it.wordId },
                    badges = badges.map { it.badgeId }.toSet(),
                    assessments = assessments,
                )
            }
        }
    }

    val uiState: StateFlow<AppUiState> = combine(
        isLoadingState,
        contentErrorState,
        curriculumState,
        settingsFlow,
        profilesFlow,
        activeProfileFlow,
        activeProfileDataFlow,
        newlyUnlockedBadgeState,
        feedbackReportsFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val loading = values[0] as Boolean
        val error = values[1] as String?
        val curriculum = values[2] as CurriculumBundle?
        val settings = values[3] as AppSettings
        val profiles = values[4] as List<LearnerProfileEntity>
        val activeProfile = values[5] as LearnerProfileEntity?
        val profileData = values[6] as ProfileData
        val unlockedBadge = values[7] as BadgeDefinition?
        @Suppress("UNCHECKED_CAST")
        val feedbackReports = values[8] as List<FeedbackReportEntity>

        container.audioEngine.setSoundEnabled(settings.soundEffectsEnabled)
        container.audioEngine.setMusicEnabled(settings.musicEnabled)

        AppUiState(
            isLoading = loading,
            contentError = error,
            curriculum = curriculum,
            settings = settings,
            profiles = profiles,
            activeProfile = activeProfile,
            lessonProgress = profileData.lessons,
            wordProgress = profileData.words,
            achievements = profileData.badges,
            recentAssessments = profileData.assessments,
            newlyUnlockedBadge = unlockedBadge,
            feedbackReports = feedbackReports,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(),
    )

    init {
        loadCurriculumAndEnsureProfile()
    }

    private fun loadCurriculumAndEnsureProfile() {
        viewModelScope.launch {
            isLoadingState.value = true
            runCatching {
                container.contentRepository.loadCurriculum()
            }.onSuccess { bundle ->
                curriculumState.value = bundle
                contentErrorState.value = null
            }.onFailure { err ->
                contentErrorState.value = err.message ?: "خطا در بارگذاری محتوای درسی"
            }

            withContext(Dispatchers.IO) {
                if (profileDao.getFirst() == null) {
                    val id = profileDao.insert(
                        LearnerProfileEntity(
                            nickname = "زبان‌آموز کوچولو",
                            avatarId = 0,
                        ),
                    )
                    container.settingsRepository.setActiveProfileId(id)
                }
            }
            isLoadingState.value = false
        }
    }

    fun playAudio(assetPath: String?, fallbackEn: String, slow: Boolean = false) {
        val useSlow = slow || uiState.value.settings.slowSpeechDefault
        container.audioEngine.playWordOrText(assetPath, fallbackEn, useSlow)
    }

    fun playSfx(kind: SfxKind) {
        container.audioEngine.playSfx(kind)
    }

    fun dismissBadgeBanner() {
        newlyUnlockedBadgeState.value = null
    }

    fun completeOnboarding(childName: String, avatarId: Int, language: UiLanguage) {
        viewModelScope.launch(Dispatchers.IO) {
            container.settingsRepository.setLanguage(language)
            val existing = uiState.value.activeProfile
            val cleanName = childName.trim().ifEmpty {
                if (language == UiLanguage.PERSIAN) "زبان‌آموز کوچولو" else "Little Explorer"
            }
            val profileId = if (existing != null) {
                profileDao.update(existing.copy(nickname = cleanName, avatarId = avatarId))
                existing.id
            } else {
                profileDao.insert(LearnerProfileEntity(nickname = cleanName, avatarId = avatarId))
            }
            container.settingsRepository.setActiveProfileId(profileId)
            container.settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun createProfile(name: String, avatarId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val cleanName = name.trim().take(24).ifEmpty { "کودک جدید" }
            val id = profileDao.insert(
                LearnerProfileEntity(
                    nickname = cleanName,
                    avatarId = avatarId,
                ),
            )
            container.settingsRepository.setActiveProfileId(id)
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            container.settingsRepository.setActiveProfileId(profileId)
        }
    }

    fun deleteProfile(profile: LearnerProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = uiState.value.profiles
            if (all.size <= 1) return@launch
            profileDao.deleteById(profile.id)
            lessonDao.clearForProfile(profile.id)
            wordDao.clearForProfile(profile.id)
            assessmentDao.clearForProfile(profile.id)
            achievementDao.clearForProfile(profile.id)
            val next = all.firstOrNull { it.id != profile.id }
            if (next != null) {
                container.settingsRepository.setActiveProfileId(next.id)
            }
        }
    }

    fun setLanguage(language: UiLanguage) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setThemeMode(mode) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        container.audioEngine.setSoundEnabled(enabled)
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setSoundEffects(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        container.audioEngine.setMusicEnabled(enabled)
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setMusicEnabled(enabled) }
    }

    fun setSlowSpeechDefault(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setSlowSpeechDefault(enabled) }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setReduceMotion(enabled) }
    }

    fun setTextScale(multiplier: Float) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setTextScale(multiplier) }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setDailyGoalMinutes(minutes) }
    }

    fun setMaxUnlockedUnitOrder(order: Int) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setMaxUnlockedUnitOrder(order) }
    }

    fun setParentPin(pin: String) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setParentPin(pin) }
    }

    fun clearParentPin() {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.clearParentPin() }
    }

    fun setDailyTimeLimitMinutes(minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setDailyTimeLimitMinutes(minutes) }
    }

    fun setQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setQuietHours(enabled, startHour, endHour) }
    }

    fun setLockGamesUntilDailyLesson(locked: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setLockGamesUntilDailyLesson(locked) }
    }

    fun recordExerciseAnswer(exercise: Exercise, isCorrect: Boolean) {
        val vocabId = exercise.targetVocabId
            ?: uiState.value.allVocab.firstOrNull {
                it.wordEn.equals(exercise.correctAnswerEn ?: exercise.correctAnswer, ignoreCase = true)
            }?.id
            ?: return
        recordVocabReview(vocabId = vocabId, unitId = exercise.unitId, isCorrect = isCorrect)
    }

    suspend fun submitPrivateFeedback(
        category: FeedbackCategory,
        title: String,
        description: String,
        screenContext: String,
    ): FeedbackDispatchResult {
        val draft = FeedbackReportEntity(
            category = category.name,
            title = title.trim(),
            description = description.trim(),
            screenContext = screenContext.trim(),
            appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            deviceSummary = PrivateFeedbackClient.buildAnonymousDeviceSummary(),
            status = FeedbackSyncStatus.QUEUED_OFFLINE.name,
        )
        val insertedId = withContext(Dispatchers.IO) { feedbackDao.insert(draft) }
        val saved = draft.copy(id = insertedId)
        val dispatch = PrivateFeedbackClient.sendPrivately(saved)
        withContext(Dispatchers.IO) {
            when (dispatch) {
                is FeedbackDispatchResult.SentPrivately -> {
                    feedbackDao.updateStatus(insertedId, FeedbackSyncStatus.SENT_PRIVATE.name, dispatch.reference)
                }
                is FeedbackDispatchResult.SavedLocally -> {
                    feedbackDao.updateStatus(insertedId, FeedbackSyncStatus.QUEUED_OFFLINE.name, "")
                }
            }
        }
        return dispatch
    }

    suspend fun retryFeedbackReport(report: FeedbackReportEntity): FeedbackDispatchResult {
        val dispatch = PrivateFeedbackClient.sendPrivately(report)
        withContext(Dispatchers.IO) {
            when (dispatch) {
                is FeedbackDispatchResult.SentPrivately -> {
                    feedbackDao.updateStatus(report.id, FeedbackSyncStatus.SENT_PRIVATE.name, dispatch.reference)
                }
                is FeedbackDispatchResult.SavedLocally -> {
                    feedbackDao.updateStatus(report.id, FeedbackSyncStatus.FAILED_RETRY.name, report.remoteReference)
                }
            }
        }
        return dispatch
    }

    fun deleteFeedbackReport(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { feedbackDao.deleteById(id) }
    }

    fun toggleFavoriteVocab(vocabId: String, unitId: String) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val current = wordDao.get(profile.id, vocabId)
                ?: WordProgressEntity(profileId = profile.id, wordId = vocabId, unitId = unitId)
            wordDao.upsert(current.copy(isFavorite = !current.isFavorite))
            refreshBadges(profile.id)
        }
    }

    fun recordVocabReview(vocabId: String, unitId: String, isCorrect: Boolean) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val current = wordDao.get(profile.id, vocabId)
            val updated = SpacedRepetitionEngine.recordReview(
                current = current,
                profileId = profile.id,
                wordId = vocabId,
                unitId = unitId,
                isCorrect = isCorrect,
            )
            wordDao.upsert(updated)
            if (isCorrect) {
                awardStars(profile.id, stars = 1, unitId = unitId)
            }
            refreshBadges(profile.id)
        }
    }

    fun recordLessonComplete(unitId: String, lessonId: String, scorePercent: Int) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val stars = QuizEvaluator.calculateStars(scorePercent, 100)
            val existing = lessonDao.get(profile.id, lessonId)
            lessonDao.upsert(
                LessonProgressEntity(
                    profileId = profile.id,
                    lessonId = lessonId,
                    unitId = unitId,
                    completed = true,
                    bestScorePercent = maxOf(existing?.bestScorePercent ?: 0, scorePercent),
                    starsEarned = maxOf(existing?.starsEarned ?: 0, stars),
                    attempts = (existing?.attempts ?: 0) + 1,
                    updatedAtMs = System.currentTimeMillis(),
                ),
            )
            val today = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
            container.settingsRepository.markLessonCompletedToday(today)
            awardStars(profile.id, stars = stars, unitId = unitId, lessonId = lessonId)
            refreshBadges(profile.id)
        }
    }

    fun recordAssessment(
        assessmentId: String,
        assessmentType: String,
        titleFa: String,
        correct: Int,
        total: Int,
    ) {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val starsOrShields = if (assessmentType == "STARTERS") {
                QuizEvaluator.calculateStartersShields(correct, total)
            } else {
                QuizEvaluator.calculateStars(correct, total)
            }
            assessmentDao.insert(
                AssessmentResultEntity(
                    profileId = profile.id,
                    assessmentId = assessmentId,
                    assessmentType = assessmentType,
                    titleFa = titleFa,
                    score = correct,
                    maxScore = total.coerceAtLeast(1),
                    starsOrShields = starsOrShields,
                ),
            )
            if (assessmentType in setOf("EXERCISE", "CHECKPOINT", "STARTERS")) {
                val today = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
                container.settingsRepository.markLessonCompletedToday(today)
            }
            awardStars(profile.id, stars = starsOrShields)
            refreshBadges(profile.id)
        }
    }

    fun recordGameComplete(gameType: EducationalGameType, unitId: String, score: Int, total: Int) {
        recordAssessment(
            assessmentId = "${gameType.id}_$unitId",
            assessmentType = "GAME",
            titleFa = gameType.titleFa,
            correct = score,
            total = total,
        )
    }

    fun resetActiveProfileProgress() {
        val profile = uiState.value.activeProfile ?: return
        viewModelScope.launch(Dispatchers.IO) {
            lessonDao.clearForProfile(profile.id)
            wordDao.clearForProfile(profile.id)
            assessmentDao.clearForProfile(profile.id)
            achievementDao.clearForProfile(profile.id)
            profileDao.update(profile.copy(totalStars = 0, streakDays = 1))
        }
    }

    private suspend fun awardStars(
        profileId: Long,
        stars: Int,
        unitId: String? = null,
        lessonId: String? = null,
    ) {
        val profile = profileDao.getById(profileId) ?: return
        val today = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
        val newStreak = GamificationEngine.calculateUpdatedStreak(
            currentStreak = profile.streakDays,
            lastActiveDayEpoch = profile.lastActiveDayEpoch,
            todayDayEpoch = today,
        )
        profileDao.update(
            profile.copy(
                totalStars = profile.totalStars + stars,
                streakDays = newStreak,
                lastActiveDayEpoch = today,
                lastUnitId = unitId ?: profile.lastUnitId,
                lastLessonId = lessonId ?: profile.lastLessonId,
            ),
        )
    }

    private suspend fun refreshBadges(profileId: Long) {
        val profile = profileDao.getById(profileId) ?: return
        val existing = achievementDao.getAllForProfile(profileId).map { it.badgeId }.toSet()
        val unlockedIds = GamificationEngine.evaluateUnlockedBadgeIds(
            totalStars = profile.totalStars,
            streakDays = profile.streakDays,
            lessons = lessonDao.getAllForProfile(profileId),
            words = wordDao.getAllForProfile(profileId),
            assessments = assessmentDao.getAllForProfile(profileId),
        )
        val newlyUnlocked = unlockedIds - existing
        if (newlyUnlocked.isNotEmpty()) {
            newlyUnlocked.forEach { badgeId ->
                achievementDao.insert(AchievementEntity(profileId = profileId, badgeId = badgeId))
            }
            val firstDef = GamificationEngine.allBadges.firstOrNull { it.id == newlyUnlocked.first() }
            if (firstDef != null) {
                newlyUnlockedBadgeState.value = firstDef
                container.audioEngine.playSfx(SfxKind.CELEBRATE)
            }
        }
    }

    private data class ProfileData(
        val lessons: Map<String, LessonProgressEntity> = emptyMap(),
        val words: Map<String, WordProgressEntity> = emptyMap(),
        val badges: Set<String> = emptySet(),
        val assessments: List<AssessmentResultEntity> = emptyList(),
    )

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(container) as T
        }
    }
}
