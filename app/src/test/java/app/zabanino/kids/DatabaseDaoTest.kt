package app.zabanino.kids

import androidx.test.core.app.ApplicationProvider
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import app.zabanino.kids.data.database.AchievementEntity
import app.zabanino.kids.data.database.AssessmentResultEntity
import app.zabanino.kids.data.database.FeedbackCategory
import app.zabanino.kids.data.database.FeedbackReportEntity
import app.zabanino.kids.data.database.FeedbackSyncStatus
import app.zabanino.kids.data.database.LearnerProfileEntity
import app.zabanino.kids.data.database.LessonProgressEntity
import app.zabanino.kids.data.database.ZabaninoDatabase
import app.zabanino.kids.data.database.WordMasteryState
import app.zabanino.kids.data.database.WordProgressEntity
import app.zabanino.kids.data.settings.AppSettings
import app.zabanino.kids.ui.state.AppUiState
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

    private lateinit var db: ZabaninoDatabase

    @Before
    fun setUp() {
        db = ZabaninoDatabase.createInMemory(ApplicationProvider.getApplicationContext())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun multiProfileAndProgressDaos_persistIndependentlyPerChild() = runTest {
        val today = java.time.LocalDate.now().toEpochDay()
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
        val nowMs = System.currentTimeMillis()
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
    fun roomMigrations_1To2And2To3_preserveLegacyProfileAndCreateExpectedColumns() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val callback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE `learner_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nickname` TEXT NOT NULL,
                        `avatarId` INTEGER NOT NULL,
                        `totalStars` INTEGER NOT NULL,
                        `streakDays` INTEGER NOT NULL,
                        `lastActiveDayEpoch` INTEGER NOT NULL,
                        `lastUnitId` TEXT NOT NULL,
                        `lastLessonId` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL
                    )""".trimIndent(),
                )
                db.execSQL(
                    "INSERT INTO `learner_profiles` (`id`,`nickname`,`avatarId`,`totalStars`,`streakDays`,`lastActiveDayEpoch`,`lastUnitId`,`lastLessonId`,`createdAtMs`) " +
                        "VALUES (7,'Aria',2,42,5,20000,'unit_03','unit_03_l2',123456789)",
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(callback)
                .build(),
        )
        try {
            val sqlite = helper.writableDatabase
            ZabaninoDatabase.MIGRATION_1_2.migrate(sqlite)
            sqlite.query(
                "SELECT `name` FROM `sqlite_master` WHERE `type`='table' AND `name`='feedback_reports'",
            ).use { cursor -> assertTrue("1→2 creates feedback outbox", cursor.moveToFirst()) }

            ZabaninoDatabase.MIGRATION_2_3.migrate(sqlite)
            val columns = mutableSetOf<String>()
            sqlite.query("PRAGMA table_info(`learner_profiles`)").use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) columns += cursor.getString(nameIndex)
            }
            assertTrue("2→3 adds age", "age" in columns)
            assertTrue("2→3 adds parent-created flag", "createdByParent" in columns)
            assertTrue("2→3 adds daily lesson date", "lastLessonCompletedDayEpoch" in columns)

            ZabaninoDatabase.MIGRATION_3_4.migrate(sqlite)
            val feedbackColumns = mutableSetOf<String>()
            sqlite.query("PRAGMA table_info(`feedback_reports`)").use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) feedbackColumns += cursor.getString(nameIndex)
            }
            assertTrue("3→4 adds private attachment path storage", "attachmentPaths" in feedbackColumns)

            sqlite.query("SELECT * FROM `learner_profiles` WHERE `id`=7").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Aria", cursor.getString(cursor.getColumnIndexOrThrow("nickname")))
                assertEquals(42, cursor.getInt(cursor.getColumnIndexOrThrow("totalStars")))
                assertEquals("unit_03", cursor.getString(cursor.getColumnIndexOrThrow("lastUnitId")))
                assertEquals(9, cursor.getInt(cursor.getColumnIndexOrThrow("age")))
                assertEquals(0, cursor.getInt(cursor.getColumnIndexOrThrow("createdByParent")))
                assertEquals(0L, cursor.getLong(cursor.getColumnIndexOrThrow("lastLessonCompletedDayEpoch")))
            }
        } finally {
            helper.close()
        }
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
                attachmentPaths = "[{\"filePath\":\"/app/files/feedback-attachments/a.png\",\"fileName\":\"a.png\",\"mimeType\":\"image/png\",\"sizeBytes\":8}]",
            ),
        )
        assertEquals(1, dao.observeAll().first().size)
        assertEquals(
            FeedbackSyncStatus.QUEUED_OFFLINE.name,
            dao.getAll().first().status,
        )
        assertTrue(dao.getAll().first().attachmentPaths.contains("a.png"))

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
