package app.petalspeak.kids.ui.features.exercise

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.adaptive.currentAdaptiveInfo
import app.petalspeak.kids.core.audio.SfxKind
import app.petalspeak.kids.core.localization.AppLanguage
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.LocalAppLanguage
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.model.Exercise
import app.petalspeak.kids.data.model.ExerciseType
import app.petalspeak.kids.data.model.SourceTag
import app.petalspeak.kids.data.model.VocabularyItem
import app.petalspeak.kids.domain.exercisegenerator.QuizEvaluator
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseRunnerScreen(
    titleFa: String,
    titleEn: String,
    exercises: List<Exercise>,
    onBack: () -> Unit,
    onPlayAudio: (assetPath: String?, textEn: String, slow: Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onFinished: (correct: Int, total: Int) -> Unit,
    allVocab: List<VocabularyItem> = emptyList(),
    onAnswerEvaluated: (exercise: Exercise, isCorrect: Boolean) -> Unit = { _, _ -> },
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN

    // Active queue supports normal session OR immediate "Fix Mistakes" retry round!
    var activeQueue by remember(exercises) { mutableStateOf(exercises) }
    var isMistakeRetryMode by remember(exercises) { mutableStateOf(false) }
    val missedExercises = remember(exercises) { mutableStateListOf<Exercise>() }

    var index by rememberSaveable { mutableIntStateOf(0) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var bestStreak by rememberSaveable { mutableIntStateOf(0) }
    var sessionXp by rememberSaveable { mutableIntStateOf(0) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var lastCorrect by rememberSaveable { mutableStateOf(false) }
    var hintLevel by rememberSaveable(index, isMistakeRetryMode) { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }

    var selectedOption by rememberSaveable(index, isMistakeRetryMode) { mutableStateOf("") }
    var typedAnswer by rememberSaveable(index, isMistakeRetryMode) { mutableStateOf("") }
    val selectedTiles = remember(index, isMistakeRetryMode) { mutableStateListOf<Int>() }
    val eliminatedOptions = remember(index, isMistakeRetryMode) { mutableStateListOf<String>() }

    // Pair matching state
    var selectedLeft by rememberSaveable(index, isMistakeRetryMode) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(index, isMistakeRetryMode) { mutableStateListOf<Pair<String, String>>() }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val current = activeQueue.getOrNull(index)

    // Auto-scroll gently to show feedback when user submits
    LaunchedEffect(submitted) {
        if (submitted) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = if (isMistakeRetryMode) tr("اصلاح اشتباهات", "Fix Mistakes") else tr(titleFa, titleEn),
                subtitle = if (activeQueue.isNotEmpty() && !finished) {
                    tr("سوال ${index + 1} از ${activeQueue.size}", "Question ${index + 1} of ${activeQueue.size}")
                } else {
                    null
                },
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        if (activeQueue.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                PipSpeechCard(
                    emotion = PipEmotion.FRIENDLY_HINT,
                    messageFa = "تمرینی برای این بخش انتخاب نشده است.",
                    messageEn = "No exercises available in this pack.",
                )
            }
            return@Scaffold
        }

        if (finished || current == null) {
            val total = activeQueue.size
            val percent = if (total > 0) (correctCount * 100) / total else 100
            val stars = QuizEvaluator.calculateStars(correctCount, total)
            val mistakesCount = missedExercises.size
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PipSpeechCard(
                    emotion = if (percent >= 70) PipEmotion.CONGRATULATIONS else PipEmotion.ENCOURAGING,
                    messageFa = if (percent >= 70) {
                        "فوق‌العاده بود! $correctCount از $total پاسخ درست دادی، +$sessionXp امتیاز و $stars ستاره طلایی گرفتی!"
                    } else {
                        "تلاش عالی بود! $correctCount از $total پاسخ درست دادی. بیا با هم اشتباه‌ها را تمرین کنیم تا استاد شوی!"
                    },
                    messageEn = if (percent >= 70) {
                        "Brilliant work! You scored $correctCount / $total ($percent%), earned +$sessionXp XP and $stars golden stars!"
                    } else {
                        "Great effort! You scored $correctCount / $total ($percent%). Let's review the tricky ones together!"
                    },
                )

                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(3) { i ->
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (i < stars) PetalColors.SunnyGold else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(44.dp).padding(4.dp),
                            )
                        }
                    }
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TagPill(
                            text = tr("+$sessionXp امتیاز", "+$sessionXp XP"),
                            color = PetalColors.SunnyGold,
                        )
                        Spacer(Modifier.size(8.dp))
                        TagPill(
                            text = tr("بهترین زنجیره: $bestStreak", "Best Streak: $bestStreak"),
                            color = PetalColors.BerryPink,
                        )
                        Spacer(Modifier.size(8.dp))
                        TagPill(
                            text = tr("درست: $correctCount/$total", "Correct: $correctCount/$total"),
                            color = PetalColors.MeadowGreen,
                        )
                    }
                }

                // Pedagogical Mistakes Retry Queue!
                if (mistakesCount > 0) {
                    PrimaryPillButton(
                        text = tr("مرور و اصلاح اشتباهات ($mistakesCount سوال)", "Fix Mistakes ($mistakesCount)"),
                        icon = Icons.Rounded.Replay,
                        containerColor = PetalColors.WarmOrange,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val retryList = missedExercises.distinctBy { it.id }
                            missedExercises.clear()
                            activeQueue = retryList
                            isMistakeRetryMode = true
                            index = 0
                            correctCount = 0
                            streak = 0
                            submitted = false
                            hintLevel = 0
                            finished = false
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryPillButton(
                        text = tr("تمرین دوباره", "Practice Again"),
                        icon = Icons.Rounded.Refresh,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            missedExercises.clear()
                            activeQueue = exercises
                            isMistakeRetryMode = false
                            index = 0
                            correctCount = 0
                            streak = 0
                            bestStreak = 0
                            sessionXp = 0
                            submitted = false
                            hintLevel = 0
                            finished = false
                        },
                    )
                    PrimaryPillButton(
                        text = tr("بازگشت", "Done"),
                        icon = Icons.Rounded.Check,
                        modifier = Modifier.weight(1f),
                        onClick = onBack,
                    )
                }
            }
            return@Scaffold
        }

        // Resolve active options & expected answer cleanly for FA vs EN mode (ZERO Persian leaks in EN!)
        val activeOptions = remember(current.id, isEnglish) {
            if (isEnglish && current.optionsEn.isNotEmpty()) current.optionsEn
            else current.options
        }
        val activeCorrectAnswer = remember(current.id, isEnglish) {
            if (isEnglish && !current.correctAnswerEn.isNullOrBlank()) current.correctAnswerEn
            else current.correctAnswer
        }
        val activePromptEn = current.promptEnOnly?.takeIf { it.isNotBlank() } ?: current.promptEn

        // Build tiles once for tile-based questions so Level-2 Hint can auto-place the next tile!
        val isTileType = current.type in setOf(
            ExerciseType.SENTENCE_BUILDER,
            ExerciseType.WORD_ORDERING,
            ExerciseType.SPELLING_PRACTICE,
            ExerciseType.WORD_PUZZLE,
        )
        val isLetterMode = current.type in setOf(
            ExerciseType.WORD_ORDERING,
            ExerciseType.SPELLING_PRACTICE,
            ExerciseType.WORD_PUZZLE,
        )
        val tiles = remember(current.id, isEnglish) {
            if (activeOptions.isNotEmpty()) {
                activeOptions
            } else if (isLetterMode) {
                val orig = activeCorrectAnswer.replace(" ", "").map { it.toString() }
                val sh = orig.shuffled()
                if (sh == orig && orig.size > 1) orig.reversed() else sh
            } else {
                val orig = activeCorrectAnswer.split(" ").filter { it.isNotBlank() }
                val sh = orig.shuffled()
                if (sh == orig && orig.size > 1) orig.reversed() else sh
            }
        }

        // Smart dynamic hint guaranteed on 100% of exercises!
        val hintTextFa = remember(current.id) {
            current.hintFa?.takeIf { it.isNotBlank() }
                ?: "دقت کن! پاسخ درست با «${activeCorrectAnswer.take(1)}» شروع می‌شود."
        }
        val hintTextEn = remember(current.id, isEnglish) {
            current.hintEn?.takeIf { it.isNotBlank() }
                ?: "Look carefully — the right answer starts with '${activeCorrectAnswer.take(1).uppercase()}' (${activeCorrectAnswer.length} chars)."
        }

        val adaptive = currentAdaptiveInfo()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = adaptive.horizontalPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top progress bar + live Combo Streak & XP pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProgressPillBar(
                    progress = (index + 1).toFloat() / activeQueue.size.toFloat(),
                    modifier = Modifier.weight(1f),
                )
                if (streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PetalColors.WarmOrangeLight,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = PetalColors.WarmOrange,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                "${streak}x",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PetalColors.WarmOrange,
                            )
                        }
                    }
                }
                if (sessionXp > 0) {
                    TagPill(
                        text = "+$sessionXp XP",
                        color = PetalColors.SunnyGold,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TagPill(
                        text = exerciseTypeLabelFaEn(current.type),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (current.sourceTag == SourceTag.EXTRA_PRACTICE) {
                        TagPill(
                            text = tr("تمرین اضافه", "Extra Practice"),
                            color = PetalColors.Purple,
                        )
                    }
                }

                // Question Prompt Card (ZERO duplicated prompt in English mode!)
                PetalCard {
                    if (isEnglish) {
                        EnglishText(
                            text = activePromptEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        Text(
                            text = current.promptFa,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (current.optionsEn.isEmpty() && current.promptEn.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            EnglishText(
                                text = current.promptEn,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    // ZERO-SPOILER AUDIO: only play explicit pre-answer prompt audio
                    val promptAudioText = current.audioTextEn?.takeIf { it.isNotBlank() }
                    if (!current.audioAsset.isNullOrBlank() || promptAudioText != null) {
                        Spacer(Modifier.height(10.dp))
                        AudioActionRow(
                            onPlayNormal = { onPlayAudio(current.audioAsset, promptAudioText ?: "", false) },
                            onPlaySlow = { onPlayAudio(current.audioAsset, promptAudioText ?: "", true) },
                        )
                    }
                    if (!current.imageKey.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        val clueWord = current.imageKey.removePrefix("img_").replace("_", " ")
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            WordIllustration(
                                visualTag = current.imageKey,
                                wordEn = clueWord,
                                size = 92.dp,
                            )
                        }
                    }
                }

                // WORKING 2-LEVEL HINT CARD — ALWAYS VISIBLE DIRECTLY ABOVE OPTIONS!
                AnimatedVisibility(visible = hintLevel > 0 && !submitted) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PipSpeechCard(
                            emotion = PipEmotion.FRIENDLY_HINT,
                            messageFa = if (hintLevel >= 2) {
                                "راهنمایی طلایی زینو: $hintTextFa ✨ (کمک هوشمند فعال شد!)"
                            } else {
                                "راهنمایی زینو: $hintTextFa"
                            },
                            messageEn = if (hintLevel >= 2) {
                                "Zino's Super Hint: $hintTextEn ✨ (Smart Assist applied!)"
                            } else {
                                "Zino's Hint: $hintTextEn"
                            },
                        )
                    }
                }

                // Interactive Answer Area
                when (current.type) {
                    ExerciseType.WORD_MATCHING, ExerciseType.MEMORY_CARDS, ExerciseType.DRAG_AND_DROP -> {
                        if (current.pairs.isNotEmpty()) {
                            // In EN mode pair each English word with its dedicated picture illustration!
                            // In FA mode pair each English word with its Persian meaning (plus mini picture if available).
                            val rightPool = remember(current.id, isEnglish) {
                                current.pairs.map { p ->
                                    val key = if (isEnglish) p.imageKey.ifBlank { p.left } else p.right
                                    Triple(key, p.right, p.imageKey.ifBlank { p.left })
                                }.shuffled()
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    current.pairs.forEach { p ->
                                        val isPaired = matchedPairs.any { it.first == p.left }
                                        val isActive = selectedLeft == p.left
                                        Surface(
                                            onClick = { if (!submitted && !isPaired) selectedLeft = p.left },
                                            shape = RoundedCornerShape(14.dp),
                                            color = when {
                                                isPaired -> PetalColors.MeadowGreenLight
                                                isActive -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 56.dp)
                                                .border(
                                                    width = if (isActive) 2.5.dp else 1.5.dp,
                                                    color = if (isPaired) PetalColors.MeadowGreen else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                    shape = RoundedCornerShape(14.dp),
                                                ),
                                        ) {
                                            Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                                EnglishText(p.left, style = MaterialTheme.typography.titleSmall)
                                            }
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rightPool.forEach { (matchKey, rightFa, imgKey) ->
                                        val isPaired = matchedPairs.any { it.second == matchKey }
                                        Surface(
                                            onClick = {
                                                val left = selectedLeft
                                                if (!submitted && left != null && !isPaired) {
                                                    matchedPairs.add(left to matchKey)
                                                    selectedLeft = null
                                                    selectedOption = matchedPairs.joinToString("|") { "${it.first}=${it.second}" }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isPaired) PetalColors.MeadowGreenLight else MaterialTheme.colorScheme.surface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 56.dp)
                                                .border(
                                                    width = 1.5.dp,
                                                    color = if (isPaired) PetalColors.MeadowGreen else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                                                    shape = RoundedCornerShape(14.dp),
                                                ),
                                        ) {
                                            Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                                if (isEnglish) {
                                                    WordIllustration(
                                                        visualTag = imgKey,
                                                        wordEn = imgKey.replace("_", " "),
                                                        size = 44.dp,
                                                    )
                                                } else {
                                                    Text(rightFa, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (matchedPairs.isNotEmpty() && !submitted) {
                                SecondaryPillButton(
                                    text = tr("پاک کردن انتخاب‌ها", "Reset Pairs"),
                                    icon = Icons.Rounded.Refresh,
                                    onClick = {
                                        matchedPairs.clear()
                                        selectedLeft = null
                                        selectedOption = ""
                                    },
                                )
                            }
                        } else {
                            OptionButtonList(
                                options = activeOptions.ifEmpty { listOf(activeCorrectAnswer) },
                                selected = selectedOption,
                                submitted = submitted,
                                correctAnswer = activeCorrectAnswer,
                                eliminated = eliminatedOptions,
                                onSelect = { selectedOption = it },
                            )
                        }
                    }

                    ExerciseType.SENTENCE_BUILDER, ExerciseType.WORD_ORDERING, ExerciseType.SPELLING_PRACTICE, ExerciseType.WORD_PUZZLE -> {
                        val assembled = selectedTiles.mapNotNull { tiles.getOrNull(it) }
                            .joinToString(if (isLetterMode) "" else " ")

                        PetalCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(tr("پاسخ ساخته‌شده:", "Your answer:"), style = MaterialTheme.typography.labelMedium)
                                if (selectedTiles.isNotEmpty() && !submitted) {
                                    Text(
                                        text = tr("پاک کردن", "Clear"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            selectedTiles.clear()
                                            selectedOption = ""
                                        },
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            EnglishText(
                                text = assembled.ifBlank { "..." },
                                style = MaterialTheme.typography.titleLarge,
                                color = when {
                                    submitted && lastCorrect -> PetalColors.MeadowGreen
                                    submitted && !lastCorrect -> PetalColors.BerryPink
                                    else -> MaterialTheme.colorScheme.primary
                                },
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            tiles.forEachIndexed { tileIdx, token ->
                                val isUsed = tileIdx in selectedTiles
                                Surface(
                                    onClick = {
                                        if (!submitted) {
                                            if (isUsed) selectedTiles.remove(tileIdx) else selectedTiles.add(tileIdx)
                                            selectedOption = selectedTiles.mapNotNull { tiles.getOrNull(it) }
                                                .joinToString(if (isLetterMode) "" else " ")
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isUsed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                                        EnglishText(token, style = MaterialTheme.typography.titleMedium, color = if (isUsed) Color.White else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }

                    ExerciseType.DICTATION -> {
                        OutlinedTextField(
                            value = typedAnswer,
                            onValueChange = {
                                if (!submitted) {
                                    typedAnswer = it
                                    selectedOption = it
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { EnglishText("Type the word you heard...") },
                            shape = RoundedCornerShape(16.dp),
                        )
                    }

                    ExerciseType.FILL_IN_BLANKS -> {
                        if (activeOptions.isNotEmpty()) {
                            OptionButtonList(
                                options = activeOptions,
                                selected = selectedOption,
                                submitted = submitted,
                                correctAnswer = activeCorrectAnswer,
                                eliminated = eliminatedOptions,
                                onSelect = { selectedOption = it },
                            )
                        } else {
                            OutlinedTextField(
                                value = typedAnswer,
                                onValueChange = {
                                    if (!submitted) {
                                        typedAnswer = it
                                        selectedOption = it
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { EnglishText("Type your answer here...") },
                                shape = RoundedCornerShape(16.dp),
                            )
                        }
                    }

                    else -> {
                        val options = activeOptions.ifEmpty { listOf("True", "False") }
                        OptionButtonList(
                            options = options,
                            selected = selectedOption,
                            submitted = submitted,
                            correctAnswer = activeCorrectAnswer,
                            eliminated = eliminatedOptions,
                            onSelect = { selectedOption = it },
                        )
                    }
                }

                // RICH PEDAGOGICAL FEEDBACK CARD (Right & Wrong breakdown + Audio + Pronunciation!)
                if (submitted) {
                    val chosenVocab = remember(selectedOption, allVocab) {
                        allVocab.firstOrNull {
                            it.wordEn.equals(selectedOption.trim(), ignoreCase = true) ||
                                it.meaningFa.equals(selectedOption.trim(), ignoreCase = true)
                        }
                    }
                    val correctVocab = remember(activeCorrectAnswer, current.targetVocabId, allVocab) {
                        allVocab.firstOrNull { it.id == current.targetVocabId }
                            ?: allVocab.firstOrNull {
                                it.wordEn.equals(activeCorrectAnswer.trim(), ignoreCase = true) ||
                                    it.meaningFa.equals(activeCorrectAnswer.trim(), ignoreCase = true)
                            }
                    }

                    val feedbackFa = buildString {
                        if (lastCorrect) {
                            append("آفرین! ")
                            append(current.explanationFa)
                        } else {
                            append("اشکالی نداره، یادگیری با تمرین اتفاق می‌افته! ")
                            if (chosenVocab != null && correctVocab != null && chosenVocab.id != correctVocab.id) {
                                append("تو «${chosenVocab.wordEn}» (${chosenVocab.meaningFa}) را انتخاب کردی، ولی پاسخ درست «${correctVocab.wordEn}» (${correctVocab.meaningFa}) است. ")
                            } else {
                                append(current.explanationFa)
                            }
                        }
                    }
                    val feedbackEn = buildString {
                        if (lastCorrect) {
                            append("Awesome! ")
                            append(current.explanationEn.ifBlank { "That's completely correct!" })
                        } else {
                            append("Nice try! ")
                            if (chosenVocab != null && correctVocab != null && chosenVocab.id != correctVocab.id) {
                                append("You picked \"${chosenVocab.wordEn}\", while the correct answer is \"${correctVocab.wordEn}\". ")
                            }
                            append(current.explanationEn.ifBlank { "The right answer is \"$activeCorrectAnswer\"." })
                        }
                    }

                    PipSpeechCard(
                        emotion = if (lastCorrect) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                        messageFa = feedbackFa,
                        messageEn = feedbackEn,
                        englishSubtitle = if (!isEnglish && !activeCorrectAnswer.contains("=")) {
                            activeCorrectAnswer.take(54)
                        } else null,
                    )

                    // Educational Spotlight Mini-Card (shows pronunciation + example + illustration when available!)
                    if (correctVocab != null) {
                        PetalCard(
                            containerColor = if (lastCorrect) PetalColors.MeadowGreenLight.copy(alpha = 0.45f)
                            else PetalColors.SkyBlueLight.copy(alpha = 0.55f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                if (correctVocab.imageKey.isNotBlank()) {
                                    WordIllustration(
                                        visualTag = correctVocab.imageKey,
                                        wordEn = correctVocab.wordEn,
                                        size = 56.dp,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    EnglishText(
                                        text = correctVocab.wordEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    if (!isEnglish) {
                                        Text(
                                            text = "${correctVocab.meaningFa}  •  تلفظ: ${correctVocab.pronunciationHintFa}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    if (correctVocab.exampleEn.isNotBlank()) {
                                        EnglishText(
                                            text = correctVocab.exampleEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            AudioActionRow(
                                onPlayNormal = { onPlayAudio(correctVocab.audioAsset, correctVocab.wordEn, false) },
                                onPlaySlow = { onPlayAudio(correctVocab.audioAsset, correctVocab.wordEn, true) },
                                normalLabelFa = "تلفظ پاسخ درست",
                                normalLabelEn = "Hear Correct Word",
                            )
                        }
                    } else {
                        val ansAudioText = current.answerAudioTextEn?.takeIf { it.isNotBlank() }
                        if (!current.answerAudioAsset.isNullOrBlank() || ansAudioText != null) {
                            AudioActionRow(
                                onPlayNormal = { onPlayAudio(current.answerAudioAsset, ansAudioText ?: "", false) },
                                onPlaySlow = { onPlayAudio(current.answerAudioAsset, ansAudioText ?: "", true) },
                                normalLabelFa = "بشنو پاسخ درست",
                                normalLabelEn = "Listen Answer",
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar (Hint ALWAYS works + Smart Assist on 2nd tap!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!submitted) {
                    val hintLabel = when (hintLevel) {
                        0 -> tr("راهنمایی", "Hint")
                        1 -> tr("کمک بیشتر", "More Help")
                        else -> tr("راهنما فعاله", "Hint On")
                    }
                    SecondaryPillButton(
                        text = hintLabel,
                        icon = if (hintLevel >= 1) Icons.Rounded.AutoAwesome else Icons.Rounded.Lightbulb,
                        onClick = {
                            if (hintLevel == 0) {
                                hintLevel = 1
                                onPlaySfx(SfxKind.TAP)
                                scope.launch { scrollState.animateScrollTo(0) }
                            } else if (hintLevel == 1) {
                                hintLevel = 2
                                onPlaySfx(SfxKind.TAP)
                                // Apply Level-2 Smart Assist based on exercise type!
                                when {
                                    current.type in setOf(ExerciseType.WORD_MATCHING, ExerciseType.MEMORY_CARDS, ExerciseType.DRAG_AND_DROP) && current.pairs.isNotEmpty() -> {
                                        val remaining = current.pairs.firstOrNull { p -> matchedPairs.none { it.first == p.left } }
                                        if (remaining != null) {
                                            val matchKey = if (isEnglish) remaining.imageKey.ifBlank { remaining.left } else remaining.right
                                            matchedPairs.add(remaining.left to matchKey)
                                            selectedOption = matchedPairs.joinToString("|") { "${it.first}=${it.second}" }
                                        }
                                    }
                                    isTileType -> {
                                        val expectedTokens = if (isLetterMode) {
                                            activeCorrectAnswer.replace(" ", "").map { it.toString() }
                                        } else {
                                            activeCorrectAnswer.split(" ").filter { it.isNotBlank() }
                                        }
                                        // Place the first mismatched or next missing tile cleanly!
                                        val nextPos = selectedTiles.size
                                        val wanted = expectedTokens.getOrNull(nextPos)
                                        if (wanted != null) {
                                            val candidateIdx = tiles.indices.firstOrNull { idx ->
                                                idx !in selectedTiles && tiles[idx].equals(wanted, ignoreCase = true)
                                            }
                                            if (candidateIdx != null) {
                                                selectedTiles.add(candidateIdx)
                                                selectedOption = selectedTiles.mapNotNull { tiles.getOrNull(it) }
                                                    .joinToString(if (isLetterMode) "" else " ")
                                            }
                                        }
                                    }
                                    current.type == ExerciseType.DICTATION || (current.type == ExerciseType.FILL_IN_BLANKS && activeOptions.isEmpty()) -> {
                                        val prefix = activeCorrectAnswer.take(2.coerceAtMost(activeCorrectAnswer.length))
                                        typedAnswer = prefix
                                        selectedOption = prefix
                                    }
                                    else -> {
                                        // 50/50 Elimination on Multiple Choice!
                                        val wrongChoices = activeOptions.filter { !it.equals(activeCorrectAnswer, ignoreCase = true) }
                                        val toRemove = (wrongChoices.size / 2).coerceAtLeast(if (wrongChoices.size >= 2) 1 else 0)
                                        wrongChoices.take(toRemove).forEach { wOpt ->
                                            if (wOpt !in eliminatedOptions) eliminatedOptions.add(wOpt)
                                            if (selectedOption.equals(wOpt, ignoreCase = true)) selectedOption = ""
                                        }
                                    }
                                }
                                scope.launch { scrollState.animateScrollTo(0) }
                            } else {
                                scope.launch { scrollState.animateScrollTo(0) }
                            }
                        },
                    )

                    PrimaryPillButton(
                        text = tr("بررسی پاسخ", "Check Answer"),
                        icon = Icons.Rounded.Check,
                        enabled = selectedOption.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val result = QuizEvaluator.evaluate(
                                exercise = current,
                                userAnswer = selectedOption,
                                attemptIndex = index,
                                isEnglishOnlyMode = isEnglish,
                            )
                            lastCorrect = result.isCorrect
                            submitted = true
                            onAnswerEvaluated(current, result.isCorrect)
                            if (result.isCorrect) {
                                correctCount += 1
                                streak += 1
                                if (streak > bestStreak) bestStreak = streak
                                sessionXp += if (hintLevel == 0) 15 else 10
                                onPlaySfx(SfxKind.CORRECT)
                            } else {
                                streak = 0
                                if (missedExercises.none { it.id == current.id }) {
                                    missedExercises.add(current)
                                }
                                onPlaySfx(SfxKind.TRY_AGAIN)
                            }
                        },
                    )
                } else {
                    PrimaryPillButton(
                        text = if (index < activeQueue.lastIndex) tr("سوال بعدی", "Next Question") else tr("دیدن نتیجه", "See Result"),
                        icon = Icons.Rounded.Check,
                        containerColor = if (lastCorrect) PetalColors.MeadowGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (index < activeQueue.lastIndex) {
                                index += 1
                                submitted = false
                                hintLevel = 0
                                scope.launch { scrollState.scrollTo(0) }
                            } else {
                                finished = true
                                onPlaySfx(SfxKind.CELEBRATE)
                                if (!isMistakeRetryMode) {
                                    onFinished(correctCount, activeQueue.size)
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionButtonList(
    options: List<String>,
    selected: String,
    submitted: Boolean,
    correctAnswer: String,
    eliminated: List<String>,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { option ->
            val isEliminated = !submitted && eliminated.any { it.equals(option, ignoreCase = true) }
            val isSelected = selected.equals(option, ignoreCase = true)
            val isRight = option.equals(correctAnswer, ignoreCase = true)
            val bg = when {
                submitted && isRight -> PetalColors.MeadowGreenLight
                submitted && isSelected && !isRight -> PetalColors.BerryPinkLight
                isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                submitted && isRight -> PetalColors.MeadowGreen
                submitted && isSelected && !isRight -> PetalColors.BerryPink
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .alpha(if (isEliminated) 0.42f else 1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg)
                    .border(2.dp, border, RoundedCornerShape(18.dp))
                    .clickable(enabled = !submitted && !isEliminated) { onSelect(option) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected || (submitted && isRight)) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                // Crystal-clear ✓ / ✗ visual badge after submission!
                if (submitted && isRight) {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).background(PetalColors.MeadowGreen),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                } else if (submitted && isSelected && !isRight) {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).background(PetalColors.BerryPink),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun exerciseTypeLabelFaEn(type: ExerciseType): String = when (type) {
    ExerciseType.MULTIPLE_CHOICE -> tr("چندگزینه‌ای", "Multiple Choice")
    ExerciseType.PICTURE_MATCHING -> tr("تطبیق تصویر", "Picture Match")
    ExerciseType.WORD_MATCHING -> tr("تطبیق واژگان", "Word Match")
    ExerciseType.FILL_IN_BLANKS -> tr("جای خالی", "Fill in the Blank")
    ExerciseType.SENTENCE_BUILDER -> tr("جمله‌ساز", "Sentence Builder")
    ExerciseType.WORD_ORDERING -> tr("مرتب‌سازی حروف", "Word Ordering")
    ExerciseType.SPELLING_PRACTICE -> tr("تمرین املا", "Spelling")
    ExerciseType.LISTENING_QUIZ -> tr("تمرین شنیداری", "Listening")
    ExerciseType.TRUE_OR_FALSE -> tr("درست یا نادرست", "True / False")
    ExerciseType.ODD_ONE_OUT -> tr("واژه متفاوت", "Odd One Out")
    ExerciseType.DIALOGUE_COMPLETION -> tr("تکمیل مکالمه", "Dialogue")
    ExerciseType.DICTATION -> tr("دیکته شنیداری", "Dictation")
    else -> tr("تمرین تعاملی", "Practice")
}
