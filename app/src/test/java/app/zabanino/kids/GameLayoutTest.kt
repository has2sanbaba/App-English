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
import app.zabanino.kids.ui.features.exercise.ExerciseRunnerScreen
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
        composeRule.onNodeWithTag("exercise_check_answer").performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_retry").assertIsDisplayed()
        composeRule.onAllNodesWithTag("exercise_correct_answer_feedback").assertCountEquals(0)
        composeRule.onAllNodesWithText("دیدن نتیجه").assertCountEquals(0)
        assertEquals(null, result)

        composeRule.onNodeWithTag("exercise_retry").performClick()
        composeRule.onNodeWithText(exercise.correctAnswer).performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_check_answer").performScrollTo().performClick()
        composeRule.onNodeWithText("دیدن نتیجه").performScrollTo().assertIsDisplayed()
        assertEquals(null, result)

        composeRule.onNodeWithText("دیدن نتیجه").performScrollTo().performClick()
        composeRule.onNodeWithText("اصلاح اشتباهات").assertIsDisplayed()
        composeRule.onNodeWithText(exercise.correctAnswer).performScrollTo().performClick()
        composeRule.onNodeWithTag("exercise_check_answer").performScrollTo().performClick()
        composeRule.onNodeWithText("دیدن نتیجه").performScrollTo().performClick()
        assertEquals(0 to 1, result)
    }

    @Test
    fun bingoMistakesDoNotAwardSuccessAndReduceFinalAccuracy() {
        val unit = firstUnit()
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

        composeRule.onNodeWithText(wrongWord!!).performClick()
        assertTrue("A wrong tap must not finish or score the Bingo game.", finalResult == null)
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
