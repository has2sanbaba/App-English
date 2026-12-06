package app.zabanino.kids

import app.zabanino.kids.data.database.AssessmentResultEntity
import app.zabanino.kids.data.database.LessonProgressEntity
import app.zabanino.kids.data.database.WordMasteryState
import app.zabanino.kids.data.database.WordProgressEntity
import app.zabanino.kids.data.model.BilingualItem
import app.zabanino.kids.data.model.ClilSection
import app.zabanino.kids.data.model.CultureSection
import app.zabanino.kids.data.model.Difficulty
import app.zabanino.kids.data.model.Exercise
import app.zabanino.kids.data.model.ExerciseType
import app.zabanino.kids.data.model.ExercisePair
import app.zabanino.kids.data.model.PhonicsSection
import app.zabanino.kids.data.model.SourceTag
import app.zabanino.kids.data.model.StorySection
import app.zabanino.kids.data.model.UnitContent
import app.zabanino.kids.data.model.ValueSection
import app.zabanino.kids.data.model.VocabularyItem
import app.zabanino.kids.domain.exercisegenerator.CustomExerciseGenerator
import app.zabanino.kids.domain.exercisegenerator.QuizEvaluator
import app.zabanino.kids.domain.gamification.GamificationEngine
import app.zabanino.kids.domain.spacedrepetition.AdaptiveDifficultyState
import app.zabanino.kids.domain.spacedrepetition.SpacedRepetitionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainEnginesTest {

    @Test
    fun spacedRepetition_progressesToMastered_andResetsOnMistake() {
        var progress: WordProgressEntity? = null
        var now = 1_000_000_000L
        val day = 24L * 60 * 60 * 1000L

        repeat(5) { step ->
            progress = SpacedRepetitionEngine.recordReview(
                current = progress,
                profileId = 1L,
                wordId = "u1_v1",
                unitId = "unit_01",
                isCorrect = true,
                nowMs = now,
            )
            now += (progress!!.intervalDays + 1) * day
            assertEquals(step + 1, progress!!.streak)
        }
        assertEquals(WordMasteryState.MASTERED, progress!!.stateEnum())
        assertTrue(progress!!.intervalDays >= 14)

        val afterWrong = SpacedRepetitionEngine.recordReview(
            current = progress,
            profileId = 1L,
            wordId = "u1_v1",
            unitId = "unit_01",
            isCorrect = false,
            nowMs = now,
        )
        assertEquals(0, afterWrong.streak)
        assertEquals(0, afterWrong.intervalDays)
        assertEquals(WordMasteryState.NEEDS_REVIEW, afterWrong.stateEnum())
        assertTrue(SpacedRepetitionEngine.isDueForReview(afterWrong, now))
    }

    @Test
    fun adaptiveDifficulty_simplifiesAfterTwoMistakes_andAdvancesAfterStreak() {
        var state = AdaptiveDifficultyState()
        state = state.onAnswer(false)
        assertFalse(state.shouldOfferHintAutomatically)
        state = state.onAnswer(false)
        assertTrue(state.shouldOfferHintAutomatically)
        assertEquals(Difficulty.EASY, state.recommendedDifficulty)

        repeat(2) { state = state.onAnswer(true) }
        assertEquals(Difficulty.MEDIUM, state.recommendedDifficulty)
        repeat(2) { state = state.onAnswer(true) }
        assertEquals(Difficulty.HARD, state.recommendedDifficulty)
    }

    @Test
    fun quizEvaluator_toleratesPunctuationAndCasing_andCalculatesNonPunitiveStarsAndShields() {
        val sentenceEx = Exercise(
            id = "e1",
            unitId = "unit_01",
            type = ExerciseType.SENTENCE_BUILDER,
            promptEn = "Build it",
            promptFa = "بساز",
            correctAnswer = "It's a blue backpack.",
            explanationFa = "توضیح",
        )
        assertTrue(QuizEvaluator.evaluate(sentenceEx, "  its a blue backpack  ").isCorrect.not())
        assertTrue(QuizEvaluator.evaluate(sentenceEx, "it's a blue backpack").isCorrect)

        val matchEx = Exercise(
            id = "e2",
            unitId = "unit_01",
            type = ExerciseType.WORD_MATCHING,
            promptEn = "Match",
            promptFa = "تطبیق",
            correctAnswer = "book=کتاب|pen=خودکار",
            pairs = listOf(
                ExercisePair(left = "book", right = "کتاب", imageKey = "book"),
                ExercisePair(left = "pen", right = "خودکار", imageKey = "pen"),
            ),
            explanationFa = "آفرین",
        )
        assertTrue(QuizEvaluator.evaluate(matchEx, "pen=خودکار|book=کتاب").isCorrect)
        assertFalse(QuizEvaluator.evaluate(matchEx, "pen=کتاب|book=خودکار").isCorrect)
        // Regression test: English Immersion matching (word <-> imageKey) must evaluate Set == Set accurately!
        assertTrue(
            QuizEvaluator.evaluate(matchEx, "pen=pen|book=book", isEnglishOnlyMode = true).isCorrect,
        )
        assertFalse(
            QuizEvaluator.evaluate(matchEx, "pen=book|book=pen", isEnglishOnlyMode = true).isCorrect,
        )
        assertFalse(
            QuizEvaluator.evaluate(matchEx, "book=book", isEnglishOnlyMode = true).isCorrect,
        )

        assertEquals(0, QuizEvaluator.calculateStars(0, 10))
        assertEquals(0, QuizEvaluator.calculateStars(0, 0))
        assertEquals(2, QuizEvaluator.calculateStars(6, 10))
        assertEquals(3, QuizEvaluator.calculateStars(9, 10))

        assertEquals(1, QuizEvaluator.calculateStartersShields(1, 10))
        assertEquals(5, QuizEvaluator.calculateStartersShields(10, 10))
    }

    @Test
    fun gamificationEngine_unlocksBadgesAndComputesGentleStreaks() {
        assertEquals(4, GamificationEngine.calculateUpdatedStreak(3, 100L, 101L))
        assertEquals(1, GamificationEngine.calculateUpdatedStreak(5, 100L, 105L))

        val badges = GamificationEngine.evaluateUnlockedBadgeIds(
            totalStars = 60,
            streakDays = 3,
            lessons = listOf(LessonProgressEntity(1L, "u1_l1", "unit_01", completed = true)),
            words = (1..12).map {
                WordProgressEntity(1L, "w$it", "unit_01", masteryState = WordMasteryState.LEARNING.name, isFavorite = it <= 5)
            },
            assessments = listOf(
                AssessmentResultEntity(1L, 1L, "checkpoint_01", "CHECKPOINT", "ارزیابی ۱", 8, 10, 3),
                AssessmentResultEntity(2L, 1L, "starters", "STARTERS", "استارترز", 9, 10, 5),
                AssessmentResultEntity(3L, 1L, "word_quest", "GAME", "بازی", 5, 6, 3),
            ),
        )
        assertTrue("first_step" in badges)
        assertTrue("word_collector_10" in badges)
        assertTrue("checkpoint_1" in badges)
        assertTrue("starters_shield" in badges)
        assertTrue("game_player" in badges)
        assertTrue("star_50" in badges)
        assertTrue("streak_3" in badges)
        assertTrue("favorite_keeper" in badges)
    }

    @Test
    fun customExerciseGenerator_generatesExtraPracticeTaggedItems() {
        val sampleVocab = listOf(
            VocabularyItem("v1", "unit_01", "book", "کتاب", "بوک", exampleEn = "It is a book.", exampleFa = "این یک کتاب است."),
            VocabularyItem("v2", "unit_01", "pen", "خودکار", "پن", exampleEn = "It is a pen.", exampleFa = "این یک خودکار است."),
            VocabularyItem("v3", "unit_01", "desk", "میز", "دسک", exampleEn = "It is a desk.", exampleFa = "این یک میز است."),
            VocabularyItem("v4", "unit_01", "chair", "صندلی", "چِر", exampleEn = "It is a chair.", exampleFa = "این یک صندلی است."),
            VocabularyItem("v5", "unit_01", "ruler", "خط‌کش", "رولر", exampleEn = "It is a ruler.", exampleFa = "این یک خط‌کش است."),
        )
        val unit = UnitContent(
            id = "unit_01",
            order = 1,
            unitNumber = 1,
            code = "U1",
            titleEn = "Good Morning, Class!",
            titleFa = "صبح بخیر کلاس!",
            subtitleFa = "وسایل کلاس",
            vocabulary = sampleVocab,
            phonics = PhonicsSection(sounds = "a, t", titleEn = "Sounds", titleFa = "آوا", explanationEn = "Short a and t", explanationFa = "توضیح"),
            clil = ClilSection(area = "Art", titleEn = "Colors", titleFa = "رنگ‌ها", summaryEn = "Mix colors", summaryFa = "خلاصه"),
            culture = CultureSection(titleEn = "Schools", titleFa = "مدارس", summaryEn = "Schools around the world", summaryFa = "خلاصه"),
            values = ValueSection(titleEn = "Polite", titleFa = "ادب", descriptionEn = "Be polite", descriptionFa = "توضیح", practicePhraseEn = "Please", practicePhraseFa = "لطفاً"),
            story = StorySection(titleEn = "Story", titleFa = "داستان", panels = listOf(BilingualItem("Hi!", "سلام!"))),
        )

        val generated = CustomExerciseGenerator.generateExtraDrill(unit, count = 5, seed = 123L)
        assertEquals(5, generated.size)
        assertTrue(generated.all { it.sourceTag == SourceTag.EXTRA_PRACTICE })
        assertTrue(generated.all { it.correctAnswer.isNotBlank() && it.promptFa.isNotBlank() })
        assertTrue(generated.all { !it.explanationEn.isNullOrBlank() && !it.hintEn.isNullOrBlank() })
        assertTrue(generated.none { (it.promptEnOnly ?: it.promptEn).any { ch -> ch in '\u0600'..'\u06FF' } })
        generated.filter { it.type == ExerciseType.WORD_ORDERING }.forEach { ex ->
            assertTrue("WORD_ORDERING should not leak pre-answer audio", ex.audioAsset == null && ex.audioTextEn == null)
            assertFalse("Scrambled tiles should differ from answer", ex.options.joinToString("") == ex.correctAnswer)
        }
    }
}
