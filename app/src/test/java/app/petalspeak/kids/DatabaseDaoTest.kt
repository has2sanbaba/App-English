package app.petalspeak.kids

import androidx.test.core.app.ApplicationProvider
import app.petalspeak.kids.data.database.AchievementEntity
import app.petalspeak.kids.data.database.AssessmentResultEntity
import app.petalspeak.kids.data.database.LearnerProfileEntity
import app.petalspeak.kids.data.database.LessonProgressEntity
import app.petalspeak.kids.data.database.PetalSpeakDatabase
import app.petalspeak.kids.data.database.WordMasteryState
import app.petalspeak.kids.data.database.WordProgressEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
        val p1 = db.profileDao().insert(LearnerProfileEntity(nickname = "آریا", avatarId = 0))
        val p2 = db.profileDao().insert(LearnerProfileEntity(nickname = "سارا", avatarId = 2))

        val profiles = db.profileDao().observeAll().first()
        assertEquals(2, profiles.size)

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

        assertNotNull(db.wordProgressDao().get(p1, "u1_v1"))
        assertNull(db.wordProgressDao().get(p2, "u1_v1"))

        assertEquals(1, db.lessonProgressDao().observeForProfile(p1).first().size)
        assertEquals(0, db.lessonProgressDao().observeForProfile(p2).first().size)
        assertEquals(1, db.assessmentDao().observeForProfile(p1).first().size)
        assertEquals(1, db.achievementDao().observeForProfile(p1).first().size)

        db.profileDao().deleteById(p2)
        assertEquals(1, db.profileDao().observeAll().first().size)
    }

    @Test
    fun feedbackReportDao_persistsPrivateOutboxAndStatusTransitions() = runTest {
        val dao = db.feedbackReportDao()
        val id = dao.insert(
            app.petalspeak.kids.data.database.FeedbackReportEntity(
                category = app.petalspeak.kids.data.database.FeedbackCategory.BUG_REPORT.name,
                title = "Unit 3 sound check",
                description = "Audio button works great after retry.",
                screenContext = "Unit 3",
                appVersion = "3.0.0",
                deviceSummary = "Android 14",
            ),
        )
        assertEquals(1, dao.observeAll().first().size)
        assertEquals(
            app.petalspeak.kids.data.database.FeedbackSyncStatus.QUEUED_OFFLINE.name,
            dao.getAll().first().status,
        )

        dao.updateStatus(
            id = id,
            status = app.petalspeak.kids.data.database.FeedbackSyncStatus.SENT_PRIVATE.name,
            remoteRef = "ZBN-42",
        )
        val updated = dao.getAll().first()
        assertEquals(app.petalspeak.kids.data.database.FeedbackSyncStatus.SENT_PRIVATE.name, updated.status)
        assertEquals("ZBN-42", updated.remoteReference)

        dao.deleteById(id)
        assertEquals(0, dao.getAll().size)
    }
}
