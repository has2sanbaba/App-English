package app.petalspeak.kids.domain.exercisegenerator

import app.petalspeak.kids.data.model.Exercise
import app.petalspeak.kids.data.model.ExerciseType

data class EvaluationResult(
    val isCorrect: Boolean,
    val praiseEn: String,
    val praiseFa: String,
    val explanationFa: String,
    val explanationEn: String = "",
)

/**
 * Evaluates answers across all 19+ exercise types with child-friendly tolerance
 * (whitespace/casing/minor punctuation) and always-encouraging bilingual feedback.
 */
object QuizEvaluator {

    private val positiveMessages = listOf(
        "Great job!" to "آفرین! عالی بود!",
        "Excellent!" to "فوق‌العاده انجام دادی!",
        "You're shining!" to "مثل ستاره می‌درخشی!",
        "Awesome work!" to "کارت حرف نداشت!",
    )

    private val encouragingMessages = listOf(
        "Let's try again!" to "اشکالی نداره، دوباره تلاش کن!",
        "Almost there!" to "خیلی نزدیک بودی! تو می‌تونی!",
        "You're learning!" to "اشتباه بخشی از یادگیریه، دوباره امتحان کن!",
        "You can do it!" to "مطمئنم دفعه بعد درست می‌گی!",
    )

    fun evaluate(
        exercise: Exercise,
        userAnswer: String,
        attemptIndex: Int = 0,
        isEnglishOnlyMode: Boolean = false,
    ): EvaluationResult {
        val expectedAnswer = if (isEnglishOnlyMode && !exercise.correctAnswerEn.isNullOrBlank()) {
            exercise.correctAnswerEn
        } else {
            exercise.correctAnswer
        }

        val isCorrect = when (exercise.type) {
            ExerciseType.WORD_MATCHING,
            ExerciseType.MEMORY_CARDS,
            ExerciseType.DRAG_AND_DROP,
            -> {
                if (isEnglishOnlyMode && exercise.pairs.isNotEmpty()) {
                    val expectedPairs = exercise.pairs.associate {
                        normalizeSimple(it.left) to normalizeSimple(it.imageKey.ifBlank { it.left })
                    }
                    val userPairs = parsePairs(userAnswer)
                    expectedPairs.isNotEmpty() && expectedPairs == userPairs
                } else {
                    val expectedPairs = parsePairs(expectedAnswer)
                    val userPairs = parsePairs(userAnswer)
                    expectedPairs.isNotEmpty() && expectedPairs == userPairs
                }
            }

            ExerciseType.SENTENCE_BUILDER,
            ExerciseType.CHALLENGE_MODE,
            -> {
                normalizeSentence(userAnswer) == normalizeSentence(expectedAnswer)
            }

            ExerciseType.SPELLING_PRACTICE,
            ExerciseType.DICTATION,
            ExerciseType.WORD_ORDERING,
            ExerciseType.WORD_PUZZLE,
            -> {
                normalizeWord(userAnswer) == normalizeWord(expectedAnswer)
            }

            else -> {
                normalizeSimple(userAnswer) == normalizeSimple(expectedAnswer)
            }
        }

        val (en, fa) = if (isCorrect) {
            positiveMessages[attemptIndex.coerceAtLeast(0) % positiveMessages.size]
        } else {
            encouragingMessages[attemptIndex.coerceAtLeast(0) % encouragingMessages.size]
        }

        return EvaluationResult(
            isCorrect = isCorrect,
            praiseEn = en,
            praiseFa = fa,
            explanationFa = exercise.explanationFa,
            explanationEn = exercise.explanationEn.ifBlank { "The right answer is \"$expectedAnswer\"." },
        )
    }

    fun calculateStars(correct: Int, total: Int): Int {
        if (total <= 0 || correct <= 0) return 1 // Always celebrate effort with at least 1 encouraging star!
        val ratio = correct.toFloat() / total.toFloat()
        return when {
            ratio >= 0.85f -> 3
            ratio >= 0.55f -> 2
            else -> 1
        }
    }

    /**
     * Cambridge Pre A1 Starters has NO pass/fail: every child earns 1 to 5 celebratory Shields.
     */
    fun calculateStartersShields(correct: Int, total: Int): Int {
        if (total <= 0) return 1
        val ratio = correct.toFloat() / total.toFloat()
        return when {
            ratio >= 0.90f -> 5
            ratio >= 0.72f -> 4
            ratio >= 0.52f -> 3
            ratio >= 0.30f -> 2
            else -> 1
        }
    }

    private fun parsePairs(raw: String): Set<Pair<String, String>> {
        return raw.split("|")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    normalizeSimple(parts[0]) to normalizeSimple(parts[1])
                } else {
                    null
                }
            }
            .toSet()
    }

    private fun normalizeSimple(value: String): String =
        value.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun normalizeWord(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9]"), "")

    private fun normalizeSentence(value: String): String =
        value.trim()
            .lowercase()
            .replace(Regex("[.!?؟،,]"), "")
            .replace(Regex("\\s+"), " ")
}
