package app.zabanino.kids

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.onNodeWithText
import app.zabanino.kids.core.network.FeedbackDispatchResult
import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.ui.features.settings.PrivateFeedbackScreen
import app.zabanino.kids.ui.state.AppUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FeedbackScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feedbackScreenExplainsDeliveryStatusForThisBuildConfiguration() {
        val relayConfigured = PrivateFeedbackClient.isRelayConfigured()
        composeRule.setContent {
            PrivateFeedbackScreen(
                state = AppUiState(isLoading = false),
                onBack = {},
                onSubmitReport = { _, _, _, _, _ ->
                    FeedbackDispatchResult.SavedLocally(
                        "گزارش ذخیره شد و بعداً می‌توانید دوباره تلاش کنید.",
                        "Saved locally. You can retry later.",
                    )
                },
                onRetryReport = {
                    FeedbackDispatchResult.SavedLocally("ذخیره شد", "Saved")
                },
                onDeleteReport = {},
            )
        }

        composeRule.onNodeWithText("نوع پیام").assertIsDisplayed()
        val expectedDeliveryStatus = if (relayConfigured) {
            "ارسال خصوصی در این نسخه پیکربندی شده است. برای ارسال، اینترنت لازم است؛ اگر سرویس پاسخ ندهد گزارش در همین دستگاه می‌ماند و می‌توانید دوباره تلاش کنید."
        } else {
            "ارسال خصوصی در این نسخه فعال نشده است؛ گزارش فقط روی دستگاه ذخیره می‌شود. برای ارسال واقعی، سرور خصوصی و دو کلید Release را طبق راهنمای راه‌اندازی تنظیم و نسخه جدید بسازید."
        }
        composeRule.onNodeWithTag("feedback_screen_form").performScrollToNode(hasText(expectedDeliveryStatus))
        composeRule.onNodeWithText(expectedDeliveryStatus).assertIsDisplayed()
        composeRule.onNodeWithTag("feedback_screen_form").performScrollToNode(
            hasText("برای حفظ حریم خصوصی، نام کودک یا اطلاعات شناسایی‌کننده را در متن گزارش ننویسید."),
        )
        // The privacy note is inside a tall form card, so first make the lazy item visible,
        // then scroll within the card until the note itself reaches the viewport.
        repeat(2) {
            composeRule.onNodeWithTag("feedback_screen_form").performTouchInput { swipeUp() }
        }
        composeRule.onNodeWithText(
            "برای حفظ حریم خصوصی، نام کودک یا اطلاعات شناسایی‌کننده را در متن گزارش ننویسید.",
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText("۱۰۰٪ محرمانه — فقط توسعه‌دهنده می‌بیند").assertCountEquals(0)
        composeRule.onAllNodesWithText("در این نسخه نشانی رله تنظیم نشده است").assertCountEquals(0)
        composeRule.onAllNodesWithText("مخزن خصوصی گزارش، درخواست را نپذیرفت").assertCountEquals(0)
    }
}
