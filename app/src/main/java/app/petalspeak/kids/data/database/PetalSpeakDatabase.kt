package app.petalspeak.kids.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LearnerProfileEntity::class,
        WordProgressEntity::class,
        LessonProgressEntity::class,
        AssessmentResultEntity::class,
        AchievementEntity::class,
        FeedbackReportEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class PetalSpeakDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun wordProgressDao(): WordProgressDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun assessmentDao(): AssessmentDao
    abstract fun achievementDao(): AchievementDao
    abstract fun feedbackReportDao(): FeedbackReportDao

    companion object {
        private const val DB_NAME = "petalspeak_kids_offline.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `feedback_reports` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `category` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `screenContext` TEXT NOT NULL,
                        `appVersion` TEXT NOT NULL,
                        `deviceSummary` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `remoteReference` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `learner_profiles` ADD COLUMN `age` INTEGER NOT NULL DEFAULT 9")
                db.execSQL("ALTER TABLE `learner_profiles` ADD COLUMN `createdByParent` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `learner_profiles` ADD COLUMN `lastLessonCompletedDayEpoch` INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var instance: PetalSpeakDatabase? = null

        fun getInstance(context: Context): PetalSpeakDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PetalSpeakDatabase::class.java,
                    DB_NAME,
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { instance = it }
            }
        }

        fun createInMemory(context: Context): PetalSpeakDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                PetalSpeakDatabase::class.java,
            ).allowMainThreadQueries()
                .build()
        }
    }
}
