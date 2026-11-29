package app.petalspeak.kids.domain.gamification

import app.petalspeak.kids.data.database.AssessmentResultEntity
import app.petalspeak.kids.data.database.LessonProgressEntity
import app.petalspeak.kids.data.database.WordMasteryState
import app.petalspeak.kids.data.database.WordProgressEntity

data class BadgeDefinition(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val iconName: String,
    val accentColorHex: Long,
)

object GamificationEngine {

    val allBadges: List<BadgeDefinition> = listOf(
        BadgeDefinition("first_step", "First Spark", "اولین گام شاد", "اولین درس خودت را کامل کردی!", "Completed your very first lesson!", "auto_awesome", 0xFF22C55E),
        BadgeDefinition("word_collector_10", "Word Explorer", "کاوشگر ۱۰ واژه", "۱۰ کلمه انگلیسی یاد گرفتی!", "Learned 10 new English words!", "auto_stories", 0xFF0891B2),
        BadgeDefinition("word_master_30", "Word Champion", "قهرمان ۳۰ واژه", "۳۰ کلمه انگلیسی را تمرین کردی!", "Practiced 30 English vocabulary words!", "workspace_premium", 0xFF7C3AED),
        BadgeDefinition("game_player", "Playful Learner", "بازیکن باهوش", "اولین بازی آموزشی را با موفقیت تمام کردی!", "Finished your first educational game!", "sports_esports", 0xFFF59E0B),
        BadgeDefinition("game_explorer_5", "Game Master", "استاد ۵ بازی", "۵ نوبت بازی آموزشی انجام دادی!", "Played 5 educational game rounds!", "emoji_events", 0xFFEA580C),
        BadgeDefinition("checkpoint_1", "Checkpoint 1 Star", "ستاره ارزیابی اول", "ارزیابی واحدهای ۱ تا ۳ را تکمیل کردی!", "Completed Checkpoint 1 (Units 1–3)!", "verified", 0xFF0D9488),
        BadgeDefinition("checkpoint_2", "Checkpoint 2 Star", "ستاره ارزیابی دوم", "ارزیابی واحدهای ۴ تا ۶ را تکمیل کردی!", "Completed Checkpoint 2 (Units 4–6)!", "verified", 0xFF2563EB),
        BadgeDefinition("checkpoint_3", "Checkpoint 3 Star", "ستاره ارزیابی سوم", "ارزیابی واحدهای ۷ تا ۹ را تکمیل کردی!", "Completed Checkpoint 3 (Units 7–9)!", "verified", 0xFFF43F5E),
        BadgeDefinition("starters_shield", "Starters Hero", "قهرمان استارترز", "در تمرین کمبریج استارترز شرکت کردی!", "Completed a Pre-A1 Starters practice test!", "shield", 0xFF4F46E5),
        BadgeDefinition("star_50", "Star Collector", "کلکسیونر ۵۰ ستاره", "به ۵۰ ستاره درخشان رسیدی!", "Collected 50 golden stars!", "star", 0xFFEAB308),
        BadgeDefinition("streak_3", "Sunny Streak", "سه روز پیاپی", "۳ روز پشت‌سرهم تمرین کردی!", "Practiced 3 days in a row!", "local_fire_department", 0xFFF97316),
        BadgeDefinition("favorite_keeper", "Word Keeper", "نگهدارنده واژگان", "۵ کلمه را به علاقه‌مندی‌ها اضافه کردی!", "Saved 5 favorite words to review!", "favorite", 0xFFEC4899),
    )

    fun evaluateUnlockedBadgeIds(
        totalStars: Int,
        streakDays: Int,
        lessons: List<LessonProgressEntity>,
        words: List<WordProgressEntity>,
        assessments: List<AssessmentResultEntity>,
    ): Set<String> {
        val unlocked = mutableSetOf<String>()

        if (lessons.any { it.completed }) unlocked.add("first_step")
        val learnedWords = words.count { it.stateEnum() != WordMasteryState.NEW }
        if (learnedWords >= 10) unlocked.add("word_collector_10")
        if (learnedWords >= 30) unlocked.add("word_master_30")

        val gamesCompleted = assessments.count { it.assessmentType == "GAME" }
        if (gamesCompleted >= 1) unlocked.add("game_player")
        if (gamesCompleted >= 5) unlocked.add("game_explorer_5")

        if (assessments.any { it.assessmentId == "checkpoint_01" }) unlocked.add("checkpoint_1")
        if (assessments.any { it.assessmentId == "checkpoint_02" }) unlocked.add("checkpoint_2")
        if (assessments.any { it.assessmentId == "checkpoint_03" }) unlocked.add("checkpoint_3")
        if (assessments.any { it.assessmentType == "STARTERS" }) unlocked.add("starters_shield")

        if (totalStars >= 50) unlocked.add("star_50")
        if (streakDays >= 3) unlocked.add("streak_3")
        if (words.count { it.isFavorite } >= 5) unlocked.add("favorite_keeper")

        return unlocked
    }

    fun calculateUpdatedStreak(
        currentStreak: Int,
        lastActiveDayEpoch: Long,
        todayDayEpoch: Long,
    ): Int {
        return when {
            lastActiveDayEpoch == 0L -> 1
            todayDayEpoch == lastActiveDayEpoch -> currentStreak.coerceAtLeast(1)
            todayDayEpoch == lastActiveDayEpoch + 1L -> currentStreak + 1
            else -> 1 // Gentle fresh start without guilt!
        }
    }

    fun computeLearnerLevel(totalStars: Int): Pair<Int, String> {
        return when {
            totalStars >= 200 -> 6 to "قهرمان طلایی زبانینو"
            totalStars >= 130 -> 5 to "کاوشگر ستاره‌ها"
            totalStars >= 80 -> 4 to "سخن‌گوی باهوش"
            totalStars >= 40 -> 3 to "کشف‌کننده واژگان"
            totalStars >= 15 -> 2 to "کاوشگر پرانرژی"
            else -> 1 to "آغازگر کنجکاو"
        }
    }

    fun computeLearnerLevelEn(totalStars: Int): Pair<Int, String> {
        return when {
            totalStars >= 200 -> 6 to "Zabanino Golden Champion"
            totalStars >= 130 -> 5 to "Star Explorer"
            totalStars >= 80 -> 4 to "Clever Speaker"
            totalStars >= 40 -> 3 to "Word Discoverer"
            totalStars >= 15 -> 2 to "Bright Explorer"
            else -> 1 to "Curious Starter"
        }
    }
}
