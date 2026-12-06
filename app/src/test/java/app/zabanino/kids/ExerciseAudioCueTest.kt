package app.zabanino.kids

import app.zabanino.kids.data.model.ExerciseType
import app.zabanino.kids.data.model.VocabularyItem
import app.zabanino.kids.ui.features.exercise.resolveExerciseAnswerAudioCue
import app.zabanino.kids.ui.features.exercise.resolveVocabularyAnswerAudioCues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseAudioCueTest {
    private val turnAround = VocabularyItem(
        id = "welcome_v_turn_around",
        unitId = "welcome",
        wordEn = "turn around",
        meaningFa = "بچرخ",
        audioAsset = "audio/welcome_v_turn_around.ogg",
        exampleAudioAsset = "audio/welcome_ex_turn_around.ogg",
        exampleEn = "Stand up and turn around.",
    )

    @Test
    fun vocabularyFeedbackOffersWordAndFullExampleSentenceAsSeparateCues() {
        val cues = resolveVocabularyAnswerAudioCues(turnAround)

        assertEquals(turnAround.audioAsset, cues.word.assetPath)
        assertEquals(turnAround.wordEn, cues.word.text)
        assertEquals(turnAround.exampleAudioAsset, cues.sentence?.assetPath)
        assertEquals(turnAround.exampleEn, cues.sentence?.text)
        assertTrue(cues.sentence?.isSentence == true)
    }

    @Test
    fun vocabularyWithoutExampleStillHasWorkingWordCue() {
        val cues = resolveVocabularyAnswerAudioCues(turnAround.copy(exampleEn = "", exampleAudioAsset = null))

        assertEquals(turnAround.wordEn, cues.word.text)
        assertEquals(null, cues.sentence)
    }

    @Test
    fun sentenceBuilderUsesFullExampleInsteadOfWordOnlyAnswerClip() {
        val cue = resolveExerciseAnswerAudioCue(
            type = ExerciseType.SENTENCE_BUILDER,
            answerAsset = turnAround.audioAsset,
            answerText = turnAround.wordEn,
            correctVocabulary = turnAround,
            expectedAnswer = "Stand up and turn around.",
        )

        assertEquals(turnAround.exampleAudioAsset, cue.assetPath)
        assertEquals("Stand up and turn around.", cue.text)
        assertTrue(cue.isSentence)
    }

    @Test
    fun sentenceBuilderKeepsExplicitFullSentenceAudio() {
        val cue = resolveExerciseAnswerAudioCue(
            type = ExerciseType.SENTENCE_BUILDER,
            answerAsset = "audio/full_answer.ogg",
            answerText = "Stand up and turn around.",
            correctVocabulary = turnAround,
            expectedAnswer = "Stand up and turn around.",
        )

        assertEquals("audio/full_answer.ogg", cue.assetPath)
        assertEquals("Stand up and turn around.", cue.text)
    }

    @Test
    fun sentenceBuilderFallsBackToFullExpectedSentenceWhenNoExampleExists() {
        val cue = resolveExerciseAnswerAudioCue(
            type = ExerciseType.SENTENCE_BUILDER,
            answerAsset = "audio/word_only.ogg",
            answerText = "turn around",
            correctVocabulary = null,
            expectedAnswer = "Stand up and turn around.",
        )

        assertEquals(null, cue.assetPath)
        assertEquals("Stand up and turn around.", cue.text)
    }

    @Test
    fun vocabularyQuestionStillPlaysTheCorrectWord() {
        val cue = resolveExerciseAnswerAudioCue(
            type = ExerciseType.MULTIPLE_CHOICE,
            answerAsset = null,
            answerText = null,
            correctVocabulary = turnAround,
            expectedAnswer = turnAround.wordEn,
        )

        assertEquals(turnAround.audioAsset, cue.assetPath)
        assertEquals(turnAround.wordEn, cue.text)
        assertTrue(!cue.isSentence)
    }
}
