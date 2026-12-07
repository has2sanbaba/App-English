package app.zabanino.kids

import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.core.network.feedbackRelayFailureMessage
import app.zabanino.kids.core.network.feedbackSubmissionEndpoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackRelayMessagesTest {
    @Test
    fun relayConfigurationRequiresHttpsHostAndNonBlankAppKey() {
        assertTrue(PrivateFeedbackClient.isRelayConfigured("https://feedback.example.org", "test-key"))
        assertFalse(PrivateFeedbackClient.isRelayConfigured("http://feedback.example.org", "test-key"))
        assertFalse(PrivateFeedbackClient.isRelayConfigured("https://feedback.example.org", " "))
        assertFalse(PrivateFeedbackClient.isRelayConfigured("not a url", "test-key"))
    }

    @Test
    fun reportEndpointAcceptsBaseOrHealthUrlButAlwaysTargetsSubmissionRoute() {
        assertEquals("https://feedback.example.org", feedbackSubmissionEndpoint("https://feedback.example.org"))
        assertEquals("https://feedback.example.org", feedbackSubmissionEndpoint("https://feedback.example.org/health"))
        assertEquals("https://feedback.example.org/relay", feedbackSubmissionEndpoint("https://feedback.example.org/relay/health/"))
        assertNull(feedbackSubmissionEndpoint("http://feedback.example.org/health"))
        assertNull(feedbackSubmissionEndpoint("https://feedback.example.org/health?key=not-allowed"))
    }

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
