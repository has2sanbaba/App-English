package app.zabanino.kids

import androidx.activity.ComponentActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import app.zabanino.kids.data.content.AssetContentDataSource
import app.zabanino.kids.data.content.ContentRepository
import app.zabanino.kids.data.database.LearnerProfileEntity
import app.zabanino.kids.data.settings.AppSettings
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.ui.navigation.ZabaninoAppRoot
import app.zabanino.kids.ui.navigation.ZabaninoAppShell
import app.zabanino.kids.ui.navigation.Routes
import app.zabanino.kids.ui.state.AppContainer
import app.zabanino.kids.ui.state.AppUiState
import app.zabanino.kids.ui.state.AppViewModel
import kotlinx.coroutines.flow.collect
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
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun createTestContainer(): AppContainer {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        return AppContainer.createForTest(ctx)
    }

    private fun createTestViewModel(): AppViewModel = AppViewModel(createTestContainer())

    private fun openAvailableCourse(levelId: String) {
        val openButtonTag = "series_open_$levelId"
        composeRule.onNodeWithTag("series_library_list")
            .performScrollToNode(hasTestTag(openButtonTag))
        composeRule.onNodeWithTag(openButtonTag)
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
    }

    @Test
    fun homeRequiresTwoBackPressesToExit() {
        val vm = createTestViewModel()
        composeRule.setContent {
            ZabaninoAppRoot(
                viewModel = vm,
                initialRoute = Routes.HOME,
                autoNavigateSplash = false,
            )
        }
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("نقشه کل کتاب").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitUntil(timeoutMillis = 1_500) {
            composeRule.onAllNodesWithText("برای خروج، دوباره دکمه برگشت را بزنید").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue("First back press should keep the app open.", !composeRule.activity.isFinishing)

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitUntil(timeoutMillis = 1_500) { composeRule.activity.isFinishing }
    }

    @Test
    fun learningSeriesLibraryOpensTheSelectedCourseFromBothBookSeries() {
        val vm = createTestViewModel()
        composeRule.setContent {
            ZabaninoAppRoot(
                viewModel = vm,
                initialRoute = Routes.HOME,
                autoNavigateSplash = false,
            )
        }
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag("home_profile_switcher").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_dashboard_list").performScrollToNode(hasTestTag("home_active_series_selector"))
        composeRule.onNodeWithTag("home_active_series_selector").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("series_choice_bigenglish").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("series_choice_bigenglish").assertIsDisplayed()
        composeRule.onNodeWithTag("series_choice_newbigfun").assertIsDisplayed()
        composeRule.onNodeWithTag("series_choice_bigenglish").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("series_open_bigenglish.ae.2e.level1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("فقط سطح‌های همین مجموعه نمایش داده می‌شوند", substring = true).assertIsDisplayed()
        composeRule.onAllNodesWithTag("series_open_newbigfun.level3").assertCountEquals(0)
        composeRule.onNodeWithTag("series_library_list").performScrollToNode(hasText("سطح ۶"))
        // The catalog currently ships a pack for level 6; assert the user-facing action, not a stale count
        // of unavailable levels that changes whenever the catalog gains or loses a pack.
        composeRule.onNodeWithTag("series_open_bigenglish.ae.2e.level6")
            .assertIsDisplayed()
            .assertIsEnabled()

        openAvailableCourse("bigenglish.ae.2e.level1")
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Good Morning, Class!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("series_library_list").fetchSemanticsNodes().isNotEmpty()
        }
        openAvailableCourse("bigenglish.ae.2e.level2")
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("In My Classroom", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("series_library_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("change_learning_series").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("series_choice_newbigfun").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("series_choice_newbigfun").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("series_open_newbigfun.level3").fetchSemanticsNodes().isNotEmpty()
        }
        openAvailableCourse("newbigfun.level3")
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("At School", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun homeNavigation_visitsCurriculumGamesSettingsNonMathParentGateAndAboutZabanino() {
        val vm = createTestViewModel()
        composeRule.setContent {
            ZabaninoAppRoot(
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

        // First parent entry requires creating and confirming a PIN; the tabs support horizontal swipes.
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasText("پنل تخصصی کنترل والدین", substring = true))
        composeRule.onNodeWithText("پنل تخصصی کنترل والدین", substring = true).performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("ورود امن والدین").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("parent_pin_setup_input").performTextInput("2468")
        composeRule.onNodeWithTag("parent_pin_confirm_input").performTextInput("2468")
        composeRule.onNodeWithTag("parent_setup_recovery_answer_input").performTextInput("Volvo")
        composeRule.onNodeWithTag("parent_pin_setup_submit").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parent_tabs_pager").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("زمان و محدودیت").assertIsDisplayed()
        // The app is in Persian RTL mode: moving from logical tab 0 to tab 1 swipes right physically.
        composeRule.onNodeWithTag("parent_tabs_pager").performTouchInput { swipeRight() }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("سقف زمان استفاده روزانه", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Closing the panel locks it again; reopening must ask for the saved PIN.
        composeRule.onNodeWithContentDescription("بازگشت").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("settings_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasText("پنل تخصصی کنترل والدین", substring = true))
        composeRule.onNodeWithText("پنل تخصصی کنترل والدین", substring = true).performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("ورود امن والدین").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("parent_pin_setup_input").fetchSemanticsNodes().isEmpty()
        }
        "2468".forEach { digit -> composeRule.onNodeWithText(digit.toString()).performClick() }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parent_tabs_pager").fetchSemanticsNodes().isNotEmpty()
        }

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
    fun multiProfileFlow_childCreatesProfileAndParentAddsAndDeletesChildProfile() {
        val vm = createTestViewModel()
        composeRule.setContent {
            // The test reads StateFlow.value directly; keep its WhileSubscribed upstream active
            // even if Robolectric's LifecycleOwner has not reached STARTED yet.
            LaunchedEffect(vm) { vm.uiState.collect { } }
            ZabaninoAppRoot(
                viewModel = vm,
                initialRoute = Routes.HOME,
                autoNavigateSplash = false,
            )
        }

        // Wait for the asynchronous repository + Room bootstrap separately from Compose
        // semantics. Calling waitForIdle() inside waitUntil's polling predicate can stall
        // this startup wait on slower CI runners and obscures which readiness condition failed.
        try {
            composeRule.waitUntil(timeoutMillis = 30_000) {
                // Querying semantics lets the Compose test clock/lifecycle advance while the
                // main-dispatched ViewModel bootstrap and Room flows emit their first values.
                val homeReady = composeRule.onAllNodesWithTag("home_profile_switcher")
                    .fetchSemanticsNodes().isNotEmpty()
                val state = vm.uiState.value
                homeReady && !state.isLoading && state.profiles.isNotEmpty()
            }
        } catch (timeout: androidx.compose.ui.test.ComposeTimeoutException) {
            val state = vm.uiState.value
            throw AssertionError(
                "App startup did not finish: isLoading=${state.isLoading}, " +
                    "profiles=${state.profiles.size}, curriculumLoaded=${state.curriculum != null}, " +
                    "contentError=${state.contentError}",
                timeout,
            )
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("home_profile_switcher").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Open Multi-Profile Hub directly from Home header and create a child-created profile ("سارا")
        composeRule.onNodeWithTag("home_profile_switcher").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("profiles_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profiles_list").performScrollToNode(hasTestTag("profile_new_name_input"))
        // Profile creation no longer asks for or exposes a learner age.
        (7..11).forEach { age ->
            composeRule.onAllNodesWithTag("profile_new_name_input_age_$age").assertCountEquals(0)
        }
        composeRule.onNodeWithTag("profile_new_name_input").performTextInput("سارا")
        composeRule.onNodeWithTag("profiles_list").performScrollToNode(hasTestTag("profile_create_button"))
        composeRule.onNodeWithTag("profile_create_button").assertIsEnabled().performClick()

        // Verify child-created profile is active & visible on Home after going back
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.waitForIdle()
            vm.uiState.value.profiles.any { it.nickname == "سارا" && !it.createdByParent }
        }
        composeRule.onNodeWithContentDescription("بازگشت").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("سلام سارا!", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Open Settings -> create the first Parent PIN -> Profiles Tab
        composeRule.onNodeWithContentDescription("تنظیمات").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("settings_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasText("پنل تخصصی کنترل والدین", substring = true))
        composeRule.onNodeWithText("پنل تخصصی کنترل والدین", substring = true).performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parent_pin_setup_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("parent_pin_setup_input").performTextInput("1357")
        composeRule.onNodeWithTag("parent_pin_confirm_input").performTextInput("1357")
        composeRule.onNodeWithTag("parent_setup_recovery_answer_input").performTextInput("Volvo")
        composeRule.onNodeWithTag("parent_pin_setup_submit").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("پروفایل‌ها").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("پروفایل‌ها").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parent_profiles_list").fetchSemanticsNodes().isNotEmpty()
        }

        // 3. Parent creates a brand-new profile ("امیر") from Parent Panel
        composeRule.onNodeWithTag("parent_profiles_list").performScrollToNode(hasTestTag("parent_new_profile_name"))
        composeRule.onNodeWithTag("parent_new_profile_name").performTextInput("امیر")
        composeRule.onNodeWithTag("parent_profiles_list").performScrollToNode(hasTestTag("parent_create_profile_btn"))
        composeRule.onNodeWithTag("parent_create_profile_btn").assertIsEnabled().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.waitForIdle()
            vm.uiState.value.profiles.any { it.nickname == "امیر" && it.createdByParent }
        }

        // 4. Parent deletes the child-created profile ("سارا") with confirmation dialog
        val saraId = vm.uiState.value.profiles.first { it.nickname == "سارا" }.id
        composeRule.onNodeWithTag("parent_profiles_list").performScrollToNode(hasTestTag("profile_delete_$saraId"))
        composeRule.onNodeWithTag("profile_delete_$saraId").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("confirm_delete_profile_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("confirm_delete_profile_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.waitForIdle()
            vm.uiState.value.profiles.none { it.id == saraId }
        }
        assertTrue(vm.uiState.value.profiles.any { it.nickname == "امیر" && it.createdByParent })
    }

    @Test
    fun parentalQuietHoursOverlay_isGentleAndProvidesParentPanelEscape() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val bundle = runBlocking { ContentRepository(AssetContentDataSource(ctx)).loadCurriculum() }
        val vm = createTestViewModel()
        val state = AppUiState(
            isLoading = false,
            curriculum = bundle,
            settings = AppSettings(
                quietHoursEnabled = true,
                quietHoursStartHour = 21,
                quietHoursEndHour = 7,
            ),
        )
        composeRule.setContent {
            ZabaninoAppShell(
                state = state,
                viewModel = vm,
                navController = rememberNavController(),
                initialRoute = Routes.HOME,
                autoNavigateSplash = false,
                currentHourOverride = 22,
            )
        }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parental_rest_guard").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("parental_rest_guard").assertIsDisplayed()
        composeRule.onNodeWithText("ورود به پنل والدین").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parent_pin_setup_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("parent_pin_setup_input").performTextInput("1111")
        composeRule.onNodeWithTag("parent_pin_confirm_input").performTextInput("1111")
        composeRule.onNodeWithTag("parent_setup_recovery_answer_input").performTextInput("Volvo")
        composeRule.onNodeWithTag("parent_pin_setup_submit").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("parental_rest_guard").fetchSemanticsNodes().isEmpty()
        }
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
            ZabaninoAppShell(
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
