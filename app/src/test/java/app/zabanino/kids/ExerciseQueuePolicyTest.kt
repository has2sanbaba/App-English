package app.zabanino.kids

import app.zabanino.kids.ui.features.exercise.ExerciseQueuePolicy
import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseQueuePolicyTest {
    @Test
    fun missedQuestionMovesBehindAllRemainingQuestionsWithoutShuffling() {
        val queue = listOf("first", "second", "third", "fourth")

        assertEquals(listOf("second", "third", "fourth", "first"), ExerciseQueuePolicy.moveCurrentToEnd(queue, 0))
        assertEquals(listOf("first", "third", "fourth", "second"), ExerciseQueuePolicy.moveCurrentToEnd(queue, 1))
        assertEquals(listOf("first", "second", "third", "fourth"), ExerciseQueuePolicy.moveCurrentToEnd(queue, 3))
        assertEquals(queue, ExerciseQueuePolicy.moveCurrentToEnd(queue, -1))
        assertEquals(queue, ExerciseQueuePolicy.moveCurrentToEnd(queue, 4))
    }
}
