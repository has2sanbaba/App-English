package app.zabanino.kids.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WordMasteryState {
    NEW,
    LEARNING,
    PRACTICING,
    ALMOST_MASTERED,
    MASTERED,
    NEEDS_REVIEW,
}

@Entity(tableName = "learner_profiles")
data class LearnerProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nickname: String,
    val age: Int = 9,
    val avatarId: Int = 0,
    val createdByParent: Boolean = false,
    val totalStars: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDayEpoch: Long = 0L,
    val lastLessonCompletedDayEpoch: Long = 0L,
    val lastUnitId: String = "welcome",
    val lastLessonId: String = "welcome_l1",
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "word_progress",
    primaryKeys = ["profileId", "wordId"],
)
data class WordProgressEntity(
    val profileId: Long,
    val wordId: String,
    val unitId: String,
    val masteryState: String = WordMasteryState.NEW.name,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val streak: Int = 0,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val nextReviewEpochMs: Long = 0L,
    val lastReviewedEpochMs: Long = 0L,
    val isFavorite: Boolean = false,
    val reviewLater: Boolean = false,
    val avgResponseMs: Long = 0L,
) {
    fun stateEnum(): WordMasteryState =
        runCatching { WordMasteryState.valueOf(masteryState) }.getOrDefault(WordMasteryState.NEW)
}

@Entity(
    tableName = "lesson_progress",
    primaryKeys = ["profileId", "lessonId"],
)
data class LessonProgressEntity(
    val profileId: Long,
    val lessonId: String,
    val unitId: String,
    val completed: Boolean = false,
    val bestScorePercent: Int = 0,
    val starsEarned: Int = 0,
    val attempts: Int = 0,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "assessment_results")
data class AssessmentResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val assessmentId: String,
    val assessmentType: String, // UNIT_TEST, CHECKPOINT, STARTERS, GAME, EXERCISE
    val titleFa: String,
    val score: Int,
    val maxScore: Int,
    val starsOrShields: Int,
    val weakTopicsCsv: String = "",
    val completedAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "achievements",
    primaryKeys = ["profileId", "badgeId"],
)
data class AchievementEntity(
    val profileId: Long,
    val badgeId: String,
    val unlockedAtMs: Long = System.currentTimeMillis(),
)

enum class FeedbackCategory {
    BUG_REPORT,
    FEATURE_SUGGESTION,
    CONTENT_CORRECTION,
    UI_IMPROVEMENT,
}

enum class FeedbackSyncStatus {
    QUEUED_OFFLINE,
    SENT_PRIVATE,
    FAILED_RETRY,
}

@Entity(tableName = "feedback_reports")
data class FeedbackReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String = FeedbackCategory.BUG_REPORT.name,
    val title: String,
    val description: String,
    val screenContext: String = "",
    val appVersion: String = "",
    val deviceSummary: String = "",
    val status: String = FeedbackSyncStatus.QUEUED_OFFLINE.name,
    val remoteReference: String = "",
    @ColumnInfo(defaultValue = "'[]'")
    val attachmentPaths: String = "[]",
    val createdAtMs: Long = System.currentTimeMillis(),
)
