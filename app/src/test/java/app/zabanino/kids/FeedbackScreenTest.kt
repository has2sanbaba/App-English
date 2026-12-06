package app.zabanino.kids

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import app.zabanino.kids.core.network.FeedbackDispatchResult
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
    fun feedbackScreenClearlyExplainsWhenFeedbackCanOnlyBeSavedLocally() {
        composeRule.setContent {
            PrivateFeedbackScreen(
                state = AppUiState(isLoading = false),
                onBack = {},
                onSubmitReport = { _, _, _, _ ->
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
        composeRule.onNodeWithText(
            "ارسال خصوصی در این نسخه فعال نشده است؛ گزارش فقط روی دستگاه ذخیره می‌شود. برای ارسال واقعی، سرور خصوصی و دو کلید Release را طبق راهنمای راه‌اندازی تنظیم و نسخه جدید بسازید.",
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText("۱۰۰٪ محرمانه — فقط توسعه‌دهنده می‌بیند").assertCountEquals(0)
        composeRule.onAllNodesWithText("در این نسخه نشانی رله تنظیم نشده است").assertCountEquals(0)
        composeRule.onAllNodesWithText("مخزن خصوصی گزارش، درخواست را نپذیرفت").assertCountEquals(0)
    }
}
