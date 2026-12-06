package app.zabanino.kids.ui.features.exercise

import app.zabanino.kids.data.model.ExerciseType
import app.zabanino.kids.data.model.VocabularyItem

internal data class ExerciseAnswerAudioCue(
    val assetPath: String?,
    val text: String,
    val isSentence: Boolean,
)

internal data class VocabularyAnswerAudioCues(
    val word: ExerciseAnswerAudioCue,
    val sentence: ExerciseAnswerAudioCue?,
)

/** Word pronunciation remains available even when the answer also has an example sentence. */
internal fun resolveVocabularyAnswerAudioCues(vocabulary: VocabularyItem): VocabularyAnswerAudioCues =
    VocabularyAnswerAudioCues(
        word = ExerciseAnswerAudioCue(vocabulary.audioAsset, vocabulary.wordEn, isSentence = false),
        sentence = vocabulary.exampleEn.trim().takeIf { it.isNotBlank() }?.let { example ->
            ExerciseAnswerAudioCue(vocabulary.exampleAudioAsset, example, isSentence = true)
        },
    )

/** Selects sentence-level audio for sentence-building answers instead of replaying only the target word. */
internal fun resolveExerciseAnswerAudioCue(
    type: ExerciseType,
    answerAsset: String?,
    answerText: String?,
    correctVocabulary: VocabularyItem?,
    expectedAnswer: String,
): ExerciseAnswerAudioCue {
    val isSentence = type == ExerciseType.SENTENCE_BUILDER || type == ExerciseType.WORD_ORDERING
    val explicitText = answerText?.trim()?.takeIf { it.isNotBlank() }
    val exampleText = correctVocabulary?.exampleEn?.trim()?.takeIf { it.isNotBlank() }
    val expectedText = expectedAnswer.trim().takeIf { it.isNotBlank() }

    if (isSentence) {
        val expectedNormalized = expectedAnswer.normalizedForAudioMatch()
        val explicitIsFullAnswer = explicitText != null &&
            (explicitText.normalizedForAudioMatch() == expectedNormalized || explicitText.wordsInAudioText() >= 3)

        return when {
            explicitIsFullAnswer -> ExerciseAnswerAudioCue(answerAsset, explicitText, true)
            exampleText != null -> ExerciseAnswerAudioCue(correctVocabulary?.exampleAudioAsset, exampleText, true)
            expectedText != null && expectedText.wordsInAudioText() >= 3 -> ExerciseAnswerAudioCue(null, expectedText, true)
            explicitText != null -> ExerciseAnswerAudioCue(answerAsset, explicitText, true)
            else -> ExerciseAnswerAudioCue(null, expectedAnswer, true)
        }
    }

    return when {
        explicitText != null -> ExerciseAnswerAudioCue(answerAsset, explicitText, false)
        correctVocabulary != null -> ExerciseAnswerAudioCue(correctVocabulary.audioAsset, correctVocabulary.wordEn, false)
        else -> ExerciseAnswerAudioCue(answerAsset, expectedAnswer, false)
    }
}

private fun String.wordsInAudioText(): Int = trim().split(Regex("\\s+")).count { it.isNotBlank() }

private fun String.normalizedForAudioMatch(): String = lowercase().filter { it.isLetterOrDigit() }
