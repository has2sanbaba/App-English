package app.petalspeak.kids.ui.features.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.adaptive.currentAdaptiveInfo
import app.petalspeak.kids.core.audio.SfxKind
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.PersianText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.model.BilingualItem
import app.petalspeak.kids.data.model.EducationalGameType
import app.petalspeak.kids.data.model.UnitContent
import app.petalspeak.kids.data.model.VocabularyItem
import app.petalspeak.kids.ui.components.AudioActionRow
import app.petalspeak.kids.ui.components.PetalCard
import app.petalspeak.kids.ui.components.PetalTopBar
import app.petalspeak.kids.ui.components.PipEmotion
import app.petalspeak.kids.ui.components.PipSpeechCard
import app.petalspeak.kids.ui.components.PrimaryPillButton
import app.petalspeak.kids.ui.components.ProgressPillBar
import app.petalspeak.kids.ui.components.SecondaryPillButton
import app.petalspeak.kids.ui.components.TagPill
import app.petalspeak.kids.ui.components.WordIllustration
import app.petalspeak.kids.ui.state.AppUiState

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
    GameCatalogEntry(EducationalGameType.MEMORY_MATCH, "بازی حافظه کارت‌ها", "Memory Match", "کارت انگلیسی و معنی فارسی آن را جفت کن", "Flip cards and match English words to meanings", Icons.Rounded.ViewModule, PetalColors.Purple),
    GameCatalogEntry(EducationalGameType.PICTURE_DETECTIVE, "کارآگاه تصویرها", "Picture Detective", "با دقت به تصویر نگاه کن و واژه درست را پیدا کن", "Inspect the illustration and spot the matching word", Icons.Rounded.ImageSearch, PetalColors.Teal),
    GameCatalogEntry(EducationalGameType.LISTEN_AND_CATCH, "گوش بده و شکار کن", "Listen & Catch", "صدا را بشنو و حباب درست را بگیر", "Hear the word and tap the matching bubble", Icons.Rounded.Hearing, PetalColors.WarmOrange),
    GameCatalogEntry(EducationalGameType.SENTENCE_BUILDER, "قطار جمله‌سازی", "Sentence Builder", "کارت‌های کلمه را به ترتیب بچین تا جمله درست شود", "Tap word tiles in order to build an English sentence", Icons.Rounded.Extension, PetalColors.MeadowGreen),
    GameCatalogEntry(EducationalGameType.SPELLING_RACE, "مسابقه املا", "Spelling Race", "حروف به‌هم‌ریخته را مرتب کن و املا را کامل کن", "Arrange letter tiles to spell each English word", Icons.Rounded.Spellcheck, PetalColors.BerryPink),
    GameCatalogEntry(EducationalGameType.VOCAB_BINGO, "بینگو واژگان ۳×۳", "Vocabulary Bingo", "واژه‌های خواسته‌شده را روی صفحه پیدا کن و بینگو بگیر", "Find prompted words on a 3x3 board to call BINGO", Icons.Rounded.GridOn, Color(0xFF2563EB)),
    GameCatalogEntry(EducationalGameType.MYSTERY_BOX, "جعبه معما", "Mystery Box", "جعبه‌های مرموز را باز کن و معمای واژه را حل کن", "Open mystery chests and solve playful riddles", Icons.Rounded.CardGiftcard, PetalColors.SunnyGold),
    GameCatalogEntry(EducationalGameType.DIALOGUE_THEATER, "تئاتر مکالمه", "Dialogue Theater", "در صحنه نمایش پاسخ درست را برای پیپو انتخاب کن", "Pick the right line to complete Pipo's stage dialogue", Icons.Rounded.TheaterComedy, Color(0xFF9333EA)),
    GameCatalogEntry(EducationalGameType.UNIT_CHALLENGE, "چالش قهرمان یونیت", "Unit Challenge", "ترکیب هیجان‌انگیز شنیداری، تصویر، املا و جمله", "Mixed-skill boss challenge across the whole unit", Icons.Rounded.EmojiEvents, Color(0xFFDC2626)),
)

