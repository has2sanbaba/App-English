package app.zabanino.kids

import app.zabanino.kids.core.network.feedbackRelayFailureMessage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackRelayMessagesTest {
    @Test
    fun upstreamFailureExplainsLocalSaveWithoutLeakingInfrastructureDetails() {
        val (persian, english) = feedbackRelayFailureMessage(502)

        assertTrue(persian.contains("ذخیره"))
        assertTrue(english.contains("saved on this device"))
        assertFalse(persian.contains("توکن"))
        assertFalse(persian.contains("Worker"))
        assertFalse(english.contains("GitHub"))
        assertFalse(english.contains("token"))
    }
}
