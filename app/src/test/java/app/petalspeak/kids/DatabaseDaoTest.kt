package app.petalspeak.kids

import androidx.test.core.app.ApplicationProvider
import app.petalspeak.kids.data.database.AchievementEntity
import app.petalspeak.kids.data.database.AssessmentResultEntity
import app.petalspeak.kids.data.database.FeedbackCategory
import app.petalspeak.kids.data.database.FeedbackReportEntity
import app.petalspeak.kids.data.database.FeedbackSyncStatus
import app.petalspeak.kids.data.database.LearnerProfileEntity
import app.petalspeak.kids.data.database.LessonProgressEntity
import app.petalspeak.kids.data.database.PetalSpeakDatabase
import app.petalspeak.kids.data.database.WordMasteryState
import app.petalspeak.kids.data.database.WordProgressEntity
import app.petalspeak.kids.data.settings.AppSettings
import app.petalspeak.kids.ui.state.AppUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseDaoTest {

    private lateinit var db: PetalSpeakDatabase

    @Before
    fun setUp() {
        db = PetalSpeakDatabase.createInMemory(ApplicationProvider.getApplicationContext())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun multiProfileAndProgressDaos_persistIndependentlyPerChild() = runTest {
        val today = 20_785L
        val p1 = db.profileDao().insert(
            LearnerProfileEntity(
                nickname = "آریا",
                age = 9,
                avatarId = 0,
                createdByParent = true,
                totalStars = 30,
                lastLessonCompletedDayEpoch = today,
            ),
        )
        val p2 = db.profileDao().insert(
            LearnerProfileEntity(
                nickname = "سارا",
                age = 8,
                avatarId = 2,
                createdByParent = false,
                totalStars = 0,
                lastLessonCompletedDayEpoch = 0L,
            ),
        )

        val profiles = db.profileDao().observeAll().first()
        assertEquals(2, profiles.size)
        assertTrue(profiles.first { it.id == p1 }.createdByParent)
        assertFalse(profiles.first { it.id == p2 }.createdByParent)
        assertEquals(8, profiles.first { it.id == p2 }.age)

        db.wordProgressDao().upsert(
            WordProgressEntity(profileId = p1, wordId = "u1_v1", unitId = "unit_01", masteryState = WordMasteryState.MASTERED.name, isFavorite = true),
        )
        db.lessonProgressDao().upsert(
            LessonProgressEntity(profileId = p1, lessonId = "u1_l1", unitId = "unit_01", completed = true, bestScorePercent = 95, starsEarned = 3),
        )
        db.assessmentDao().insert(
            AssessmentResultEntity(profileId = p1, assessmentId = "checkpoint_01", assessmentType = "CHECKPOINT", titleFa = "ارزیابی ۱", score = 9, maxScore = 10, starsOrShields = 3),
        )
        db.achievementDao().insert(AchievementEntity(profileId = p1, badgeId = "first_step"))

        // Strict isolation: Profile 2 sees ZERO of Profile 1's words, lessons, assessments, or badges
        assertNotNull(db.wordProgressDao().get(p1, "u1_v1"))
        assertNull(db.wordProgressDao().get(p2, "u1_v1"))
        assertEquals(1, db.lessonProgressDao().observeForProfile(p1).first().size)
        assertEquals(0, db.lessonProgressDao().observeForProfile(p2).first().size)
        assertEquals(1, db.assessmentDao().observeForProfile(p1).first().size)
        assertEquals(0, db.assessmentDao().observeForProfile(p2).first().size)
        assertEquals(1, db.achievementDao().observeForProfile(p1).first().size)
        assertEquals(0, db.achievementDao().observeForProfile(p2).first().size)

        // Per-profile aggregate summary queries match exact per-child counts
        val masteredCounts = db.wordProgressDao().observeMasteredCountsByProfile().first().associate { it.profileId to it.count }
        val lessonCounts = db.lessonProgressDao().observeCompletedCountsByProfile().first().associate { it.profileId to it.count }
        val badgeCounts = db.achievementDao().observeBadgeCountsByProfile().first().associate { it.profileId to it.count }
        assertEquals(1, masteredCounts[p1])
        assertNull(masteredCounts[p2])
        assertEquals(1, lessonCounts[p1])
        assertNull(lessonCounts[p2])
        assertEquals(1, badgeCounts[p1])
        assertNull(badgeCounts[p2])

        // Strict isolation for daily-lesson game lock (Profile 1 unlocked today; Profile 2 still locked!)
        val nowMs = today * 24L * 60L * 60L * 1000L + 1000L
        val lockedSettings = AppSettings(lockGamesUntilDailyLesson = true)
        val p1State = AppUiState(settings = lockedSettings, activeProfile = db.profileDao().getById(p1))
        val p2State = AppUiState(settings = lockedSettings, activeProfile = db.profileDao().getById(p2))
        assertFalse(p1State.isGamesLockedToday(nowMs))
        assertTrue(p2State.isGamesLockedToday(nowMs))

        // Parent removes child-created profile p2 + clears all child data -> p1 remains 100% intact
        db.wordProgressDao().upsert(
            WordProgressEntity(profileId = p2, wordId = "u1_v2", unitId = "unit_01", masteryState = WordMasteryState.LEARNING.name),
        )
        db.lessonProgressDao().clearForProfile(p2)
        db.wordProgressDao().clearForProfile(p2)
        db.assessmentDao().clearForProfile(p2)
        db.achievementDao().clearForProfile(p2)
        db.profileDao().deleteById(p2)

        assertEquals(1, db.profileDao().getAll().size)
        assertNull(db.profileDao().getById(p2))
        assertEquals(0, db.wordProgressDao().getAllForProfile(p2).size)
        assertNotNull(db.wordProgressDao().get(p1, "u1_v1"))
        assertEquals(1, db.lessonProgressDao().getAllForProfile(p1).size)
        assertEquals(1, db.achievementDao().getAllForProfile(p1).size)
    }

    @Test
    fun feedbackReportDao_persistsPrivateOutboxAndStatusTransitions() = runTest {
        val dao = db.feedbackReportDao()
        val id = dao.insert(
            FeedbackReportEntity(
                category = FeedbackCategory.BUG_REPORT.name,
                title = "Unit 3 sound check",
                description = "Audio button works great after retry.",
                screenContext = "Unit 3",
                appVersion = "3.0.0",
                deviceSummary = "Android 14",
            ),
        )
        assertEquals(1, dao.observeAll().first().size)
        assertEquals(
            FeedbackSyncStatus.QUEUED_OFFLINE.name,
            dao.getAll().first().status,
        )

        dao.updateStatus(
            id = id,
            status = FeedbackSyncStatus.SENT_PRIVATE.name,
            remoteRef = "ZBN-42",
        )
        val updated = dao.getAll().first()
        assertEquals(FeedbackSyncStatus.SENT_PRIVATE.name, updated.status)
        assertEquals("ZBN-42", updated.remoteReference)

        dao.deleteById(id)
        assertEquals(0, dao.getAll().size)
    }
}
