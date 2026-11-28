package app.petalspeak.kids

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import app.petalspeak.kids.ui.navigation.PetalSpeakAppRoot
import app.petalspeak.kids.ui.navigation.Routes
import app.petalspeak.kids.ui.state.AppContainer
import app.petalspeak.kids.ui.state.AppViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h892dp-xxhdpi")
class ComposeUiAndNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createTestViewModel(): AppViewModel {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        return AppViewModel(AppContainer.createForTest(ctx))
    }

    @Test
    fun homeNavigation_visitsCurriculumGamesSettingsParentGateAndAboutWithRequiredAttribution() {
        val vm = createTestViewModel()
        composeRule.setContent {
            PetalSpeakAppRoot(
                viewModel = vm,
                initialRoute = Routes.HOME,
                autoNavigateSplash = false,
            )
        }

        // Wait for curriculum load & Persian default Home dashboard
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("نقشه کل کتاب").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Curriculum Map via bottom bar
        composeRule.onNodeWithText("کتاب").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("Good Morning, Class!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Games Hub via bottom bar
        composeRule.onNodeWithText("بازی‌ها").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("Word Quest", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Go back to Home -> Settings -> About and verify verbatim required creator attribution
        composeRule.onNodeWithText("خانه").performClick()
        composeRule.onNodeWithContentDescription("تنظیمات").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("تنظیمات برنامه").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Parent Gate and verify Persian numeral ("۲۸") unlock works cleanly
        composeRule.onNodeWithText("بخش والدین و معلمان", substring = true).performClick()
        composeRule.onNodeWithText("پاسخ عددی", substring = true).performTextInput("۲۸")
        composeRule.onNodeWithText("ورود به بخش والدین").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("پروفایل‌های کودکان", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate back to Settings -> About screen
        composeRule.onNodeWithContentDescription("بازگشت").performClick()
        composeRule.onNodeWithText("درباره شادزبان و مجوزها").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("ساخته شده توسط سید مهراد و مرصاد حسینی").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("ساخته شده توسط سید مهراد و مرصاد حسینی").assertIsDisplayed()
    }
}
