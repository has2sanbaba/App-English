package app.zabanino.kids.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class ProfileCountRow(
    val profileId: Long,
    val count: Int,
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM learner_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<LearnerProfileEntity>>

    @Query("SELECT * FROM learner_profiles ORDER BY id ASC")
    suspend fun getAll(): List<LearnerProfileEntity>

    @Query("SELECT * FROM learner_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): LearnerProfileEntity?

    @Query("SELECT * FROM learner_profiles ORDER BY id ASC LIMIT 1")
    suspend fun getFirst(): LearnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: LearnerProfileEntity): Long

    @Update
    suspend fun update(profile: LearnerProfileEntity)

    @Query("DELETE FROM learner_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM learner_profiles")
    suspend fun clearAll()
}

@Dao
interface WordProgressDao {
    @Query("SELECT * FROM word_progress WHERE profileId = :profileId")
    fun observeForProfile(profileId: Long): Flow<List<WordProgressEntity>>

    @Query(
        "SELECT profileId, COUNT(*) AS count FROM word_progress " +
            "WHERE masteryState IN ('ALMOST_MASTERED', 'MASTERED') GROUP BY profileId",
    )
    fun observeMasteredCountsByProfile(): Flow<List<ProfileCountRow>>

    @Query("SELECT * FROM word_progress WHERE profileId = :profileId AND wordId = :wordId LIMIT 1")
    suspend fun get(profileId: Long, wordId: String): WordProgressEntity?

    @Query("SELECT * FROM word_progress WHERE profileId = :profileId")
    suspend fun getAllForProfile(profileId: Long): List<WordProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WordProgressEntity)

    @Query("DELETE FROM word_progress WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: Long)

    @Query("DELETE FROM word_progress")
    suspend fun clearAll()
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId")
    fun observeForProfile(profileId: Long): Flow<List<LessonProgressEntity>>

    @Query(
        "SELECT profileId, COUNT(*) AS count FROM lesson_progress " +
            "WHERE completed = 1 GROUP BY profileId",
    )
    fun observeCompletedCountsByProfile(): Flow<List<ProfileCountRow>>

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId")
    suspend fun getAllForProfile(profileId: Long): List<LessonProgressEntity>

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId AND lessonId = :lessonId LIMIT 1")
    suspend fun get(profileId: Long, lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LessonProgressEntity)

    @Query("DELETE FROM lesson_progress WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: Long)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAll()
}

@Dao
interface AssessmentDao {
    @Query("SELECT * FROM assessment_results WHERE profileId = :profileId ORDER BY completedAtMs DESC")
    fun observeForProfile(profileId: Long): Flow<List<AssessmentResultEntity>>

    @Query("SELECT * FROM assessment_results WHERE profileId = :profileId ORDER BY completedAtMs DESC")
    suspend fun getAllForProfile(profileId: Long): List<AssessmentResultEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: AssessmentResultEntity): Long

    @Query("DELETE FROM assessment_results WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: Long)

    @Query("DELETE FROM assessment_results")
    suspend fun clearAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements WHERE profileId = :profileId ORDER BY unlockedAtMs DESC")
    fun observeForProfile(profileId: Long): Flow<List<AchievementEntity>>

    @Query("SELECT profileId, COUNT(*) AS count FROM achievements GROUP BY profileId")
    fun observeBadgeCountsByProfile(): Flow<List<ProfileCountRow>>

    @Query("SELECT * FROM achievements WHERE profileId = :profileId ORDER BY unlockedAtMs DESC")
    suspend fun getAllForProfile(profileId: Long): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(achievement: AchievementEntity)

    @Query("DELETE FROM achievements WHERE profileId = :profileId")
    suspend fun clearForProfile(profileId: Long)

    @Query("DELETE FROM achievements")
    suspend fun clearAll()
}

@Dao
interface FeedbackReportDao {
    @Query("SELECT * FROM feedback_reports ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<FeedbackReportEntity>>

    @Query("SELECT * FROM feedback_reports ORDER BY createdAtMs DESC")
    suspend fun getAll(): List<FeedbackReportEntity>

    @Query("SELECT * FROM feedback_reports WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FeedbackReportEntity?

    @Query("UPDATE feedback_reports SET attachmentPaths = '[]' WHERE id = :id")
    suspend fun clearAttachmentPaths(id: Long)

    @Query("UPDATE feedback_reports SET attachmentPaths = :paths WHERE id = :id")
    suspend fun updateAttachmentPaths(id: Long, paths: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: FeedbackReportEntity): Long

    @Query("UPDATE feedback_reports SET status = :status, remoteReference = :remoteRef WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, remoteRef: String)

    @Query("DELETE FROM feedback_reports WHERE id = :id")
    suspend fun deleteById(id: Long)
}
