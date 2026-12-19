package app.zabanino.kids.ui.features.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.audio.SfxKind
import app.zabanino.kids.core.localization.AppLanguage
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.localization.PersianText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.domain.exercisegenerator.QuizEvaluator
import app.zabanino.kids.data.model.BilingualItem
import app.zabanino.kids.data.model.EducationalGameType
import app.zabanino.kids.data.model.UnitContent
import app.zabanino.kids.data.model.VocabularyItem
import app.zabanino.kids.ui.components.AudioActionRow
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipSpeechCard
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.ProgressPillBar
import app.zabanino.kids.ui.components.SecondaryPillButton
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.components.WordIllustration
import app.zabanino.kids.ui.state.AppUiState
import kotlinx.coroutines.delay

private data class GameCatalogEntry(
    val type: EducationalGameType,
    val titleFa: String,
    val titleEn: String,
    val descFa: String,
    val descEn: String,
    val icon: ImageVector,
    val color: Color,
)

private val gameCatalog = listOf(
    GameCatalogEntry(EducationalGameType.WORD_QUEST, "ماجراجویی واژگان", "Word Quest", "در مسیر نقشه پیش برو و واژه‌ها را کشف کن", "Explore map stages by solving word quests", Icons.Rounded.Map, PetalColors.SkyBlue),
    GameCatalogEntry(EducationalGameType.MEMORY_MATCH, "بازی حافظه کارت‌ها", "Memory Match", "کارت انگلیسی و معنی یا تصویر آن را جفت کن", "Flip cards and match English words to illustrations", Icons.Rounded.ViewModule, PetalColors.Purple),
    GameCatalogEntry(EducationalGameType.PICTURE_DETECTIVE, "کارآگاه تصویرها", "Picture Detective", "با کمک تصویر، واژه درست را پیدا کن", "Use the picture to find the matching word", Icons.Rounded.ImageSearch, PetalColors.Teal),
    GameCatalogEntry(EducationalGameType.LISTEN_AND_CATCH, "گوش بده و شکار کن", "Listen & Catch", "واژهٔ درست را از روی صدا انتخاب کن", "Listen and choose the word you hear", Icons.Rounded.Hearing, PetalColors.WarmOrange),
    GameCatalogEntry(EducationalGameType.SENTENCE_BUILDER, "قطار جمله‌سازی", "Sentence Builder", "کارت‌های کلمه را به ترتیب بچین تا جمله درست شود", "Tap word tiles in order to build an English sentence", Icons.Rounded.Extension, PetalColors.MeadowGreen),
    GameCatalogEntry(EducationalGameType.SPELLING_RACE, "مسابقه املا", "Spelling Race", "حروف به‌هم‌ریخته را مرتب کن و املا را کامل کن", "Arrange letter tiles to spell each English word", Icons.Rounded.Spellcheck, PetalColors.BerryPink),
    GameCatalogEntry(EducationalGameType.VOCAB_BINGO, "بینگو واژگان", "Vocabulary Bingo", "واژه‌های خواسته‌شده را پیدا کن و یک ردیف بساز", "Find the called words and complete a line", Icons.Rounded.GridOn, Color(0xFF2563EB)),
    GameCatalogEntry(EducationalGameType.MYSTERY_BOX, "جعبه معما", "Mystery Box", "جعبه‌های مرموز را باز کن و معمای واژه را حل کن", "Open mystery chests and solve playful riddles", Icons.Rounded.CardGiftcard, PetalColors.SunnyGold),
    GameCatalogEntry(EducationalGameType.DIALOGUE_THEATER, "تئاتر مکالمه", "Dialogue Theater", "در صحنه نمایش پاسخ درست را برای زینو انتخاب کن", "Pick the right line to complete Zino's stage dialogue", Icons.Rounded.TheaterComedy, Color(0xFF9333EA)),
    GameCatalogEntry(EducationalGameType.UNIT_CHALLENGE, "چالش قهرمان یونیت", "Unit Challenge", "ترکیب هیجان‌انگیز شنیداری، تصویر، املا و جمله", "Mixed-skill boss challenge across the whole unit", Icons.Rounded.EmojiEvents, Color(0xFFDC2626)),
)

