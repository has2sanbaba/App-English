package app.zabanino.kids.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.zabanino.kids.BuildConfig
import app.zabanino.kids.core.audio.SfxKind
import app.zabanino.kids.core.network.FeedbackAttachmentSelection
import app.zabanino.kids.core.network.FeedbackAttachmentStorage
import app.zabanino.kids.core.network.FeedbackDispatchResult
import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.core.security.ParentGateCrypto
import app.zabanino.kids.data.database.AchievementEntity
import app.zabanino.kids.data.database.AssessmentResultEntity
import app.zabanino.kids.data.database.FeedbackCategory
import app.zabanino.kids.data.database.FeedbackReportEntity
import app.zabanino.kids.data.database.FeedbackSyncStatus
import app.zabanino.kids.data.database.LearnerProfileEntity
import app.zabanino.kids.data.database.LessonProgressEntity
import app.zabanino.kids.data.database.WordMasteryState
import app.zabanino.kids.data.database.WordProgressEntity
import app.zabanino.kids.data.model.CurriculumBundle
import app.zabanino.kids.data.model.LearningSeriesCatalog
import app.zabanino.kids.data.model.EducationalGameType
import app.zabanino.kids.data.model.Exercise
import app.zabanino.kids.data.model.UnitContent
import app.zabanino.kids.data.model.VocabularyItem
import app.zabanino.kids.data.settings.AppSettings
import app.zabanino.kids.data.settings.ThemeMode
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.domain.exercisegenerator.QuizEvaluator
import app.zabanino.kids.domain.gamification.BadgeDefinition
import app.zabanino.kids.domain.gamification.GamificationEngine
import app.zabanino.kids.domain.spacedrepetition.SpacedRepetitionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun localEpochDay(nowMs: Long = System.currentTimeMillis()): Long {
    val localDate = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
    val utcMidnight = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localDate.get(java.util.Calendar.YEAR),
            localDate.get(java.util.Calendar.MONTH),
            localDate.get(java.util.Calendar.DAY_OF_MONTH),
            0,
            0,
            0,
        )
    }
    return Math.floorDiv(utcMidnight.timeInMillis, 24L * 60L * 60L * 1000L)
}

data class LearningSeriesCatalogUiState(
    val isLoading: Boolean = true,
    val catalog: LearningSeriesCatalog? = null,
    val error: String? = null,
)

data class ProfileSummaryStats(
    val masteredWords: Int = 0,
    val completedLessons: Int = 0,
    val badgeCount: Int = 0,
)