@Composable
fun GameHubScreen(
    state: AppUiState,
    onLaunchGame: (gameType: EducationalGameType, unitId: String) -> Unit,
) {
    val adaptive = currentAdaptiveInfo()
    val units = state.allUnits
    var selectedUnitId by rememberSaveable { mutableStateOf(units.firstOrNull()?.id ?: "welcome") }

    LazyVerticalGrid(
        columns = GridCells.Fixed(adaptive.cardGridColumns),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hub_intro", span = { GridItemSpan(maxLineSpan) }) {
            PipSpeechCard(
                emotion = PipEmotion.EXCITED,
                messageFa = "به شهر بازی شادزبان خوش اومدی! یونیت مورد علاقه‌ات رو انتخاب کن و یکی از ۱۰ بازی آموزشی رو شروع کن!",
                messageEn = "Welcome to JoyWord Game City! Pick a unit and play any of our 10 educational games!",
            )
        }

        item(key = "hub_unit_picker", span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = units, key = { it.id }) { u ->
                    FilterChip(
                        selected = u.id == selectedUnitId,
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
                onClick = { onLaunchGame(entry.type, selectedUnitId) },
                borderColor = entry.color.copy(alpha = 0.35f),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(entry.color.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(entry.icon, contentDescription = null, tint = entry.color)
                }
                Spacer(Modifier.height(10.dp))
                Text(tr(entry.titleFa, entry.titleEn), style = MaterialTheme.typography.titleMedium)
                EnglishText(entry.titleEn, style = MaterialTheme.typography.labelSmall, color = entry.color)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr(entry.descFa, entry.descEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
 * Real Memory Match Game: 6 pairs (12 cards) matching English word ↔ Persian meaning.
 */
@Composable
private fun MemoryMatchGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    data class MemCard(val id: Int, val pairKey: String, val label: String, val isEn: Boolean, val audio: String?)

    val deck = remember(unit.id) {
        val sample = unit.vocabulary.shuffled().take(6)
        val cards = mutableListOf<MemCard>()
        sample.forEachIndexed { i, v ->
            cards.add(MemCard(i * 2, v.id, v.wordEn, true, v.audioAsset))
            cards.add(MemCard(i * 2 + 1, v.id, v.meaningFa, false, v.audioAsset))
        }
        cards.shuffled()
    }
    val matchedKeys = remember(unit.id) { mutableStateListOf<String>() }
    val flippedIds = remember(unit.id) { mutableStateListOf<Int>() }
    var moves by rememberSaveable { mutableIntStateOf(0) }
    var reported by rememberSaveable { mutableStateOf(false) }

    val allMatched = matchedKeys.size == deck.size / 2
    LaunchedEffect(allMatched) {
        if (allMatched && !reported) {
            reported = true
            onPlaySfx(SfxKind.CELEBRATE)
            onComplete(matchedKeys.size, matchedKeys.size)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PipSpeechCard(
            emotion = if (allMatched) PipEmotion.CONGRATULATIONS else PipEmotion.THINKING,
            messageFa = if (allMatched) "هورا! همه جفت‌ها را در $moves حرکت پیدا کردی!" else "دو کارت را برگردان و کلمه انگلیسی را با معنی فارسی‌اش جفت کن! (${matchedKeys.size}/${deck.size / 2})",
            messageEn = if (allMatched) "Hooray! All pairs matched in $moves moves!" else "Flip two cards to match English words & meanings (${matchedKeys.size}/${deck.size / 2})",
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = deck, key = { it.id }) { card ->
                val isMatched = card.pairKey in matchedKeys
                val isFaceUp = isMatched || card.id in flippedIds
                Box(
                    modifier = Modifier
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(18.dp))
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
                        .clickable(enabled = !isMatched) {
                            if (card.id in flippedIds) return@clickable
                            if (flippedIds.size == 2) {
                                flippedIds.clear()
                            }
                            flippedIds.add(card.id)
                            if (card.isEn) onPlayAudio(card.audio, card.label, false)
                            if (flippedIds.size == 2) {
                                moves += 1
                                val first = deck.first { it.id == flippedIds[0] }
                                val second = deck.first { it.id == flippedIds[1] }
                                if (first.pairKey == second.pairKey) {
                                    matchedKeys.add(first.pairKey)
                                    flippedIds.clear()
                                    onPlaySfx(SfxKind.CORRECT)
                                } else {
                                    onPlaySfx(SfxKind.TRY_AGAIN)
                                }
                            }
                        }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isFaceUp) {
                        if (card.isEn) {
                            EnglishText(
                                text = card.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        } else {
                            PersianText(
                                text = card.label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = tr("کارت بسته", "Hidden card"), tint = Color.White)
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
 * Real 3x3 Vocabulary Bingo Game.
 */
@Composable
private fun VocabBingoGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val board = remember(unit.id) {
        val base = unit.vocabulary.shuffled().take(9)
        if (base.size >= 9) base else List(9) { unit.vocabulary[it % unit.vocabulary.size] }
    }
    val callOrder = remember(unit.id) { board.indices.shuffled() }
    var callCursor by rememberSaveable { mutableIntStateOf(0) }
    val markedIndices = remember(unit.id) { mutableStateListOf<Int>() }
    var won by rememberSaveable { mutableStateOf(false) }

    val targetIndex = callOrder.getOrNull(callCursor)
    val targetVocab = targetIndex?.let { board[it] }

    fun hasBingoLine(marked: List<Int>): Boolean {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6),
        )
        return lines.any { line -> line.all { it in marked } }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (won) {
            PipSpeechCard(
                emotion = PipEmotion.CELEBRATING,
                messageFa = "بینگو! یک ردیف کامل را درست علامت زدی و برنده شدی!",
                messageEn = "BINGO! You completed a full line and won!",
                englishSubtitle = "BINGO Champion!",
            )
        } else if (targetVocab != null) {
            PetalCard {
                Text(tr("روی این واژه در جدول ضربه بزن:", "Find and tap this word on your Bingo board:"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                PersianText(targetVocab.meaningFa, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                AudioActionRow(
                    onPlayNormal = { onPlayAudio(targetVocab.audioAsset, targetVocab.wordEn, false) },
                    onPlaySlow = { onPlayAudio(targetVocab.audioAsset, targetVocab.wordEn, true) },
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(count = board.size, key = { it }) { idx ->
                val item = board[idx]
                val isMarked = idx in markedIndices
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isMarked) PetalColors.MeadowGreenLight else MaterialTheme.colorScheme.surface)
                        .border(2.dp, if (isMarked) PetalColors.MeadowGreen else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        .clickable(enabled = !won && !isMarked && targetVocab != null) {
                            if (item.wordEn.equals(targetVocab?.wordEn, ignoreCase = true)) {
                                markedIndices.add(idx)
                                onPlaySfx(SfxKind.CORRECT)
                                if (hasBingoLine(markedIndices) || callCursor >= callOrder.lastIndex) {
                                    won = true
                                    onPlaySfx(SfxKind.CELEBRATE)
                                    onComplete(markedIndices.size, markedIndices.size)
                                } else {
                                    callCursor += 1
                                }
                            } else {
                                onPlaySfx(SfxKind.TRY_AGAIN)
                            }
                        }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        WordIllustration(item.imageKey.ifBlank { item.category }, item.wordEn, size = 34.dp)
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
 * Real Spelling Race Game: Tap scrambled letter tiles to spell unit words.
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
    val words = remember(unit.id) {
        unit.vocabulary
            .filter { v ->
                val lettersOnly = v.wordEn.filter { it.isLetter() }
                lettersOnly.length in 3..9
            }
            .shuffled()
            .take(5)
            .ifEmpty { unit.vocabulary.take(5) }
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val active = words.getOrNull(round)
    val targetLetters = remember(round) { active?.wordEn?.filter { it.isLetter() }?.lowercase().orEmpty() }
    val pool = remember(round) {
        val orig = targetLetters.map { it.toString() }
        val sh = orig.shuffled()
        if (sh == orig && orig.size > 1) orig.reversed() else sh
    }
    val chosen = remember(round) { mutableStateListOf<Int>() }
    val built = chosen.mapNotNull { pool.getOrNull(it) }.joinToString("")

    if (done || active == null) {
        GameFinishCard(score = score, total = words.size, onBack = onBack)
        return
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(progress = (round + 1).toFloat() / words.size.toFloat())
        PetalCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WordIllustration(active.imageKey.ifBlank { active.category }, active.wordEn, size = 64.dp)
                Column(modifier = Modifier.weight(1f)) {
                    PersianText(active.meaningFa, style = MaterialTheme.typography.titleLarge)
                    Text(tr("املای انگلیسی این واژه را بساز:", "Spell this English word:"), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            AudioActionRow(
                onPlayNormal = { onPlayAudio(active.audioAsset, active.wordEn, false) },
                onPlaySlow = { onPlayAudio(active.audioAsset, active.wordEn, true) },
            )
        }

        PetalCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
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
                    onClick = { if (used) chosen.remove(idx) else chosen.add(idx) },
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

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryPillButton(
                text = tr("پاک کردن", "Clear"),
                icon = Icons.Rounded.Refresh,
                onClick = { chosen.clear() },
            )
            PrimaryPillButton(
                text = tr("تایید املا", "Check Spelling"),
                icon = Icons.Rounded.Check,
                enabled = built.length == targetLetters.length,
                modifier = Modifier.weight(1f),
                onClick = {
                    val ok = built.equals(targetLetters, ignoreCase = true)
                    if (ok) {
                        score += 1
                        onPlaySfx(SfxKind.CORRECT)
                    } else {
                        onPlaySfx(SfxKind.TRY_AGAIN)
                    }
                    if (round < words.lastIndex) {
                        round += 1
                    } else {
                        done = true
                        onPlaySfx(SfxKind.CELEBRATE)
                        onComplete(score, words.size)
                    }
                },
            )
        }
    }
}

/**
 * Real Sentence Builder Game: Tap scrambled English words to assemble unit sentences.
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
    val sentences = remember(unit.id) {
        unit.grammarPatterns.flatMap { it.examples }.shuffled().take(5).ifEmpty {
            unit.vocabulary.shuffled().take(4).map { BilingualItem(it.exampleEn, it.exampleFa, it.exampleAudioAsset) }
        }
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val active = sentences.getOrNull(round)
    val tokens = remember(round) { active?.en?.replace(".", "")?.replace("?", "")?.replace("!", "")?.split(" ")?.filter { it.isNotBlank() }.orEmpty() }
    val pool = remember(round) {
        val sh = tokens.shuffled()
        if (sh == tokens && tokens.size > 1) tokens.reversed() else sh
    }
    val picked = remember(round) { mutableStateListOf<Int>() }
    val built = picked.mapNotNull { pool.getOrNull(it) }.joinToString(" ")

    if (done || active == null) {
        GameFinishCard(score = score, total = sentences.size, onBack = onBack)
        return
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(progress = (round + 1).toFloat() / sentences.size.toFloat())
        PetalCard {
            Text(tr("این جمله را به انگلیسی بساز:", "Build this sentence in English:"), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            PersianText(active.fa, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            AudioActionRow(
                onPlayNormal = { onPlayAudio(active.audioAsset, active.en, false) },
                onPlaySlow = { onPlayAudio(active.audioAsset, active.en, true) },
                normalLabelFa = "بشنو جمله",
                normalLabelEn = "Listen",
            )
        }
        PetalCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)) {
            EnglishText(built.ifBlank { "..." }, style = MaterialTheme.typography.titleLarge)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pool.forEachIndexed { idx, token ->
                val used = idx in picked
                Surface(
                    onClick = { if (used) picked.remove(idx) else picked.add(idx) },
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryPillButton(
                text = tr("پاک کردن", "Clear"),
                icon = Icons.Rounded.Refresh,
                onClick = { picked.clear() },
            )
            PrimaryPillButton(
                text = tr("بررسی جمله", "Check Sentence"),
                icon = Icons.Rounded.Check,
                enabled = picked.size == tokens.size,
                modifier = Modifier.weight(1f),
                onClick = {
                    val expected = tokens.joinToString(" ")
                    if (built.equals(expected, ignoreCase = true)) {
                        score += 1
                        onPlaySfx(SfxKind.CORRECT)
                    } else {
                        onPlaySfx(SfxKind.TRY_AGAIN)
                    }
                    if (round < sentences.lastIndex) {
                        round += 1
                    } else {
                        done = true
                        onPlaySfx(SfxKind.CELEBRATE)
                        onComplete(score, sentences.size)
                    }
                },
            )
        }
    }
}

/**
 * Real Dialogue Theater Game: Interactive roleplay picking the right next reply!
 */
@Composable
private fun DialogueTheaterGame(
    unit: UnitContent,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val lines = unit.dialogues.firstOrNull()?.lines ?: emptyList()
    val rounds = remember(unit.id) {
        (0 until lines.size - 1 step 2).map { i -> lines[i] to lines[i + 1] }
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }

    val pair = rounds.getOrNull(round)
    if (done || pair == null) {
        GameFinishCard(score = score, total = rounds.size.coerceAtLeast(1), onBack = onBack)
        return
    }

    val (promptLine, correctReply) = pair
    val distractors = remember(round) {
        (lines.map { it.textEn } + unit.vocabulary.map { it.exampleEn })
            .distinct()
            .filter { !it.equals(correctReply.textEn, ignoreCase = true) }
            .shuffled()
            .take(2)
    }
    val options = remember(round) { (distractors + correctReply.textEn).shuffled() }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(progress = (round + 1).toFloat() / rounds.size.toFloat())
        PipSpeechCard(
            emotion = PipEmotion.TEACHING,
            messageFa = "${promptLine.speaker} می‌گوید: «${promptLine.textFa}». بهترین پاسخ انگلیسی کدام است؟",
            messageEn = "${promptLine.speaker} says: \"${promptLine.textEn}\". Pick the best reply!",
            englishSubtitle = promptLine.textEn,
        )
        AudioActionRow(
            onPlayNormal = { onPlayAudio(promptLine.audioAsset, promptLine.textEn, false) },
            onPlaySlow = { onPlayAudio(promptLine.audioAsset, promptLine.textEn, true) },
        )
        options.forEach { reply ->
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val ok = reply.equals(correctReply.textEn, ignoreCase = true)
                    if (ok) {
                        score += 1
                        onPlaySfx(SfxKind.CORRECT)
                    } else {
                        onPlaySfx(SfxKind.TRY_AGAIN)
                    }
                    if (round < rounds.lastIndex) {
                        round += 1
                    } else {
                        done = true
                        onPlaySfx(SfxKind.CELEBRATE)
                        onComplete(score, rounds.size)
                    }
                },
            ) {
                EnglishText(reply, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/**
 * Shared multi-round interactive engine powering:
 * WORD_QUEST, PICTURE_DETECTIVE, LISTEN_AND_CATCH, MYSTERY_BOX, and UNIT_CHALLENGE.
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
    val rounds: List<VocabularyItem> = remember(unit.id, gameType) {
        unit.vocabulary.shuffled().take(6)
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var done by rememberSaveable { mutableStateOf(false) }
    var boxOpened by rememberSaveable(round) { mutableStateOf(gameType != EducationalGameType.MYSTERY_BOX) }

    val target = rounds.getOrNull(round)
    if (done || target == null) {
        GameFinishCard(score = score, total = rounds.size.coerceAtLeast(1), onBack = onBack)
        return
    }

    val options = remember(round, gameType) {
        val distractors = unit.vocabulary.filter { it.id != target.id }.shuffled().take(3)
        (distractors + target).shuffled()
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProgressPillBar(progress = (round + 1).toFloat() / rounds.size.toFloat())
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TagPill(text = tr("مرحله ${round + 1} از ${rounds.size}", "Stage ${round + 1}/${rounds.size}"), color = MaterialTheme.colorScheme.primary)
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

        PetalCard(modifier = Modifier.fillMaxWidth()) {
            when (gameType) {
                EducationalGameType.PICTURE_DETECTIVE -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        WordIllustration(target.imageKey.ifBlank { target.category }, target.wordEn, size = 96.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(tr("کارآگاه! این تصویر کدام واژه انگلیسی است؟", "Detective! Which English word matches this clue?"), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        PersianText(target.meaningFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                EducationalGameType.LISTEN_AND_CATCH -> {
                    Text(tr("با دقت گوش بده و حباب واژه درست را شکار کن!", "Listen carefully and catch the matching word bubble!"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    AudioActionRow(
                        onPlayNormal = { onPlayAudio(target.audioAsset, target.wordEn, false) },
                        onPlaySlow = { onPlayAudio(target.audioAsset, target.wordEn, true) },
                    )
                }
                EducationalGameType.MYSTERY_BOX -> {
                    Text(tr("معمای داخل جعبه:", "Mystery Box Riddle:"), style = MaterialTheme.typography.titleSmall, color = PetalColors.WarmOrange)
                    Spacer(Modifier.height(6.dp))
                    PersianText("معنی آن «${target.meaningFa}» است و مثال آن:", style = MaterialTheme.typography.titleMedium)
                    EnglishText(target.exampleEn.replace(target.wordEn, "____", ignoreCase = true), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                }
                else -> {
                    // WORD_QUEST & UNIT_CHALLENGE: ZERO pre-answer audio spoiler!
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WordIllustration(target.imageKey.ifBlank { target.category }, target.wordEn, size = 68.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("واژه انگلیسی مناسب را پیدا کن:", "Choose the matching English word:"), style = MaterialTheme.typography.titleSmall)
                            PersianText(target.meaningFa, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        options.forEach { opt ->
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val ok = opt.id == target.id
                    if (ok) {
                        score += 1
                        onPlaySfx(SfxKind.CORRECT)
                    } else {
                        onPlaySfx(SfxKind.TRY_AGAIN)
                    }
                    if (round < rounds.lastIndex) {
                        round += 1
                    } else {
                        done = true
                        onPlaySfx(SfxKind.CELEBRATE)
                        onComplete(score, rounds.size)
                    }
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EnglishText(opt.wordEn, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    PersianText(opt.pronunciationHintFa, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun GameFinishCard(
    score: Int,
    total: Int,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PipSpeechCard(
            emotion = PipEmotion.CONGRATULATIONS,
            messageFa = "دمت گرم قهرمان! امتیاز بازی تو $score از $total شد و ستاره گرفتی!",
            messageEn = "Awesome job! Your game score is $score / $total and you earned stars!",
            englishSubtitle = "Game Complete!",
        )
        Spacer(Modifier.height(16.dp))
        PrimaryPillButton(
            text = tr("بازگشت به شهر بازی", "Back to Game City"),
            icon = Icons.Rounded.Check,
            onClick = onBack,
        )
    }
}
