package app.zabanino.kids

import app.zabanino.kids.data.model.VocabularyItem
import app.zabanino.kids.ui.features.exercise.resolveExerciseOptionIllustration
import app.zabanino.kids.ui.features.exercise.resolveExerciseOptionIllustrations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseVisualResolverTest {
    private val vocabulary = listOf(
        VocabularyItem(id = "chair", unitId = "unit_01", wordEn = "chair", meaningFa = "صندلی", imageKey = "chair"),
        VocabularyItem(id = "book", unitId = "unit_01", wordEn = "book", meaningFa = "کتاب", imageKey = "book"),
    )

    @Test
    fun resolvesEnglishAndPersianAnswerChoicesToPictures() {
        assertEquals("chair", resolveExerciseOptionIllustration("Chair", vocabulary)?.imageKey)
        assertEquals("book", resolveExerciseOptionIllustration("کتاب", vocabulary)?.imageKey)
        assertEquals(
            setOf("chair", "صندلی"),
            resolveExerciseOptionIllustrations(listOf("chair", "صندلی", "a blue chair"), vocabulary).keys,
        )
    }

    @Test
    fun doesNotGuessImagesForSentencesOrUnknownAnswers() {
        assertNull(resolveExerciseOptionIllustration("The chair is blue.", vocabulary))
        assertNull(resolveExerciseOptionIllustration("elephant", vocabulary))
        assertNull(resolveExerciseOptionIllustration("   ", vocabulary))
    }
}
