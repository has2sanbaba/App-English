package app.zabanino.kids

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import app.zabanino.kids.core.adaptive.calculateAdaptiveLayoutInfo
import app.zabanino.kids.core.audio.SpeechPlaybackRate
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.theme.ZabaninoTheme
import app.zabanino.kids.data.content.AssetContentDataSource
import app.zabanino.kids.data.content.ContentRepository
import app.zabanino.kids.data.model.EducationalGameType
import app.zabanino.kids.data.model.Exercise
import app.zabanino.kids.data.model.ExercisePair
import app.zabanino.kids.data.model.ExerciseType
import app.zabanino.kids.ui.features.exercise.ExerciseRunnerScreen
import app.zabanino.kids.ui.features.home.HomeDashboardScreen
import app.zabanino.kids.ui.state.AppUiState
import app.zabanino.kids.data.settings.ThemeMode
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.ui.features.games.GamePlayScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-mdpi")
class GameLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun firstUnit() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ContentRepository(AssetContentDataSource(context)).loadCurriculum().units.first()
    }

    @Test
    fun standardPhoneLearningTilesUseTwoEqualSquareColumns() {
        val layout = calculateAdaptiveLayoutInfo(360.dp, 640.dp)
        assertEquals(2, layout.cardGridColumns)
        assertEquals(1f, layout.cardAspectRatio, 0f)
    }

    @Test
    fun slowPronunciationIsSlowerThanNormalPlayback() {
        assertEquals(0.55f, SpeechPlaybackRate.SLOW, 0f)
        assertTrue(SpeechPlaybackRate.SLOW < SpeechPlaybackRate.NORMAL)
    }

    @Test
    fun listenAndCatchShowsWrittenWordAndExampleAfterAnswering() {
        val unit = firstUnit()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.LISTEN_AND_CATCH,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onGameComplete = { _, _ -> },
                        )
                    }
                }
            }
        }

        val target = unit.vocabulary.firstOrNull { word ->
            composeRule.onAllNodesWithTag("vocab_round_target_${word.id}").fetchSemanticsNodes().isNotEmpty()
        }
        requireNotNull(target) { "Listen & Catch should expose its prompt target to UI tests." }
        val wrong = unit.vocabulary.firstOrNull { word ->
            word.id != target.id && composeRule.onAllNodesWithTag("vocab_round_option_${word.id}").fetchSemanticsNodes().isNotEmpty()
        }
        requireNotNull(wrong) { "Listen & Catch should show a distractor option." }
        composeRule.onNodeWithTag("vocab_round_option_${wrong.id}").performScrollTo().performClick()
        composeRule.onAllNodesWithTag("listen_catch_answer_recap").assertCountEquals(0)
        composeRule.onNodeWithTag("vocab_round_option_${target.id}").performScrollTo().performClick()
        composeRule.onNodeWithTag("listen_catch_answer_recap").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun memoryCardsKeepTheirPositionsAfterAMismatchAndUseAResponsiveDeckSize() {
        val unit = firstUnit()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.MEMORY_MATCH,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onGameComplete = { _, _ -> },
                        )
                    }
                }
            }
        }

        val activePairs = unit.vocabulary.filter { word ->
            composeRule.onAllNodesWithTag("memory_pair_word_${word.id}").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals("A compact phone should keep the full six-pair memory deck.", 6, activePairs.size)
        assertEquals(
            activePairs.size * 2,
            activePairs.sumOf { word ->
                composeRule.onAllNodesWithTag("memory_pair_word_${word.id}").fetchSemanticsNodes().size +
                    composeRule.onAllNodesWithTag("memory_pair_meaning_${word.id}").fetchSemanticsNodes().size
            },
        )

        val first = activePairs[0]
        val second = activePairs[1]
        val cardTags = activePairs.flatMap { listOf("memory_pair_word_${it.id}", "memory_pair_meaning_${it.id}") }
        val boardBounds = composeRule.onNodeWithTag("memory_match_board").fetchSemanticsNode().boundsInRoot
        cardTags.forEach { tag ->
            val cardBounds = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            assertTrue("Memory card should stay below the board top.", cardBounds.top >= boardBounds.top - 1f)
            assertTrue("Memory card should fit inside the visible board without scrolling.", cardBounds.bottom <= boardBounds.bottom + 1f)
            assertTrue("Memory card should stay inside the board width.", cardBounds.left >= boardBounds.left - 1f && cardBounds.right <= boardBounds.right + 1f)
        }
        val positionsBefore = cardTags.associateWith { tag ->
            composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.topLeft
        }
        composeRule.onNodeWithTag("memory_pair_word_${first.id}").performClick()
        composeRule.onNodeWithTag("memory_pair_word_${second.id}").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText(first.wordEn, substring = false).fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText(second.wordEn, substring = false).fetchSemanticsNodes().isEmpty()
        }
        val positionsAfter = cardTags.associateWith { tag ->
            composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.topLeft
        }
        assertEquals("A wrong guess must flip cards down without reordering the board.", positionsBefore, positionsAfter)
    }

    @Test
    @Config(qualifiers = "w360dp-h440dp-mdpi")
    fun memoryKeepsTwelveCardsInsideTheAvailableBoardOnShortPhones() {
        val unit = firstUnit()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.MEMORY_MATCH,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onGameComplete = { _, _ -> },
                        )
                    }
                }
            }
        }

        val pairIds = unit.vocabulary.filter { word ->
            composeRule.onAllNodesWithTag("memory_pair_word_${word.id}").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals("Short phones should not reduce the memory deck.", 6, pairIds.size)
        val board = composeRule.onNodeWithTag("memory_match_board").fetchSemanticsNode().boundsInRoot
        pairIds.forEach { word ->
            listOf("memory_pair_word_${word.id}", "memory_pair_meaning_${word.id}").forEach { tag ->
                val bounds = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
                assertTrue("Every card should fit vertically in the short-screen board.", bounds.top >= board.top - 1f && bounds.bottom <= board.bottom + 1f)
                assertTrue("Every card should fit horizontally in the board.", bounds.left >= board.left - 1f && bounds.right <= board.right + 1f)
            }
        }
    }

    @Test
    fun vocabularyMatchingAcceptsEitherSelectionOrder() {
        val exercise = Exercise(
            id = "matching_order_test",
            unitId = "unit_test",
            type = ExerciseType.WORD_MATCHING,
            promptEn = "Match each word to its meaning.",
            promptFa = "واژه‌ها را به معنی درست وصل کن.",
            correctAnswer = "apple=سیب|book=کتاب",
            explanationFa = "",
            pairs = listOf(
                ExercisePair(left = "apple", right = "سیب", imageKey = "apple"),
                ExercisePair(left = "book", right = "کتاب", imageKey = "book"),
            ),
        )
        var evaluatedCorrectly: Boolean? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    ExerciseRunnerScreen(
                        titleFa = "تطبیق واژگان",
                        titleEn = "Word Matching",
                        exercises = listOf(exercise),
                        onBack = {},
                        onPlayAudio = { _, _, _ -> },
                        onPlaySfx = {},
                        onAnswerEvaluated = { _, correct -> evaluatedCorrectly = correct },
                        onFinished = { _, _ -> },
                    )
                }
            }
        }

        // First pair: meaning, then English. Second pair: English, then meaning.
        composeRule.onNodeWithTag("matching_right_سیب").performScrollTo().performClick()
        composeRule.onNodeWithTag("matching_left_apple").performScrollTo().performClick()
        composeRule.onNodeWithTag("matching_left_book").performScrollTo().performClick()
        composeRule.onNodeWithTag("matching_right_کتاب").performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_check_answer").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) { evaluatedCorrectly != null }
        assertEquals(true, evaluatedCorrectly)
    }

    @Test
    fun bookSeriesSelectorHasItsOwnProminentHomeRow() {
        var openedSeries = false
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    HomeDashboardScreen(
                        state = AppUiState(isLoading = false),
                        onOpenUnit = {},
                        onOpenCurriculum = {},
                        onOpenGames = {},
                        onOpenReview = {},
                        onOpenListeningStudio = {},
                        onOpenStarters = {},
                        onOpenCutouts = {},
                        onOpenProgress = {},
                        onOpenSettings = {},
                        onOpenCheckpoint = {},
                        onOpenSeriesLibrary = { openedSeries = true },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("home_active_series_selector").assertIsDisplayed().performClick()
        assertTrue("Tapping the prominent selector should open the book library.", openedSeries)
        composeRule.onAllNodesWithTag("home_quick_tile_series_library").assertCountEquals(0)
    }

    @Test
    fun memoryBoardDoesNotShowRemovedHintGuide() {
        val unit = firstUnit()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.MEMORY_MATCH,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onGameComplete = { _, _ -> },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("memory_match_board").assertIsDisplayed()
        composeRule.onAllNodesWithText("راهنما: واژه را ببین و صدایش را بشنو").assertCountEquals(0)
    }

    @Test
    fun vocabGameCannotAdvanceUntilTheCurrentAnswerIsCorrect() {
        val unit = firstUnit()
        var finalResult: Pair<Int, Int>? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.WORD_QUEST,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onGameComplete = { correct, total -> finalResult = correct to total },
                        )
                    }
                }
            }
        }

        val target = unit.vocabulary.firstOrNull { item ->
            composeRule.onAllNodesWithTag("vocab_round_target_${item.id}").fetchSemanticsNodes().isNotEmpty()
        }
        requireNotNull(target) { "The current vocab clue should expose its target marker." }
        val wrong = unit.vocabulary.firstOrNull { item ->
            item.id != target.id && composeRule.onAllNodesWithTag("vocab_round_option_${item.id}").fetchSemanticsNodes().isNotEmpty()
        }
        requireNotNull(wrong) { "The current vocab round should expose a distractor." }

        composeRule.onNodeWithTag("vocab_round_option_${wrong.id}").performScrollTo().performClick()
        composeRule.onAllNodesWithText("مرحله بعدی").assertCountEquals(0)
        assertEquals(null, finalResult)

        composeRule.onNodeWithTag("vocab_round_option_${target.id}").performScrollTo().performClick()
        composeRule.onNodeWithText("مرحله بعدی").performScrollTo().assertIsDisplayed()
        assertEquals(null, finalResult)
    }

    @Test
    fun exerciseRequiresCorrectAnswerBeforeShowingNextOrFinalStep() {
        val unit = firstUnit()
        val exercise = requireNotNull(unit.exercises.firstOrNull { item ->
            item.options.size > 1 &&
                item.options.any { it.equals(item.correctAnswer, ignoreCase = true) } &&
                item.options.any { !it.equals(item.correctAnswer, ignoreCase = true) }
        }) { "A multiple-choice exercise is required for this retry test." }
        val wrong = exercise.options.first { !it.equals(exercise.correctAnswer, ignoreCase = true) }
        var result: Pair<Int, Int>? = null

        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        ExerciseRunnerScreen(
                            titleFa = unit.titleFa,
                            titleEn = unit.titleEn,
                            exercises = listOf(exercise),
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onFinished = { correct, total -> result = correct to total },
                            allVocab = unit.vocabulary,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText(wrong).performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_check_answer").performClick()
        composeRule.onNodeWithTag("exercise_retry").assertIsDisplayed()
        composeRule.onAllNodesWithTag("exercise_correct_answer_feedback").assertCountEquals(0)
        composeRule.onAllNodesWithText("دیدن نتیجه").assertCountEquals(0)
        assertEquals(null, result)

        composeRule.onNodeWithTag("exercise_retry").performClick()
        composeRule.onNodeWithText(exercise.correctAnswer).performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_check_answer").performClick()
        composeRule.onNodeWithText("دیدن نتیجه").assertIsDisplayed()
        assertEquals(null, result)

        composeRule.onNodeWithText("دیدن نتیجه").performClick()
        composeRule.onNodeWithText("اصلاح اشتباهات").assertIsDisplayed()
        composeRule.onNodeWithText(exercise.correctAnswer).performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_check_answer").performClick()
        composeRule.onNodeWithText("دیدن نتیجه").performClick()
        assertEquals(0 to 1, result)
    }

    @Test
    fun bingoMistakesDoNotAwardSuccessAndReduceFinalAccuracy() {
        val sourceUnit = firstUnit()
        val unit = sourceUnit.copy(vocabulary = sourceUnit.vocabulary.take(4))
        var currentTargetWord = ""
        var finalResult: Pair<Int, Int>? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.VOCAB_BINGO,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, text, _ -> currentTargetWord = text },
                            onPlaySfx = {},
                            onGameComplete = { correct, total -> finalResult = correct to total },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("پخش تلفظ انگلیسی").performClick()
        val firstTarget = currentTargetWord
        assertTrue("Bingo should expose the called word through its audio control.", firstTarget.isNotBlank())
        val wrongWord = unit.vocabulary.firstOrNull { item ->
            item.wordEn != firstTarget &&
                composeRule.onAllNodesWithText(item.wordEn).fetchSemanticsNodes().isNotEmpty()
        }?.wordEn
        assertTrue("The board should offer a non-target word for the wrong-answer check.", !wrongWord.isNullOrBlank())
        val wrongItem = unit.vocabulary.first { it.wordEn == wrongWord }
        val bingoTags = unit.vocabulary.map { "vocab_bingo_cell_${it.id}" }
        val boardPositionsBefore = bingoTags.associateWith { tag ->
            composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        }

        composeRule.onNodeWithText(wrongWord!!).performClick()
        assertTrue("A wrong tap must not finish or score the Bingo game.", finalResult == null)
        val boardPositionsAfter = bingoTags.associateWith { tag ->
            composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        }
        assertEquals("Board cell sizes and positions must remain stable after a wrong choice.", boardPositionsBefore, boardPositionsAfter)
        val wrongCellHeightPx = composeRule.onNodeWithTag("vocab_bingo_cell_${wrongItem.id}")
            .fetchSemanticsNode().boundsInRoot.height
        val minimumCellHeightPx = with(composeRule.density) { 80.dp.toPx() }
        assertTrue("Bingo tiles must remain tall enough to show their icon and wrapped label after feedback appears.", wrongCellHeightPx >= minimumCellHeightPx)
        composeRule.onNodeWithText(firstTarget).performClick()

        var correctCalls = 1
        while (finalResult == null && correctCalls < 9) {
            currentTargetWord = ""
            composeRule.onNodeWithContentDescription("پخش تلفظ انگلیسی").performClick()
            assertTrue("Each Bingo call should provide a target word.", currentTargetWord.isNotBlank())
            composeRule.onNodeWithText(currentTargetWord).performClick()
            correctCalls += 1
        }

        val result = requireNotNull(finalResult) { "Bingo should finish after a winning line or a full board." }
        assertTrue("The wrong tap must be counted in the final denominator.", result.first < result.second)
    }

    @Test
    fun bingoBoardDoesNotShowGenericHintCueOnCompactPhone() {
        val unit = firstUnit()
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides UiLanguage.PERSIAN,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ZabaninoTheme(themeMode = ThemeMode.LIGHT) {
                    Box(Modifier.fillMaxSize()) {
                        GamePlayScreen(
                            gameType = EducationalGameType.VOCAB_BINGO,
                            unit = unit,
                            onBack = {},
                            onPlayAudio = { _, _, _ -> },
                            onPlaySfx = {},
                            onGameComplete = { _, _ -> },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("vocab_bingo_board").assertIsDisplayed()
        composeRule.onAllNodesWithText("راهنمایی").assertCountEquals(0)
        composeRule.onAllNodesWithText("Learning tip").assertCountEquals(0)
    }
}
