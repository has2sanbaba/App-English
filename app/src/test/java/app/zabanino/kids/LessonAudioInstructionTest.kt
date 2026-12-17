package app.zabanino.kids

import app.zabanino.kids.ui.features.lesson.audioAwareGrammarExampleInstruction
import org.junit.Assert.assertEquals
import org.junit.Test

class LessonAudioInstructionTest {
    @Test
    fun audioExamplesTellLearnersToListenBeforeRepeatingInsteadOfReadingThePrompt() {
        assertEquals(
            "با دکمهٔ پخش گوش بده؛ اگر خواستی، خودت هم تکرار کن.",
            audioAwareGrammarExampleInstruction("پرسش را با صدای بلند بخوان.", hasAudio = true),
        )
    }

    @Test
    fun nonAudioExampleInstructionsRemainUnchanged() {
        val instruction = "پاسخ را با اطلاعات خودت تغییر بده."
        assertEquals(instruction, audioAwareGrammarExampleInstruction(instruction, hasAudio = false))
    }
}
