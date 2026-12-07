package app.zabanino.kids

import app.zabanino.kids.core.network.FeedbackDispatchResult
import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.data.database.FeedbackCategory
import app.zabanino.kids.data.database.FeedbackReportEntity
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Live smoke test for the exact Android report sender. Runs only from the manually dispatched
 * feedback-relay-smoke-test workflow, where endpoint and intake key are supplied as secrets.
 * A successful run creates one clearly labeled synthetic issue in the private feedback inbox.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FeedbackRelayLiveIntegrationTest {
    @Test
    fun appFeedbackClientCreatesPrivateInboxReport() {
        assumeTrue(
            "Live submission is only enabled by the manual smoke-test workflow",
            System.getenv("ZABANINO_FEEDBACK_LIVE_TEST") == "true",
        )
        assertTrue("Configured feedback URL/key is not accepted by the Android client", PrivateFeedbackClient.isRelayConfigured())

        val runId = System.getenv("GITHUB_RUN_ID")?.takeIf { it.isNotBlank() } ?: "manual"
        val report = FeedbackReportEntity(
            category = FeedbackCategory.BUG_REPORT.name,
            title = "Automated feedback relay smoke test",
            description = "Synthetic connectivity check from GitHub Actions run $runId. No user data included.",
            screenContext = "Automated integration check",
            appVersion = "${BuildConfig.VERSION_NAME}-relay-smoke-test",
            deviceSummary = "GitHub Actions synthetic test",
        )

        val result = kotlinx.coroutines.runBlocking {
            PrivateFeedbackClient.sendPrivately(report)
        }
        if (result !is FeedbackDispatchResult.SentPrivately) {
            val failure = result as FeedbackDispatchResult.SavedLocally
            val status = failure.httpStatus?.let { "HTTP $it" } ?: "no HTTP response (configuration or network failure)"
            throw AssertionError("Android report sender did not confirm delivery: $status")
        }
        val reference = result.reference
        assertTrue("Relay returned an invalid report reference", reference.matches(Regex("ZBN-[0-9]+")))
    }
}
