package app.petalspeak.kids.domain.spacedrepetition

import app.petalspeak.kids.data.database.WordMasteryState
import app.petalspeak.kids.data.database.WordProgressEntity
import app.petalspeak.kids.data.model.Difficulty
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Explainable, child-friendly Spaced Repetition Engine inspired by SM-2.
 * Determines word mastery state, optimal next review interval, and adaptive difficulty.
 */
object SpacedRepetitionEngine {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun recordReview(
        current: WordProgressEntity?,
        profileId: Long,
        wordId: String,
        unitId: String,
        isCorrect: Boolean,
        difficulty: Difficulty = Difficulty.EASY,
        responseMs: Long = 3_000L,
        nowMs: Long = System.currentTimeMillis(),
    ): WordProgressEntity {
        val base = current ?: WordProgressEntity(
            profileId = profileId,
            wordId = wordId,
            unitId = unitId,
        )

        val newCorrect = if (isCorrect) base.correctCount + 1 else base.correctCount
        val newWrong = if (isCorrect) base.wrongCount else base.wrongCount + 1
        val newStreak = if (isCorrect) base.streak + 1 else 0

        val qualityBonus = when {
            !isCorrect -> -0.35f
            responseMs in 1..4_000L && difficulty == Difficulty.HARD -> 0.18f
            responseMs in 1..5_000L -> 0.12f
            else -> 0.05f
        }
        val newEase = (base.easeFactor + qualityBonus).coerceIn(1.3f, 3.0f)

        val newIntervalDays = if (!isCorrect) {
            0
        } else {
            when (newStreak) {
                1 -> 1
                2 -> 3
                3 -> 7
                else -> min(30, max(1, (max(1, base.intervalDays) * newEase).roundToInt()))
            }
        }

        val nextReviewMs = if (!isCorrect) {
            nowMs // Due right away in the review queue
        } else {
            nowMs + newIntervalDays * DAY_MS
        }

        val totalAttempts = newCorrect + newWrong
        val updatedAvgMs = if (totalAttempts <= 1 || base.avgResponseMs <= 0L) {
            responseMs.coerceAtLeast(300L)
        } else {
            ((base.avgResponseMs * (totalAttempts - 1)) + responseMs.coerceAtLeast(300L)) / totalAttempts
        }

        val nextState = computeMasteryState(
            correctCount = newCorrect,
            wrongCount = newWrong,
            streak = newStreak,
            isCorrectNow = isCorrect,
            intervalDays = newIntervalDays,
        )

        return base.copy(
            masteryState = nextState.name,
            correctCount = newCorrect,
            wrongCount = newWrong,
            streak = newStreak,
            easeFactor = newEase,
            intervalDays = newIntervalDays,
            nextReviewEpochMs = nextReviewMs,
            lastReviewedEpochMs = nowMs,
            reviewLater = if (isCorrect && newStreak >= 2) false else base.reviewLater,
            avgResponseMs = updatedAvgMs,
        )
    }

    fun computeMasteryState(
        correctCount: Int,
        wrongCount: Int,
        streak: Int,
        isCorrectNow: Boolean,
        intervalDays: Int,
    ): WordMasteryState {
        if (correctCount == 0 && wrongCount == 0) return WordMasteryState.NEW
        if (!isCorrectNow) {
            return if (correctCount > 0) WordMasteryState.NEEDS_REVIEW else WordMasteryState.LEARNING
        }
        return when {
            streak >= 5 && intervalDays >= 14 -> WordMasteryState.MASTERED
            streak >= 3 && intervalDays >= 7 -> WordMasteryState.ALMOST_MASTERED
            streak >= 2 -> WordMasteryState.PRACTICING
            else -> WordMasteryState.LEARNING
        }
    }

    fun isDueForReview(progress: WordProgressEntity, nowMs: Long = System.currentTimeMillis()): Boolean {
        val state = progress.stateEnum()
        return progress.reviewLater ||
            state == WordMasteryState.NEEDS_REVIEW ||
            (state != WordMasteryState.NEW && progress.nextReviewEpochMs <= nowMs)
    }

    fun prioritizeReviewQueue(
        allProgress: List<WordProgressEntity>,
        nowMs: Long = System.currentTimeMillis(),
    ): List<WordProgressEntity> {
        return allProgress
            .filter { isDueForReview(it, nowMs) }
            .sortedWith(
                compareByDescending<WordProgressEntity> { it.stateEnum() == WordMasteryState.NEEDS_REVIEW }
                    .thenByDescending { it.reviewLater }
                    .thenBy { it.nextReviewEpochMs }
                    .thenByDescending { it.wrongCount },
            )
    }
}

/**
 * Adaptive Difficulty Controller (Section 11.3):
 * - After 2+ mistakes: simplify, suggest hint & visual scaffold
 * - After 3+ correct in a row: step up to richer combined challenges
 */
data class AdaptiveDifficultyState(
    val consecutiveWrong: Int = 0,
    val consecutiveCorrect: Int = 0,
    val recommendedDifficulty: Difficulty = Difficulty.EASY,
    val shouldOfferHintAutomatically: Boolean = false,
) {
    fun onAnswer(isCorrect: Boolean): AdaptiveDifficultyState {
        return if (isCorrect) {
            val nextCorrect = consecutiveCorrect + 1
            val nextDiff = when {
                nextCorrect >= 4 -> Difficulty.HARD
                nextCorrect >= 2 -> Difficulty.MEDIUM
                else -> recommendedDifficulty
            }
            copy(
                consecutiveWrong = 0,
                consecutiveCorrect = nextCorrect,
                recommendedDifficulty = nextDiff,
                shouldOfferHintAutomatically = false,
            )
        } else {
            val nextWrong = consecutiveWrong + 1
            val nextDiff = if (nextWrong >= 2) Difficulty.EASY else recommendedDifficulty
            copy(
                consecutiveWrong = nextWrong,
                consecutiveCorrect = 0,
                recommendedDifficulty = nextDiff,
                shouldOfferHintAutomatically = nextWrong >= 2,
            )
        }
    }
}