@Composable
fun GameHubScreen(
    state: AppUiState,
    onLaunchGame: (gameType: EducationalGameType, unitId: String) -> Unit,
    gamesLockedUntilLesson: Boolean = false,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    val adaptive = currentAdaptiveInfo()
    val units = state.unlockedUnits
    var selectedUnitId by rememberSaveable { mutableStateOf(units.firstOrNull()?.id ?: "welcome") }
    val activeUnitId = if (units.any { it.id == selectedUnitId }) {
        selectedUnitId
    } else {
        units.firstOrNull()?.id ?: "welcome"
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(adaptive.cardGridColumns),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hub_intro", span = { GridItemSpan(maxLineSpan) }) {
            PipSpeechCard(
                emotion = if (gamesLockedUntilLesson) PipEmotion.ENCOURAGING else PipEmotion.EXCITED,
                messageFa = if (gamesLockedUntilLesson) {
                    "والدین قفل بازی تا انجام درس امروز را فعال کرده‌اند! اول یک درس یا تمرین انجام بده تا شهر بازی برایت باز شود!"
                } else {
                    "به شهر بازی زبانینو خوش اومدی! یونیت مورد علاقه‌ات رو انتخاب کن و یکی از ۱۰ بازی آموزشی رو شروع کن!"
                },
                messageEn = if (gamesLockedUntilLesson) {
                    "Parents turned on Lesson-First mode! Complete one lesson or quiz today to unlock all 10 games!"
                } else {
                    "Welcome to Zabanino Game City! Pick a unit and enjoy any of our 10 educational games!"
                },
            )
        }

        item(key = "hub_unit_picker", span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = units, key = { it.id }) { u ->
                    FilterChip(
                        selected = u.id == activeUnitId,
                        onClick = { selectedUnitId = u.id },
                        label = {
                            Text(
                                if (u.unitNumber == 0) tr("خوش‌آمد", "Welcome")
                                else tr("یونیت ${u.unitNumber}", "Unit ${u.unitNumber}"),
                            )
                        },
                    )
                }
            }
        }

        items(items = gameCatalog, key = { it.type.name }) { entry ->
            PetalCard(
                onClick = if (gamesLockedUntilLesson) null else ({ onLaunchGame(entry.type, activeUnitId) }),
                borderColor = entry.color.copy(alpha = if (gamesLockedUntilLesson) 0.16f else 0.38f),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(adaptive.cardAspectRatio)
                    .alpha(if (gamesLockedUntilLesson) 0.62f else 1f)
                    .testTag("game_catalog_tile_${entry.type.name}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(entry.color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(entry.icon, contentDescription = null, tint = entry.color)
                    }
                    if (gamesLockedUntilLesson) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = tr(entry.titleFa, entry.titleEn),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!isEnglish) {
                    EnglishText(
                        entry.titleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = entry.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tr(entry.descFa, entry.descEn),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun GamePlayScreen(
    gameType: EducationalGameType,
    unit: UnitContent,
    onBack: () -> Unit,
    onPlayAudio: (assetPath: String?, textEn: String, slow: Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onGameComplete: (score: Int, total: Int) -> Unit,
) {
    val meta = gameCatalog.first { it.type == gameType }
    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr(meta.titleFa, meta.titleEn),
                subtitle = tr(unit.titleFa, unit.titleEn),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            when (gameType) {
                EducationalGameType.MEMORY_MATCH -> MemoryMatchGame(unit, onPlayAudio, onPlaySfx, onGameComplete, onBack)
                EducationalGameType.VOCAB_BINGO -> VocabBingoGame(unit, onPlayAudio, onPlaySfx, onGameComplete, onBack)
                EducationalGameType.SPELLING_RACE -> SpellingRaceGame(unit, onPlayAudio, onPlaySfx, onGameComplete, onBack)
                EducationalGameType.SENTENCE_BUILDER -> SentenceBuilderGame(unit, onPlayAudio, onPlaySfx, onGameComplete, onBack)
                EducationalGameType.DIALOGUE_THEATER -> DialogueTheaterGame(unit, onPlayAudio, onPlaySfx, onGameComplete, onBack)
                else -> MultiRoundVocabGame(gameType, unit, onPlayAudio, onPlaySfx, onGameComplete, onBack)
            }
        }
    }
}

/**
 * Memory Match keeps six complete pairs across screen sizes; the card grid adapts to available space.
 * Persian mode pairs English words with Persian meanings; English mode uses original visuals.
 */
@Composable
private fun MemoryMatchGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN

    data class MemCard(
        val id: Int,
        val pairKey: String,
        val label: String,
        val isWordCard: Boolean,
        val imageKey: String,
        val wordEn: String,
        val audio: String?,
    )

    val adaptive = currentAdaptiveInfo()
    // Keep the full six-pair deck on phones too; only card dimensions/columns adapt to the viewport.
    val requestedPairs = 6
    val initialDeck = remember(unit.id, isEnglish, requestedPairs) {
        val sample = unit.vocabulary.shuffled().take(requestedPairs)
        val cards = mutableListOf<MemCard>()
        sample.forEachIndexed { i, v ->
            cards.add(MemCard(i * 2, v.id, v.wordEn, true, v.imageKey, v.wordEn, v.audioAsset))
            cards.add(MemCard(i * 2 + 1, v.id, v.meaningFa, false, v.imageKey, v.wordEn, v.audioAsset))
        }
        cards.shuffled()
    }
    val deck = remember(unit.id, isEnglish, requestedPairs) {
        androidx.compose.runtime.mutableStateListOf<MemCard>().apply { addAll(initialDeck) }
    }
    if (deck.isEmpty()) {
        GameFinishCard(score = 0, total = 1, onBack = onBack)
        return
    }
    val matchedKeys = remember(unit.id, isEnglish, requestedPairs) { mutableStateListOf<String>() }
    val flippedIds = remember(unit.id, isEnglish, requestedPairs) { mutableStateListOf<Int>() }
    val missedPairKeys = remember(unit.id, isEnglish, requestedPairs) { mutableStateListOf<String>() }
    var moves by rememberSaveable(unit.id, isEnglish, requestedPairs) { mutableIntStateOf(0) }
    var firstPassMoves by rememberSaveable(unit.id, isEnglish, requestedPairs) { mutableIntStateOf(0) }
    var reviewStarted by rememberSaveable(unit.id, isEnglish, requestedPairs) { mutableStateOf(false) }
    var mismatchPending by rememberSaveable(unit.id, isEnglish, requestedPairs) { mutableStateOf(false) }
    var reported by rememberSaveable(unit.id, isEnglish, requestedPairs) { mutableStateOf(false) }

    LaunchedEffect(mismatchPending) {
        if (mismatchPending) {
            delay(650)
            flippedIds.clear()
            // Keep every card in its original fixed-grid position after a mismatch.
            mismatchPending = false
        }
    }

    val allMatched = deck.isNotEmpty() && matchedKeys.size == deck.size / 2
    LaunchedEffect(allMatched, reviewStarted) {
        if (allMatched && !reported) {
            if (!reviewStarted && missedPairKeys.isNotEmpty()) {
                firstPassMoves = moves
                reviewStarted = true
                matchedKeys.clear()
                flippedIds.clear()
                moves = 0
                val reviewCards = initialDeck.filter { it.pairKey in missedPairKeys }.shuffled()
                deck.clear()
                deck.addAll(reviewCards)
            } else {
                reported = true
                onPlaySfx(SfxKind.CELEBRATE)
                // The first-pass accuracy is reported; end review confirms remembered pairs without inflating the score.
                val firstPassPairCount = initialDeck.size / 2
                onComplete(firstPassPairCount, firstPassMoves.coerceAtLeast(firstPassPairCount))
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (allMatched) {
            PipSpeechCard(
                emotion = PipEmotion.CONGRATULATIONS,
                messageFa = if (reviewStarted) "آفرین! جفت‌هایی را که سخت‌تر بودند دوباره پیدا کردی!"
                else "هورا! همه جفت‌ها را در $moves حرکت پیدا کردی!",
                messageEn = if (reviewStarted) "Great memory! You matched the tricky pairs again!"
                else "Hooray! You matched every pair in $moves moves!",
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProgressPillBar(
                    progress = matchedKeys.size.toFloat() / (deck.size / 2).toFloat(),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (reviewStarted) tr("مرور جفت‌ها", "Review pairs") else "${matchedKeys.size}/${deck.size / 2}",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        val boardColumns = when {
            adaptive.widthClass == app.zabanino.kids.core.adaptive.WidthSizeClass.COMPACT -> 3
            adaptive.widthClass == app.zabanino.kids.core.adaptive.WidthSizeClass.MEDIUM -> 4
            else -> 4
        }
        val boardRows = (deck.size + boardColumns - 1) / boardColumns
        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("memory_match_board"),
            contentAlignment = Alignment.Center,
        ) {
            val gap = 8.dp
            val cardWidth = (maxWidth - gap * (boardColumns - 1)) / boardColumns
            val heightLimit = (maxHeight - gap * (boardRows - 1)).coerceAtLeast(1.dp) / boardRows
            // Never impose a minimum larger than the measured row height; that caused overflow on short screens.
            val cardHeight = minOf(cardWidth / 1.2f, heightLimit)
            val illustrationSize = minOf(cardHeight * 0.42f, 50.dp)
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                deck.chunked(boardColumns).forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        rowCards.forEach { card ->
                            val isMatched = card.pairKey in matchedKeys
                            val isFaceUp = isMatched || card.id in flippedIds
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight)
                                    .clip(RoundedCornerShape(18.dp))
                                    .testTag(if (card.isWordCard) "memory_pair_word_${card.pairKey}" else "memory_pair_meaning_${card.pairKey}")
                                    .background(
                                        when {
                                            isMatched -> PetalColors.MeadowGreenLight
                                            isFaceUp -> MaterialTheme.colorScheme.primaryContainer
                                            else -> PetalColors.Purple
                                        },
                                    )
                                    .border(
                                        2.dp,
                                        if (isMatched) PetalColors.MeadowGreen else Color.Transparent,
                                        RoundedCornerShape(18.dp),
                                    )
                                    .clickable(enabled = !isMatched && !mismatchPending) {
                                        if (card.id in flippedIds) return@clickable
                                        if (flippedIds.size == 2) flippedIds.clear()
                                        flippedIds.add(card.id)
                                        if (card.isWordCard) onPlayAudio(card.audio, card.wordEn, false)
                                        if (flippedIds.size == 2) {
                                            moves += 1
                                            val first = deck.first { it.id == flippedIds[0] }
                                            val second = deck.first { it.id == flippedIds[1] }
                                            if (first.pairKey == second.pairKey) {
                                                matchedKeys.add(first.pairKey)
                                                flippedIds.clear()
                                                onPlaySfx(SfxKind.CORRECT)
                                            } else {
                                                if (!reviewStarted) {
                                                    if (first.pairKey !in missedPairKeys) missedPairKeys.add(first.pairKey)
                                                    if (second.pairKey !in missedPairKeys) missedPairKeys.add(second.pairKey)
                                                }
                                                mismatchPending = true
                                                onPlaySfx(SfxKind.TRY_AGAIN)
                                            }
                                        }
                                    }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isFaceUp) {
                                    if (card.isWordCard) {
                                        EnglishText(
                                            text = card.wordEn,
                                            style = if (cardHeight < 64.dp) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    } else if (isEnglish) {
                                        WordIllustration(
                                            visualTag = card.imageKey.ifBlank { card.wordEn },
                                            wordEn = card.wordEn,
                                            size = illustrationSize,
                                        )
                                    } else {
                                        PersianText(
                                            text = card.label,
                                            style = if (cardHeight < 64.dp) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = tr("کارت بسته", "Hidden card"),
                                        modifier = Modifier.size(minOf(28.dp, cardHeight * 0.5f)),
                                        tint = Color.White,
                                    )
                                }
                            }
                        }
                        repeat(boardColumns - rowCards.size) {
                            Spacer(modifier = Modifier.weight(1f).height(cardHeight))
                        }
                    }
                }
            }
        }

        if (allMatched) {
            PrimaryPillButton(
                text = tr("بازگشت به شهر بازی", "Back to Game City"),
                icon = Icons.Rounded.Check,
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack,
            )
        }
    }
}

/**
 * Vocabulary Bingo uses a unique 2x2 or 3x3 board sized to the unit's real vocabulary.
 */
@Composable
private fun VocabBingoGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    if (unit.vocabulary.isEmpty()) {
        GameFinishCard(score = 0, total = 1, onBack = onBack)
        return
    }
    val board = remember(unit.id) {
        val uniqueWords = unit.vocabulary.filter { it.wordEn.isNotBlank() }
            .distinctBy { it.wordEn.trim().lowercase() }
            .shuffled()
        uniqueWords.take(if (uniqueWords.size >= 9) 9 else uniqueWords.size.coerceAtMost(4))
    }
    if (board.isEmpty()) {
        GameFinishCard(score = 0, total = 1, onBack = onBack)
        return
    }
    val boardSide = when {
        board.size >= 9 -> 3
        board.size >= 4 -> 2
        else -> board.size.coerceAtLeast(1)
    }
    val callOrder = remember(unit.id, board) { board.indices.shuffled() }
    var callCursor by rememberSaveable(unit.id) { mutableIntStateOf(0) }
    val markedIndices = remember(unit.id) { mutableStateListOf<Int>() }
    val reviewTargets = remember(unit.id) { mutableStateListOf<VocabularyItem>() }
    var wrongTapIdx by rememberSaveable(unit.id) { mutableIntStateOf(-1) }
    var wrongAttempts by rememberSaveable(unit.id) { mutableIntStateOf(0) }
    var reviewMode by rememberSaveable(unit.id) { mutableStateOf(false) }
    var reviewIndex by rememberSaveable(unit.id) { mutableIntStateOf(0) }
    var reviewAttempt by rememberSaveable(unit.id) { mutableIntStateOf(0) }
    var reviewWrong by rememberSaveable(unit.id) { mutableStateOf(false) }
    var won by rememberSaveable(unit.id) { mutableStateOf(false) }

    val targetIndex = callOrder.getOrNull(callCursor)
    val calledTarget = targetIndex?.let { board[it] }
    val targetVocab = if (reviewMode) reviewTargets.getOrNull(reviewIndex) else calledTarget

    fun hasBingoLine(marked: List<Int>): Boolean {
        if (board.size < 4) return board.indices.all { it in marked }
        val rows = (0 until boardSide).map { row -> (0 until boardSide).map { row * boardSide + it } }
        val columns = (0 until boardSide).map { column -> (0 until boardSide).map { it * boardSide + column } }
        val diagonals = listOf(
            (0 until boardSide).map { it * boardSide + it },
            (0 until boardSide).map { it * boardSide + (boardSide - 1 - it) },
        )
        return (rows + columns + diagonals).any { line -> line.all { it in marked } }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (won) {
            PipSpeechCard(
                emotion = PipEmotion.CELEBRATING,
                messageFa = "بینگو! یک ردیف کامل را درست علامت زدی و همه اشتباه‌ها را هم دوباره مرور کردی!",
                messageEn = "BINGO! You completed the line and reviewed the missed words too!",
            )
        } else if (targetVocab != null) {
            PetalCard(modifier = Modifier.height(176.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isEnglish) {
                        WordIllustration(targetVocab.imageKey.ifBlank { targetVocab.wordEn }, targetVocab.wordEn, size = 48.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (reviewMode) tr("حالا واژه‌های دشوار را دوباره پیدا کن:", "Find a tricky word again:")
                            else tr("واژهٔ هدف را روی صفحه پیدا کن:", "Find this word on your board:"),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                        )
                        if (!isEnglish) {
                            PersianText(targetVocab.meaningFa, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                        } else {
                            EnglishText("Listen, look, and find the matching word.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, maxLines = 2)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                AudioActionRow(
                    onPlayNormal = { onPlayAudio(targetVocab.audioAsset, targetVocab.wordEn, false) },
                    onPlaySlow = { onPlayAudio(targetVocab.audioAsset, targetVocab.wordEn, true) },
                )
                Box(Modifier.fillMaxWidth().height(20.dp), contentAlignment = Alignment.CenterStart) {
                    if (!won && ((wrongTapIdx in board.indices && !reviewMode) || reviewWrong)) {
                        Text(
                            text = if (reviewMode) tr("این گزینه درست نیست؛ دوباره تلاش کن.", "Not quite. Try again.")
                            else tr("این گزینه درست نیست؛ دوباره گوش بده.", "Not quite. Listen and try again."),
                            style = MaterialTheme.typography.labelSmall,
                            color = PetalColors.BerryPink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("vocab_bingo_board"),
            contentAlignment = Alignment.Center,
        ) {
            val gap = 8.dp
            val rows = (board.size + boardSide - 1) / boardSide
            val cellWidth = (maxWidth - gap * (boardSide - 1)) / boardSide
            val cellHeight = minOf(cellWidth, (maxHeight - gap * (rows - 1)).coerceAtLeast(1.dp) / rows).coerceAtLeast(56.dp)
            val illustrationSize = (cellHeight * 0.30f).coerceAtMost(38.dp).coerceAtLeast(22.dp)
            Column(verticalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.fillMaxWidth()) {
                board.chunked(boardSide).forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        rowItems.forEachIndexed { offset, item ->
                            val idx = rowIndex * boardSide + offset
                            val isMarked = !reviewMode && idx in markedIndices
                            val isWrong = wrongTapIdx == idx && !isMarked
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("vocab_bingo_cell_${item.id}")
                                    .background(
                                        when {
                                            isMarked -> PetalColors.MeadowGreenLight
                                            isWrong -> PetalColors.BerryPinkLight
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                    )
                                    .border(
                                        2.dp,
                                        when {
                                            isMarked -> PetalColors.MeadowGreen
                                            isWrong -> PetalColors.BerryPink
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                        RoundedCornerShape(16.dp),
                                    )
                                    .clickable(enabled = !won && !isMarked && targetVocab != null) {
                                        if (item.wordEn.equals(targetVocab?.wordEn, ignoreCase = true)) {
                                            wrongTapIdx = -1
                                            reviewWrong = false
                                            onPlaySfx(SfxKind.CORRECT)
                                            if (reviewMode) {
                                                if (reviewIndex < reviewTargets.lastIndex) {
                                                    reviewIndex += 1
                                                    reviewAttempt = 0
                                                } else {
                                                    won = true
                                                    onPlaySfx(SfxKind.CELEBRATE)
                                                    onComplete(markedIndices.size, markedIndices.size + wrongAttempts)
                                                }
                                            } else {
                                                markedIndices.add(idx)
                                                if (hasBingoLine(markedIndices) || callCursor >= callOrder.lastIndex) {
                                                    if (reviewTargets.isNotEmpty()) {
                                                        reviewTargets.shuffle()
                                                        reviewMode = true
                                                        reviewIndex = 0
                                                        reviewAttempt = 0
                                                    } else {
                                                        won = true
                                                        onPlaySfx(SfxKind.CELEBRATE)
                                                        onComplete(markedIndices.size, markedIndices.size + wrongAttempts)
                                                    }
                                                } else {
                                                    callCursor += 1
                                                }
                                            }
                                        } else {
                                            if (reviewMode) {
                                                reviewWrong = true
                                                reviewAttempt += 1
                                            } else {
                                                wrongTapIdx = idx
                                                wrongAttempts += 1
                                                if (calledTarget != null && reviewTargets.none { it.id == calledTarget.id }) {
                                                    reviewTargets.add(calledTarget)
                                                }
                                            }
                                            onPlaySfx(SfxKind.TRY_AGAIN)
                                        }
                                    }
                                    .padding(5.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    WordIllustration(item.imageKey.ifBlank { item.category }, item.wordEn, size = illustrationSize)
                                    EnglishText(
                                        text = item.wordEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        repeat(boardSide - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f).height(cellHeight))
                        }
                    }
                }
            }
        }

        if (won) {
            PrimaryPillButton(
                text = tr("پایان بازی", "Finish Game"),
                icon = Icons.Rounded.Check,
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack,
            )
        }
    }
}

/**
 * Spelling Race Game with Clear ✓/✗ Pedagogical Feedback!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellingRaceGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    val words = remember(unit.id) {
        unit.vocabulary
            .filter { v -> v.wordEn.filter { it.isLetter() }.length in 3..9 }
            .shuffled()
            .take(5)
            .ifEmpty { unit.vocabulary.take(5) }
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    val roundScrollState = rememberScrollState()
    LaunchedEffect(round) { roundScrollState.scrollTo(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var isReviewRound by rememberSaveable { mutableStateOf(false) }
    val reviewQueue = remember(unit.id) { mutableStateListOf<app.zabanino.kids.data.model.VocabularyItem>() }
    var checked by rememberSaveable(round, isReviewRound) { mutableStateOf(false) }
    var wasCorrect by rememberSaveable(round, isReviewRound) { mutableStateOf(false) }
    var hadWrongAttempt by rememberSaveable(round, isReviewRound) { mutableStateOf(false) }
    var attemptShuffle by rememberSaveable(round, isReviewRound) { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val active = if (isReviewRound) reviewQueue.getOrNull(round) else words.getOrNull(round)
    val targetLetters = remember(active?.id) { active?.wordEn?.filter { it.isLetter() }?.lowercase().orEmpty() }
    val pool = remember(active?.id, round, isReviewRound, attemptShuffle) {
        val orig = targetLetters.map { it.toString() }
        val sh = orig.shuffled()
        if (sh == orig && orig.size > 1) orig.reversed() else sh
    }
    val chosen = remember(unit.id, round, isReviewRound) { mutableStateListOf<Int>() }
    val built = chosen.mapNotNull { pool.getOrNull(it) }.joinToString("")

    if (done || active == null) {
        GameFinishCard(score = score, total = words.size, onBack = onBack)
        return
    }

    Column(
        modifier = Modifier.verticalScroll(roundScrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(
            progress = if (isReviewRound) 1f else (round + 1).toFloat() / words.size.coerceAtLeast(1).toFloat(),
        )
        if (isReviewRound) TagPill(text = tr("مرور واژه‌های سخت", "Reviewing tricky words"), color = PetalColors.WarmOrange)
        PetalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WordIllustration(active.imageKey.ifBlank { active.category }, active.wordEn, size = 68.dp)
                Column(modifier = Modifier.weight(1f)) {
                    if (!isEnglish) {
                        PersianText(active.meaningFa, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        tr("املای انگلیسی این واژه را بساز:", "Look at the picture & listen to spell the English word:"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            AudioActionRow(
                onPlayNormal = { onPlayAudio(active.audioAsset, active.wordEn, false) },
                onPlaySlow = { onPlayAudio(active.audioAsset, active.wordEn, true) },
            )
        }

        PetalCard(
            containerColor = when {
                checked && wasCorrect -> PetalColors.MeadowGreenLight
                checked && !wasCorrect -> PetalColors.BerryPinkLight
                else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            },
        ) {
            EnglishText(
                text = built.ifBlank { "_ ".repeat(targetLetters.length).trim() },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pool.forEachIndexed { idx, ch ->
                val used = idx in chosen
                Surface(
                    onClick = { if (!checked) { if (used) chosen.remove(idx) else chosen.add(idx) } },
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 50.dp, minHeight = 50.dp)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                        EnglishText(ch.uppercase(), style = MaterialTheme.typography.titleLarge, color = if (used) Color.White else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        if (checked) {
            PipSpeechCard(
                emotion = if (wasCorrect) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                messageFa = if (wasCorrect) "آفرین! املای «${active.wordEn}» (${active.meaningFa}) کاملاً درست بود!"
                else "هنوز درست نیست؛ یک بار دیگر تلاش کن.",
                messageEn = if (wasCorrect) "Brilliant! You spelled \"${active.wordEn}\" perfectly!"
                else "Not quite yet. Give it another try!",
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (!checked) {
                SecondaryPillButton(
                    text = tr("پاک", "Clear"),
                    icon = Icons.Rounded.Refresh,
                    onClick = { chosen.clear() },
                )
                PrimaryPillButton(
                    text = tr("تایید", "Check"),
                    icon = Icons.Rounded.Check,
                    enabled = built.length == targetLetters.length,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        wasCorrect = built.equals(targetLetters, ignoreCase = true)
                        checked = true
                        if (wasCorrect) {
                            if (!isReviewRound && !hadWrongAttempt) score += 1
                            onPlaySfx(SfxKind.CORRECT)
                        } else {
                            hadWrongAttempt = true
                            onPlaySfx(SfxKind.TRY_AGAIN)
                        }
                    },
                )
            } else if (!wasCorrect) {
                PrimaryPillButton(
                    text = tr("دوباره تلاش کن", "Try Again"),
                    icon = Icons.Rounded.Refresh,
                    containerColor = PetalColors.WarmOrange,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        checked = false
                        wasCorrect = false
                        chosen.clear()
                        attemptShuffle += 1
                    },
                )
            } else {
                PrimaryPillButton(
                    text = if (round < words.lastIndex || (!isReviewRound && reviewQueue.isNotEmpty() && round == words.lastIndex) || (isReviewRound && round < reviewQueue.lastIndex)) tr("واژه بعدی", "Next Word") else tr("دیدن نتیجه", "See Result"),
                    icon = Icons.Rounded.Check,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (!isReviewRound && hadWrongAttempt && reviewQueue.none { it.id == active.id }) {
                            reviewQueue.add(active)
                        }
                        when {
                            !isReviewRound && round < words.lastIndex -> round += 1
                            !isReviewRound && reviewQueue.isNotEmpty() -> {
                                reviewQueue.shuffle()
                                isReviewRound = true
                                round = 0
                            }
                            isReviewRound && round < reviewQueue.lastIndex -> round += 1
                            else -> {
                                done = true
                                onPlaySfx(SfxKind.CELEBRATE)
                                onComplete(score, words.size)
                            }
                        }
                    },
                )
            }
        }
    }
}

/**
 * Sentence Builder Game with Clear ✓/✗ Feedback + Zero Persian in EN!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBuilderGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    val sentences = remember(unit.id) {
        unit.grammarPatterns.flatMap { it.examples }.shuffled().take(5).ifEmpty {
            unit.vocabulary.shuffled().take(4).map { BilingualItem(it.exampleEn, it.exampleFa, it.exampleAudioAsset) }
        }
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    val roundScrollState = rememberScrollState()
    LaunchedEffect(round) { roundScrollState.scrollTo(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var isReviewRound by rememberSaveable { mutableStateOf(false) }
    val reviewQueue = remember(unit.id) { mutableStateListOf<BilingualItem>() }
    var checked by rememberSaveable(round, isReviewRound) { mutableStateOf(false) }
    var wasCorrect by rememberSaveable(round, isReviewRound) { mutableStateOf(false) }
    var hadWrongAttempt by rememberSaveable(round, isReviewRound) { mutableStateOf(false) }
    var attemptShuffle by rememberSaveable(round, isReviewRound) { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val active = if (isReviewRound) reviewQueue.getOrNull(round) else sentences.getOrNull(round)
    val tokens = remember(active?.en, isReviewRound, round) { active?.en?.replace(".", "")?.replace("?", "")?.replace("!", "")?.split(" ")?.filter { it.isNotBlank() }.orEmpty() }
    val pool = remember(active?.en, round, isReviewRound, attemptShuffle) {
        val sh = tokens.shuffled()
        if (sh == tokens && tokens.size > 1) tokens.reversed() else sh
    }
    val picked = remember(unit.id, round, isReviewRound) { mutableStateListOf<Int>() }
    val built = picked.mapNotNull { pool.getOrNull(it) }.joinToString(" ")

    if (done || active == null) {
        GameFinishCard(score = score, total = sentences.size, onBack = onBack)
        return
    }

    Column(
        modifier = Modifier.verticalScroll(roundScrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(
            progress = if (isReviewRound) 1f else (round + 1).toFloat() / sentences.size.coerceAtLeast(1).toFloat(),
        )
        if (isReviewRound) TagPill(text = tr("مرور جمله‌های سخت", "Reviewing tricky sentences"), color = PetalColors.WarmOrange)
        PetalCard {
            Text(
                tr("این جمله را به انگلیسی بساز:", "Listen and arrange the words to build the sentence:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            if (!isEnglish) {
                Spacer(Modifier.height(6.dp))
                PersianText(active.fa, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
            AudioActionRow(
                onPlayNormal = { onPlayAudio(active.audioAsset, active.en, false) },
                onPlaySlow = { onPlayAudio(active.audioAsset, active.en, true) },
                normalLabelFa = "بشنو جمله",
                normalLabelEn = "Listen Sentence",
            )
        }

        PetalCard(
            containerColor = when {
                checked && wasCorrect -> PetalColors.MeadowGreenLight
                checked && !wasCorrect -> PetalColors.BerryPinkLight
                else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            },
        ) {
            EnglishText(built.ifBlank { "..." }, style = MaterialTheme.typography.titleLarge)
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pool.forEachIndexed { idx, token ->
                val used = idx in picked
                Surface(
                    onClick = { if (!checked) { if (used) picked.remove(idx) else picked.add(idx) } },
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                        EnglishText(token, style = MaterialTheme.typography.titleMedium, color = if (used) Color.White else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        if (checked) {
            PipSpeechCard(
                emotion = if (wasCorrect) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                messageFa = if (wasCorrect) "عالیه! جمله «${active.en}» را کاملاً درست ساختی!"
                else "هنوز درست نیست؛ جمله را دوباره بساز.",
                messageEn = if (wasCorrect) "Awesome! \"${active.en}\" is spot on!"
                else "Not quite. Build the sentence again!",
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (!checked) {
                SecondaryPillButton(
                    text = tr("پاک", "Clear"),
                    icon = Icons.Rounded.Refresh,
                    onClick = { picked.clear() },
                )
                PrimaryPillButton(
                    text = tr("بررسی", "Check"),
                    icon = Icons.Rounded.Check,
                    enabled = picked.size == tokens.size,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val expected = tokens.joinToString(" ")
                        wasCorrect = built.equals(expected, ignoreCase = true)
                        checked = true
                        if (wasCorrect) {
                            if (!isReviewRound && !hadWrongAttempt) score += 1
                            onPlaySfx(SfxKind.CORRECT)
                        } else {
                            hadWrongAttempt = true
                            onPlaySfx(SfxKind.TRY_AGAIN)
                        }
                    },
                )
            } else if (!wasCorrect) {
                PrimaryPillButton(
                    text = tr("دوباره تلاش کن", "Try Again"),
                    icon = Icons.Rounded.Refresh,
                    containerColor = PetalColors.WarmOrange,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        checked = false
                        wasCorrect = false
                        picked.clear()
                        attemptShuffle += 1
                    },
                )
            } else {
                PrimaryPillButton(
                    text = if (round < sentences.lastIndex || (!isReviewRound && reviewQueue.isNotEmpty() && round == sentences.lastIndex) || (isReviewRound && round < reviewQueue.lastIndex)) tr("جمله بعدی", "Next Sentence") else tr("دیدن نتیجه", "See Result"),
                    icon = Icons.Rounded.Check,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (!isReviewRound && hadWrongAttempt && reviewQueue.none { it.en == active.en }) {
                            reviewQueue.add(active)
                        }
                        when {
                            !isReviewRound && round < sentences.lastIndex -> round += 1
                            !isReviewRound && reviewQueue.isNotEmpty() -> {
                                reviewQueue.shuffle()
                                isReviewRound = true
                                round = 0
                            }
                            isReviewRound && round < reviewQueue.lastIndex -> round += 1
                            else -> {
                                done = true
                                onPlaySfx(SfxKind.CELEBRATE)
                                onComplete(score, sentences.size)
                            }
                        }
                    },
                )
            }
        }
    }
}

/**
 * Dialogue Theater Game with ✓/✗ Visual Feedback and Reply Audio!
 */
@Composable
private fun DialogueTheaterGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    val lines = unit.dialogues.firstOrNull()?.lines ?: emptyList()
    val baseRounds = remember(unit.id) {
        (0 until lines.size - 1 step 2).map { i -> lines[i] to lines[i + 1] }
    }
    var roundSequence by remember(unit.id) { mutableStateOf(baseRounds.indices.toList()) }
    var round by rememberSaveable { mutableIntStateOf(0) }
    val roundScrollState = rememberScrollState()
    LaunchedEffect(round) { roundScrollState.scrollTo(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var chosenReply by rememberSaveable(round) { mutableStateOf<String?>(null) }
    var wrongReply by rememberSaveable(round) { mutableStateOf<String?>(null) }
    var hadWrongAttempt by rememberSaveable(round) { mutableStateOf(false) }
    var attemptShuffle by rememberSaveable(round) { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val isReviewRound = round >= baseRounds.size
    val questionIndex = roundSequence.getOrNull(round)
    val pair = questionIndex?.let(baseRounds::getOrNull)
    if (done || pair == null) {
        GameFinishCard(score = score, total = baseRounds.size.coerceAtLeast(1), onBack = onBack)
        return
    }

    val (promptLine, correctReply) = pair
    val distractors = remember(questionIndex, attemptShuffle) {
        (lines.map { it.textEn } + unit.vocabulary.map { it.exampleEn })
            .distinct()
            .filter { !it.equals(correctReply.textEn, ignoreCase = true) }
            .shuffled()
            .take(2)
    }
    val options = remember(questionIndex, attemptShuffle) {
        val unordered = distractors + correctReply.textEn
        val shuffled = unordered.shuffled()
        if (shuffled == unordered && shuffled.size > 1) shuffled.reversed() else shuffled
    }
    val submitted = chosenReply != null || wrongReply != null
    val isRight = chosenReply.equals(correctReply.textEn, ignoreCase = true)

    Column(
        modifier = Modifier.verticalScroll(roundScrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(
            progress = if (isReviewRound) 1f else (round + 1).toFloat() / baseRounds.size.coerceAtLeast(1).toFloat(),
        )
        TagPill(
            text = if (isReviewRound) tr("مرور مکالمه‌های دشوار", "Reviewing tricky dialogues")
            else tr("صحنه ${round + 1} از ${baseRounds.size}", "Scene ${round + 1}/${baseRounds.size}"),
            color = MaterialTheme.colorScheme.primary,
        )
        PipSpeechCard(
            emotion = PipEmotion.TEACHING,
            messageFa = "${promptLine.speaker} می‌گوید: «${promptLine.textFa}». بهترین پاسخ انگلیسی کدام است؟",
            messageEn = "${promptLine.speaker} says: \"${promptLine.textEn}\". Pick the best spoken reply!",
            englishSubtitle = if (isEnglish) null else promptLine.textEn,
        )
        AudioActionRow(
            onPlayNormal = { onPlayAudio(promptLine.audioAsset, promptLine.textEn, false) },
            onPlaySlow = { onPlayAudio(promptLine.audioAsset, promptLine.textEn, true) },
        )


        options.forEach { reply ->
            val isSelected = chosenReply == reply
            val isWrongAttempt = wrongReply == reply
            val isCorrectOpt = reply.equals(correctReply.textEn, ignoreCase = true)
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = when {
                    isSelected && isCorrectOpt -> PetalColors.MeadowGreenLight
                    isWrongAttempt -> PetalColors.BerryPinkLight
                    else -> MaterialTheme.colorScheme.surface
                },
                borderColor = when {
                    isSelected && isCorrectOpt -> PetalColors.MeadowGreen
                    isWrongAttempt -> PetalColors.BerryPink
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                onClick = if (chosenReply != null || wrongReply != null) null else ({
                    if (isCorrectOpt) {
                        chosenReply = reply
                        wrongReply = null
                        if (!isReviewRound && !hadWrongAttempt) score += 1
                        onPlaySfx(SfxKind.CORRECT)
                    } else {
                        hadWrongAttempt = true
                        wrongReply = reply
                        onPlaySfx(SfxKind.TRY_AGAIN)
                    }
                }),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    EnglishText(reply, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    if (isSelected && isCorrectOpt) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = PetalColors.MeadowGreen)
                    } else if (isWrongAttempt) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = PetalColors.BerryPink)
                    }
                }
            }
        }

        if (submitted) {
            PipSpeechCard(
                emotion = if (isRight) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                messageFa = if (isRight) "عالی بازی کردی! پاسخ «${correctReply.textEn}» (${correctReply.textFa}) کاملاً درست بود!"
                else "این پاسخ درست نیست؛ یک گزینهٔ دیگر را امتحان کن.",
                messageEn = if (isRight) "Bravo! \"${correctReply.textEn}\" is the perfect reply!"
                else "Not quite. Try another answer!",
            )
            if (isRight) {
                AudioActionRow(
                    onPlayNormal = { onPlayAudio(correctReply.audioAsset, correctReply.textEn, false) },
                    onPlaySlow = { onPlayAudio(correctReply.audioAsset, correctReply.textEn, true) },
                    normalLabelFa = "بشنو پاسخ درست",
                    normalLabelEn = "Hear Best Reply",
                )
                PrimaryPillButton(
                    text = if (round < roundSequence.lastIndex) tr("صحنه بعدی", "Next Scene") else tr("پایان نمایش", "Finish Show"),
                    icon = Icons.Rounded.Check,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (!isReviewRound && hadWrongAttempt && questionIndex !in roundSequence.drop(baseRounds.size)) {
                            roundSequence = roundSequence + questionIndex
                        }
                        if (!isReviewRound && round == baseRounds.lastIndex && roundSequence.size > baseRounds.size) {
                            roundSequence = roundSequence.take(baseRounds.size) + roundSequence.drop(baseRounds.size).shuffled()
                        }
                        if (round < roundSequence.lastIndex) {
                            round += 1
                        } else {
                            done = true
                            onPlaySfx(SfxKind.CELEBRATE)
                            onComplete(score, baseRounds.size)
                        }
                    },
                )
            } else {
                PrimaryPillButton(
                    text = tr("دوباره تلاش کن", "Try Again"),
                    icon = Icons.Rounded.Refresh,
                    containerColor = PetalColors.WarmOrange,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        wrongReply = null
                        attemptShuffle += 1
                    },
                )
            }
        }
    }
}

/**
 * Shared multi-round interactive engine powering:
 * WORD_QUEST, PICTURE_DETECTIVE, LISTEN_AND_CATCH, MYSTERY_BOX, and UNIT_CHALLENGE.
 * Now features:
 * - Zero Persian leaks in English mode
 * - Working 50/50 answer-elimination assist
 * - Clear ✓/✗ visual selection feedback + wrong-vs-right educational breakdown + audio pronunciation!
 */
@Composable
private fun MultiRoundVocabGame(
    gameType: EducationalGameType,
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    val baseRounds: List<VocabularyItem> = remember(unit.id, gameType) {
        unit.vocabulary.shuffled().take(6)
    }
    val rounds = remember(unit.id, gameType) {
        androidx.compose.runtime.mutableStateListOf<VocabularyItem>().apply { addAll(baseRounds) }
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    val roundScrollState = rememberScrollState()
    LaunchedEffect(round) { roundScrollState.scrollTo(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var chosenId by rememberSaveable(round) { mutableStateOf<String?>(null) }
    var wrongChoiceId by rememberSaveable(round) { mutableStateOf<String?>(null) }
    var hadWrongAttempt by rememberSaveable(round) { mutableStateOf(false) }
    var attemptShuffle by rememberSaveable(round) { mutableIntStateOf(0) }
    var hintUsed by rememberSaveable(round) { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf(false) }
    var boxOpened by rememberSaveable(round) { mutableStateOf(gameType != EducationalGameType.MYSTERY_BOX) }

    val isReviewRound = round >= baseRounds.size
    val target = rounds.getOrNull(round)
    if (done || target == null) {
        GameFinishCard(score = score, total = baseRounds.size.coerceAtLeast(1), onBack = onBack)
        return
    }

    val options = remember(round, gameType, attemptShuffle) {
        val distractors = unit.vocabulary.filter { it.id != target.id }.shuffled().take(3)
        val shuffled = (distractors + target).shuffled()
        if (shuffled == (distractors + target) && shuffled.size > 1) shuffled.reversed() else shuffled
    }
    val eliminatedIds = remember(round, hintUsed, attemptShuffle) {
        if (!hintUsed) emptySet()
        else options.filter { it.id != target.id }.take(2).map { it.id }.toSet()
    }
    val submitted = chosenId != null
    val isCorrect = chosenId == target.id

    Column(
        modifier = Modifier.verticalScroll(roundScrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(
            progress = if (isReviewRound) 1f else (round + 1).toFloat() / baseRounds.size.coerceAtLeast(1).toFloat(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TagPill(
                text = if (isReviewRound) {
                    tr("مرور اشتباه‌ها", "Reviewing missed questions")
                } else {
                    tr("مرحله ${round + 1} از ${baseRounds.size}", "Stage ${round + 1}/${baseRounds.size}")
                },
                color = MaterialTheme.colorScheme.primary,
            )
            TagPill(text = tr("امتیاز: $score", "Score: $score"), color = PetalColors.MeadowGreen)
        }

        if (!boxOpened) {
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    boxOpened = true
                    onPlaySfx(SfxKind.TAP)
                },
                containerColor = PetalColors.SunnyGoldLight,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = PetalColors.WarmOrange, modifier = Modifier.size(64.dp))
                    Text(tr("روی جعبه معما ضربه بزن تا باز شود!", "Tap the Mystery Box to open your clue!"), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                }
            }
            return
        }

        PetalCard(
            modifier = Modifier.fillMaxWidth().testTag("vocab_round_target_${target.id}"),
        ) {
            when (gameType) {
                EducationalGameType.PICTURE_DETECTIVE -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        WordIllustration(target.imageKey.ifBlank { target.category }, target.wordEn, size = 96.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("کارآگاه! این تصویر کدام واژه انگلیسی است؟", "Detective! Which English word matches this illustration?"), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        if (!isEnglish) {
                            PersianText(target.meaningFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                EducationalGameType.LISTEN_AND_CATCH -> {
                    AudioActionRow(
                        onPlayNormal = { onPlayAudio(target.audioAsset, target.wordEn, false) },
                        onPlaySlow = { onPlayAudio(target.audioAsset, target.wordEn, true) },
                    )
                }
                EducationalGameType.MYSTERY_BOX -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WordIllustration(target.imageKey.ifBlank { target.category }, target.wordEn, size = 64.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("معمای داخل جعبه:", "Mystery Box Riddle:"), style = MaterialTheme.typography.titleSmall, color = PetalColors.WarmOrange, fontWeight = FontWeight.Bold)
                            if (!isEnglish) {
                                PersianText("معنی آن «${target.meaningFa}» است و در این جمله می‌آید:", style = MaterialTheme.typography.bodyMedium)
                            }
                            EnglishText(target.exampleEn.replace(target.wordEn, "____", ignoreCase = true), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                else -> {
                    // WORD_QUEST & UNIT_CHALLENGE: ZERO pre-answer audio spoiler!
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WordIllustration(target.imageKey.ifBlank { target.category }, target.wordEn, size = 76.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("واژه انگلیسی مناسب را پیدا کن:", "Spot the English word for this picture:"), style = MaterialTheme.typography.titleSmall)
                            if (!isEnglish) {
                                PersianText(target.meaningFa, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        options.forEach { opt ->
            val isEliminated = !submitted && opt.id in eliminatedIds
            val isSelected = chosenId == opt.id
            val isWrongAttempt = wrongChoiceId == opt.id
            val isRightOpt = opt.id == target.id
            PetalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isEliminated) 0.40f else 1f)
                    .testTag("vocab_round_option_${opt.id}"),
                containerColor = when {
                    submitted && isRightOpt -> PetalColors.MeadowGreenLight
                    isWrongAttempt -> PetalColors.BerryPinkLight
                    else -> MaterialTheme.colorScheme.surface
                },
                borderColor = when {
                    submitted && isRightOpt -> PetalColors.MeadowGreen
                    isWrongAttempt -> PetalColors.BerryPink
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                onClick = if (submitted || isEliminated) null else ({
                    wrongChoiceId = null
                    if (isRightOpt) {
                        chosenId = opt.id
                        if (!isReviewRound && !hadWrongAttempt) score += 1
                        if (!isReviewRound && hadWrongAttempt && rounds.drop(baseRounds.size).none { it.id == target.id }) {
                            rounds.add(target)
                        }
                        onPlaySfx(SfxKind.CORRECT)
                    } else {
                        hadWrongAttempt = true
                        wrongChoiceId = opt.id
                        attemptShuffle += 1
                        onPlaySfx(SfxKind.TRY_AGAIN)
                    }
                }),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EnglishText(opt.wordEn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (!isEnglish && opt.pronunciationHintFa.isNotBlank()) {
                            PersianText(opt.pronunciationHintFa, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (submitted && isRightOpt) {
                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(PetalColors.MeadowGreen), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    } else if (isWrongAttempt) {
                        Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(PetalColors.BerryPink), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (!submitted) {
            if (wrongChoiceId != null) {
                PipSpeechCard(
                    emotion = PipEmotion.ENCOURAGING,
                    messageFa = "این گزینه درست نیست؛ دوباره تلاش کن.",
                    messageEn = "Not quite. Try another choice!",
                )
            }
            SecondaryPillButton(
                text = if (hintUsed) tr("راهنما فعال شد", "Hint Active") else tr("راهنمایی (حذف ۲ گزینه)", "Hint (50/50)"),
                icon = Icons.Rounded.Lightbulb,
                enabled = !hintUsed,
                onClick = {
                    hintUsed = true
                    onPlaySfx(SfxKind.TAP)
                },
            )
        } else {
            PipSpeechCard(
                emotion = if (isCorrect) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                messageFa = if (isCorrect) {
                    "آفرین! «${target.wordEn}» به معنی «${target.meaningFa}» است!"
                } else {
                    "این گزینه درست نیست؛ دوباره تلاش کن."
                },
                messageEn = if (isCorrect) {
                    "Awesome! \"${target.wordEn}\" is completely right! Example: ${target.exampleEn}"
                } else {
                    "Not quite. Try again without giving up!"
                },
            )
            PetalCard(
                modifier = Modifier.fillMaxWidth().testTag("listen_catch_answer_recap"),
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
            ) {
                Text(
                    text = target.wordEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (!isEnglish) {
                    PersianText(target.meaningFa, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                if (target.exampleEn.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    EnglishText(target.exampleEn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    if (!isEnglish && target.exampleFa.isNotBlank()) {
                        PersianText(target.exampleFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            AudioActionRow(
                onPlayNormal = { onPlayAudio(target.audioAsset, target.wordEn, false) },
                onPlaySlow = { onPlayAudio(target.audioAsset, target.wordEn, true) },
                normalLabelFa = "شنیدن واژه",
                normalLabelEn = "Hear Word",
            )
            if (target.exampleEn.isNotBlank()) {
                AudioActionRow(
                    onPlayNormal = { onPlayAudio(target.exampleAudioAsset, target.exampleEn, false) },
                    onPlaySlow = { onPlayAudio(target.exampleAudioAsset, target.exampleEn, true) },
                    normalLabelFa = "شنیدن جملهٔ نمونه",
                    normalLabelEn = "Hear Example Sentence",
                )
            }
            PrimaryPillButton(
                text = if (round < rounds.lastIndex) tr("مرحله بعدی", "Next Stage") else tr("دیدن نتیجه", "See Result"),
                icon = Icons.Rounded.Check,
                containerColor = if (isCorrect) PetalColors.MeadowGreen else MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (!isReviewRound && round == baseRounds.lastIndex && rounds.size > baseRounds.size) {
                        val randomizedReview = rounds.drop(baseRounds.size).shuffled()
                        while (rounds.size > baseRounds.size) rounds.removeAt(rounds.lastIndex)
                        rounds.addAll(randomizedReview)
                    }
                    if (round < rounds.lastIndex) {
                        round += 1
                    } else {
                        done = true
                        onPlaySfx(SfxKind.CELEBRATE)
                        onComplete(score, baseRounds.size)
                    }
                },
            )
        }
    }
}

@Composable
private fun GameFinishCard(
    score: Int,
    total: Int,
    onBack: () -> Unit,
) {
    val stars = QuizEvaluator.calculateStars(score, total)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PipSpeechCard(
            emotion = if (stars > 0) PipEmotion.CONGRATULATIONS else PipEmotion.ENCOURAGING,
            messageFa = if (stars > 0) {
                "آفرین! $score پاسخ درست از $total داشتی و $stars ستاره گرفتی."
            } else {
                "این دور ستاره‌ای نگرفتی، اما اشکالی ندارد؛ پاسخ‌ها را مرور کن و دوباره تلاش کن!"
            },
            messageEn = if (stars > 0) {
                "Well done! You got $score of $total answers right and earned $stars star${if (stars == 1) "" else "s"}."
            } else {
                "No stars this round, and that's okay! Review the answers and try again."
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { index ->
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (index < stars) PetalColors.SunnyGold else MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryPillButton(
            text = tr("بازگشت به شهر بازی", "Back to Game City"),
            icon = Icons.Rounded.Check,
            onClick = onBack,
        )
    }
}
