package app.zabanino.kids

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.fetchSemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.theme.ZabaninoTheme
import app.zabanino.kids.data.content.AssetContentDataSource
import app.zabanino.kids.data.content.ContentRepository
import app.zabanino.kids.data.model.EducationalGameType
import app.zabanino.kids.data.settings.ThemeMode
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.ui.features.games.GamePlayScreen
import kotlinx.coroutines.runBlocking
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
    fun memoryBoardKeepsHintControlVisibleOnCompactPhone() {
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
        composeRule.onNodeWithTag("memory_match_hint").assertIsDisplayed()
        composeRule.onNodeWithText("راهنما: واژه را ببین و صدایش را بشنو").assertIsDisplayed()
        val memoryBoardBottom = composeRule.onNodeWithTag("memory_match_board")
            .fetchSemanticsNode().boundsInRoot.bottom
        val memoryHintTop = composeRule.onNodeWithTag("memory_match_hint")
            .fetchSemanticsNode().boundsInRoot.top
        assertTrue("Memory hint must not overlap the card grid.", memoryHintTop >= memoryBoardBottom)
    }

    @Test
    fun bingoBoardKeepsHintControlVisibleOnCompactPhone() {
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
        composeRule.onNodeWithTag("vocab_bingo_hint").assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی").assertIsDisplayed()
        val bingoBoardBottom = composeRule.onNodeWithTag("vocab_bingo_board")
            .fetchSemanticsNode().boundsInRoot.bottom
        val bingoHintTop = composeRule.onNodeWithTag("vocab_bingo_hint")
            .fetchSemanticsNode().boundsInRoot.top
        assertTrue("Bingo hint must not overlap the board.", bingoHintTop >= bingoBoardBottom)
    }
}
