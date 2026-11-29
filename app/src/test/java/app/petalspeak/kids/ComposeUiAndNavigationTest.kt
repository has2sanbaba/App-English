package app.petalspeak.kids

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import app.petalspeak.kids.data.content.AssetContentDataSource
import app.petalspeak.kids.data.content.ContentRepository
import app.petalspeak.kids.data.database.LearnerProfileEntity
import app.petalspeak.kids.data.settings.AppSettings
import app.petalspeak.kids.data.settings.UiLanguage
import app.petalspeak.kids.ui.navigation.PetalSpeakAppRoot
import app.petalspeak.kids.ui.navigation.PetalSpeakAppShell
import app.petalspeak.kids.ui.navigation.Routes
import app.petalspeak.kids.ui.state.AppContainer
import app.petalspeak.kids.ui.state.AppUiState
import app.petalspeak.kids.ui.state.AppViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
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
    fun homeNavigation_visitsCurriculumGamesSettingsNonMathParentGateAndAboutZabanino() {
        val vm = createTestViewModel()
        composeRule.setContent {
            PetalSpeakAppRoot(
                viewModel = vm,
                initialRoute = Routes.HOME,
                autoNavigateSplash = false,
            )
        }

        // Wait for curriculum load & Persian default Home dashboard
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("نقشه کل کتاب").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Curriculum Map via bottom bar
        composeRule.onNodeWithText("کتاب").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Good Morning, Class!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Games Hub via bottom bar
        composeRule.onNodeWithText("بازی‌ها").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Word Quest", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Go back to Home -> Settings
        composeRule.onNodeWithText("خانه").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithContentDescription("تنظیمات").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("تنظیمات").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("تنظیمات زبانینو").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Non-Multiplication Parent Gate and verify Solar Hijri adult birth year ("۱۳۶۵") unlocks 4-tab Parent Panel
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasText("پنل تخصصی کنترل والدین", substring = true))
        composeRule.onNodeWithText("پنل تخصصی کنترل والدین", substring = true).performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("ورود امن والدین").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("parent_birth_year_input").performTextInput("۱۳۶۵")
        composeRule.onNodeWithText("ورود به پنل والدین").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("تحلیل یادگیری").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("زمان و محدودیت").assertIsDisplayed()
        composeRule.onNodeWithText("پروفایل‌ها").assertIsDisplayed()
        composeRule.onNodeWithText("امنیت و رمز").assertIsDisplayed()

        // Navigate back to Settings -> About Zabanino and verify verbatim required creator attribution
        composeRule.onNodeWithContentDescription("بازگشت").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("settings_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasText("درباره زبانینو و حریم خصوصی"))
        composeRule.onNodeWithText("درباره زبانینو و حریم خصوصی").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("ساخته شده توسط سید مهراد و مرصاد حسینی").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("ساخته شده توسط سید مهراد و مرصاد حسینی").assertIsDisplayed()
    }

    @Test
    fun englishImmersionMode_exerciseRunnerHasZeroPersianTextInSemanticsTree() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val bundle = runBlocking { ContentRepository(AssetContentDataSource(ctx)).loadCurriculum() }
        val vm = createTestViewModel()
        val profile = LearnerProfileEntity(id = 1L, nickname = "Aria", avatarId = 1, totalStars = 12, streakDays = 2)
        val enState = AppUiState(
            isLoading = false,
            curriculum = bundle,
            settings = AppSettings(language = UiLanguage.ENGLISH, onboardingCompleted = true, reduceMotion = true),
            profiles = listOf(profile),
            activeProfile = profile,
        )

        composeRule.setContent {
            PetalSpeakAppShell(
                state = enState,
                viewModel = vm,
                navController = rememberNavController(),
                initialRoute = Routes.exercises("unit_01", false),
                autoNavigateSplash = false,
            )
        }
        composeRule.waitForIdle()

        // Recursively collect every rendered text string in the Compose semantics tree
        val leakedTexts = mutableListOf<String>()
        fun walk(node: androidx.compose.ui.semantics.SemanticsNode) {
            node.config.getOrNull(SemanticsProperties.Text)?.forEach { annotated ->
                if (annotated.text.any { it in '\u0600'..'\u06FF' }) {
                    leakedTexts += annotated.text
                }
            }
            node.children.forEach { walk(it) }
        }
        walk(composeRule.onRoot().fetchSemanticsNode())
        assertTrue("Persian text leaked into English-mode Exercise Runner: $leakedTexts", leakedTexts.isEmpty())
    }
}