data class AppUiState(
    val isLoading: Boolean = true,
    val contentError: String? = null,
    val curriculum: CurriculumBundle? = null,
    val settings: AppSettings = AppSettings(),
    val profiles: List<LearnerProfileEntity> = emptyList(),
    val activeProfile: LearnerProfileEntity? = null,
    val profileSummaries: Map<Long, ProfileSummaryStats> = emptyMap(),
    val lessonProgress: Map<String, LessonProgressEntity> = emptyMap(),
    val wordProgress: Map<String, WordProgressEntity> = emptyMap(),
    val achievements: Set<String> = emptySet(),
    val recentAssessments: List<AssessmentResultEntity> = emptyList(),
    val newlyUnlockedBadge: BadgeDefinition? = null,
    val feedbackReports: List<FeedbackReportEntity> = emptyList(),
) {
    val allUnits: List<UnitContent>
        get() = curriculum?.units ?: emptyList()

    /** Units currently accessible under Parental Unit Pacing (`maxUnlockedUnitOrder`). */
    val unlockedUnits: List<UnitContent>
        get() = allUnits.filter { it.unitNumber <= settings.maxUnlockedUnitOrder }
            .ifEmpty { allUnits.take(1) }

    fun isUnitLocked(unitId: String): Boolean {
        val unit = allUnits.firstOrNull { it.id == unitId } ?: return false
        return unit.unitNumber > settings.maxUnlockedUnitOrder
    }

    /** True when Bedtime Quiet Hours are enabled and [currentHour] falls inside the quiet window. */
    fun isInQuietHours(
        currentHour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
    ): Boolean {
        if (!settings.quietHoursEnabled) return false
        return ParentGateCrypto.isWithinQuietHours(
            currentHour = currentHour,
            startHour = settings.quietHoursStartHour,
            endHour = settings.quietHoursEndHour,
        )
    }

    /** True when the parent-configured daily screen-time limit has been reached today. */
    fun isDailyTimeLimitReached(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (settings.dailyTimeLimitMinutes <= 0) return false
        val today = localEpochDay(nowMs)
        if (settings.todayUsageDayEpoch != today) return false
        return settings.todayUsageSeconds >= settings.dailyTimeLimitMinutes * 60
    }

    val allVocab: List<VocabularyItem>
        get() = allUnits.flatMap { it.vocabulary }

    fun summaryFor(profileId: Long): ProfileSummaryStats {
        return profileSummaries[profileId] ?: ProfileSummaryStats()
    }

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

    /**
     * Strictly per-profile daily game lock check so one child's completed lesson
     * never leaks into or unlocks another sibling's profile.
     */
    fun isGamesLockedToday(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!settings.lockGamesUntilDailyLesson) return false
        val today = localEpochDay(nowMs)
        val profileDay = activeProfile?.lastLessonCompletedDayEpoch ?: 0L
        return profileDay != today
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
    private val mutableSeriesCatalogState = MutableStateFlow(LearningSeriesCatalogUiState())
    val seriesCatalogState: StateFlow<LearningSeriesCatalogUiState> = mutableSeriesCatalogState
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

    private val profileSummariesFlow = combine(
        wordDao.observeMasteredCountsByProfile(),
        lessonDao.observeCompletedCountsByProfile(),
        achievementDao.observeBadgeCountsByProfile(),
    ) { masteredRows, lessonRows, badgeRows ->
        val wordMap = masteredRows.associate { it.profileId to it.count }
        val lessonMap = lessonRows.associate { it.profileId to it.count }
        val badgeMap = badgeRows.associate { it.profileId to it.count }
        val allIds = (wordMap.keys + lessonMap.keys + badgeMap.keys)
        allIds.associateWith { id ->
            ProfileSummaryStats(
                masteredWords = wordMap[id] ?: 0,
                completedLessons = lessonMap[id] ?: 0,
                badgeCount = badgeMap[id] ?: 0,
            )
        }
    }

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
        profileSummariesFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val loading = values[0] as Boolean
        val error = values[1] as String?
        val curriculum = values[2] as CurriculumBundle?
        val settings = values[3] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val profiles = values[4] as List<LearnerProfileEntity>
        val activeProfile = values[5] as LearnerProfileEntity?
        val profileData = values[6] as ProfileData
        val unlockedBadge = values[7] as BadgeDefinition?
        @Suppress("UNCHECKED_CAST")
        val feedbackReports = values[8] as List<FeedbackReportEntity>
        @Suppress("UNCHECKED_CAST")
        val profileSummaries = values[9] as Map<Long, ProfileSummaryStats>

        AppUiState(
            isLoading = loading,
            contentError = error,
            curriculum = curriculum,
            settings = settings,
            profiles = profiles,
            activeProfile = activeProfile,
            profileSummaries = profileSummaries,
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
        settingsFlow.onEach { settings ->
            container.audioEngine.setSoundEnabled(settings.soundEffectsEnabled)
        }.launchIn(viewModelScope)
        loadCurriculumAndEnsureProfile()
        loadLearningSeriesCatalog()
    }

    /** Loads the independently bundled course selected from the learning-series library. */
    fun selectLearningPack(manifestPath: String) {
        if (manifestPath.isBlank() || manifestPath.startsWith("/") || manifestPath.split('/').any { it == ".." || it == "." || it.isBlank() }) return
        viewModelScope.launch {
            runCatching { container.contentRepository.loadCurriculum(manifestPath) }
                .onSuccess { bundle ->
                    container.settingsRepository.setActiveLearningManifestPath(manifestPath)
                    curriculumState.value = bundle
                    contentErrorState.value = null
                }
                .onFailure { error ->
                    contentErrorState.value = error.message ?: "Failed to load the selected learning pack."
                }
        }
    }

    private fun loadLearningSeriesCatalog() {
        viewModelScope.launch(Dispatchers.IO) {
            mutableSeriesCatalogState.value = LearningSeriesCatalogUiState(isLoading = true)
            runCatching {
                val repository = container.learningSeriesCatalogRepository
                val catalog = repository.load()
                val report = repository.validate(catalog)
                check(report.isValid) { report.errors.joinToString("; ") }
                catalog
            }.onSuccess { catalog ->
                mutableSeriesCatalogState.value = LearningSeriesCatalogUiState(
                    isLoading = false,
                    catalog = catalog,
                )
            }.onFailure { error ->
                mutableSeriesCatalogState.value = LearningSeriesCatalogUiState(
                    isLoading = false,
                    error = error.message ?: "Failed to load learning series catalog.",
                )
            }
        }
    }

    private fun loadCurriculumAndEnsureProfile() {
        viewModelScope.launch {
            isLoadingState.value = true
            runCatching {
                val selectedManifest = settingsFlow.first().activeLearningManifestPath
                container.contentRepository.loadCurriculum(selectedManifest)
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
                            age = 9,
                            avatarId = 0,
                            createdByParent = false,
                        ),
                    )
                    container.settingsRepository.setActiveProfileId(id)
                }
            }
            isLoadingState.value = false
        }
    }

    /** Playback is normal by default; callers must explicitly request the slower pronunciation. */
    fun playAudio(assetPath: String?, fallbackEn: String) {
        playAudio(assetPath, fallbackEn, slow = false)
    }

    fun playAudio(assetPath: String?, fallbackEn: String, slow: Boolean) {
        container.audioEngine.playWordOrText(assetPath, fallbackEn, slow)
    }

    fun stopAudio() {
        container.audioEngine.stopAll()
    }

    fun playSfx(kind: SfxKind) {
        container.audioEngine.playSfx(kind)
    }

    fun dismissBadgeBanner() {
        newlyUnlockedBadgeState.value = null
    }

    fun completeOnboarding(
        childName: String,
        avatarId: Int,
        language: UiLanguage,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            container.settingsRepository.setLanguage(language)
            val existing = uiState.value.activeProfile ?: profileDao.getFirst()
            val cleanName = childName.trim().take(24).ifEmpty {
                if (language == UiLanguage.PERSIAN) "زبان‌آموز کوچولو" else "Little Explorer"
            }
            val profileId = if (existing != null) {
                profileDao.update(existing.copy(nickname = cleanName, avatarId = avatarId))
                existing.id
            } else {
                profileDao.insert(
                    LearnerProfileEntity(
                        nickname = cleanName,
                        avatarId = avatarId,
                        createdByParent = false,
                    ),
                )
            }
            container.settingsRepository.setActiveProfileId(profileId)
            container.settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun createProfile(
        name: String,
        avatarId: Int,
        createdByParent: Boolean = false,
        switchImmediately: Boolean = true,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val isEn = uiState.value.settings.language == UiLanguage.ENGLISH
            val cleanName = name.trim().take(24).ifEmpty {
                if (isEn) "New Explorer" else "کودک جدید"
            }
            val id = profileDao.insert(
                LearnerProfileEntity(
                    nickname = cleanName,
                    avatarId = avatarId.coerceIn(0, 5),
                    createdByParent = createdByParent,
                    totalStars = 0,
                    streakDays = 1,
                    lastActiveDayEpoch = 0L,
                    lastLessonCompletedDayEpoch = 0L,
                    lastUnitId = "welcome",
                    lastLessonId = "welcome_l1",
                ),
            )
            if (switchImmediately) {
                container.settingsRepository.setActiveProfileId(id)
            }
        }
    }

    fun updateProfile(
        profileId: Long,
        name: String,
        avatarId: Int,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = profileDao.getById(profileId) ?: return@launch
            val cleanName = name.trim().take(24).ifEmpty { existing.nickname }
            profileDao.update(
                existing.copy(
                    nickname = cleanName,
                    avatarId = avatarId.coerceIn(0, 5),
                ),
            )
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            if (profileDao.getById(profileId) != null) {
                container.settingsRepository.setActiveProfileId(profileId)
            }
        }
    }

    /**
     * Permanently removes a profile and ALL of its isolated learning data
     * (lessons, words, assessments, badges), keeping all other profiles intact.
     * Refuses to remove the sole remaining profile.
     */
    fun deleteProfile(profile: LearnerProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = profileDao.getAll()
            if (all.size <= 1) return@launch
            lessonDao.clearForProfile(profile.id)
            wordDao.clearForProfile(profile.id)
            assessmentDao.clearForProfile(profile.id)
            achievementDao.clearForProfile(profile.id)
            profileDao.deleteById(profile.id)
            val activeId = uiState.value.activeProfile?.id
            if (activeId == null || activeId == profile.id) {
                val next = all.firstOrNull { it.id != profile.id }
                if (next != null) {
                    container.settingsRepository.setActiveProfileId(next.id)
                }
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

    fun setParentPin(pin: String, recoveryAnswer: String) {
        viewModelScope.launch(Dispatchers.IO) { container.settingsRepository.setParentPin(pin, recoveryAnswer) }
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

    fun recordUsageSeconds(deltaSeconds: Int, nowMs: Long = System.currentTimeMillis()) {
        if (deltaSeconds <= 0) return
        val today = localEpochDay(nowMs)
        viewModelScope.launch(Dispatchers.IO) {
            container.settingsRepository.addUsageSeconds(deltaSeconds, today)
        }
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
        attachments: List<FeedbackAttachmentSelection> = emptyList(),
    ): FeedbackDispatchResult {
        val storedAttachments = withContext(Dispatchers.IO) {
            FeedbackAttachmentStorage.copySelectionsToPrivateStorage(container.applicationContext, attachments)
        }
        val draft = FeedbackReportEntity(
            category = category.name,
            title = title.trim(),
            description = description.trim(),
            screenContext = screenContext.trim(),
            appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            deviceSummary = PrivateFeedbackClient.buildAnonymousDeviceSummary(),
            status = FeedbackSyncStatus.QUEUED_OFFLINE.name,
            attachmentPaths = FeedbackAttachmentStorage.encode(storedAttachments),
        )
        val insertedId = withContext(Dispatchers.IO) { feedbackDao.insert(draft) }
        val saved = draft.copy(id = insertedId)
        val dispatch = PrivateFeedbackClient.sendPrivately(saved, context = container.applicationContext)
        withContext(Dispatchers.IO) {
            when (dispatch) {
                is FeedbackDispatchResult.SentPrivately -> {
                    feedbackDao.updateStatus(insertedId, FeedbackSyncStatus.SENT_PRIVATE.name, dispatch.reference)
                    FeedbackAttachmentStorage.deletePrivateCopies(container.applicationContext, storedAttachments)
                    feedbackDao.clearAttachmentPaths(insertedId)
                }
                is FeedbackDispatchResult.SavedLocally -> {
                    feedbackDao.updateStatus(insertedId, FeedbackSyncStatus.QUEUED_OFFLINE.name, "")
                }
            }
        }
        return dispatch
    }

    suspend fun retryFeedbackReport(report: FeedbackReportEntity): FeedbackDispatchResult {
        val dispatch = PrivateFeedbackClient.sendPrivately(report, context = container.applicationContext)
        withContext(Dispatchers.IO) {
            when (dispatch) {
                is FeedbackDispatchResult.SentPrivately -> {
                    feedbackDao.updateStatus(report.id, FeedbackSyncStatus.SENT_PRIVATE.name, dispatch.reference)
                    FeedbackAttachmentStorage.deleteFromEncoded(container.applicationContext, report.attachmentPaths)
                    feedbackDao.clearAttachmentPaths(report.id)
                }
                is FeedbackDispatchResult.SavedLocally -> {
                    feedbackDao.updateStatus(report.id, FeedbackSyncStatus.FAILED_RETRY.name, report.remoteReference)
                }
            }
        }
        return dispatch
    }

    fun deleteFeedbackReport(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            feedbackDao.getById(id)?.let { report ->
                FeedbackAttachmentStorage.deleteFromEncoded(container.applicationContext, report.attachmentPaths)
            }
            feedbackDao.deleteById(id)
        }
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
            val today = localEpochDay()
            container.settingsRepository.markLessonCompletedToday(today)
            awardStars(
                profileId = profile.id,
                stars = stars,
                unitId = unitId,
                lessonId = lessonId,
                markDailyLessonCompleted = true,
            )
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
            val countsAsDailyLesson = assessmentType in setOf("EXERCISE", "CHECKPOINT", "STARTERS")
            if (countsAsDailyLesson) {
                val today = localEpochDay()
                container.settingsRepository.markLessonCompletedToday(today)
            }
            awardStars(
                profileId = profile.id,
                stars = starsOrShields,
                markDailyLessonCompleted = countsAsDailyLesson,
            )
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

    fun resetProfileProgress(profileId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = profileDao.getById(profileId) ?: return@launch
            lessonDao.clearForProfile(profile.id)
            wordDao.clearForProfile(profile.id)
            assessmentDao.clearForProfile(profile.id)
            achievementDao.clearForProfile(profile.id)
            profileDao.update(
                profile.copy(
                    totalStars = 0,
                    streakDays = 1,
                    lastActiveDayEpoch = 0L,
                    lastLessonCompletedDayEpoch = 0L,
                    lastUnitId = "welcome",
                    lastLessonId = "welcome_l1",
                ),
            )
        }
    }

    fun resetActiveProfileProgress() {
        val profile = uiState.value.activeProfile ?: return
        resetProfileProgress(profile.id)
    }

    private suspend fun awardStars(
        profileId: Long,
        stars: Int,
        unitId: String? = null,
        lessonId: String? = null,
        markDailyLessonCompleted: Boolean = false,
    ) {
        val profile = profileDao.getById(profileId) ?: return
        val today = localEpochDay()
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
                lastLessonCompletedDayEpoch = if (markDailyLessonCompleted) today else profile.lastLessonCompletedDayEpoch,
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
