package app.zabanino.kids.ui.features.exercise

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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.audio.SfxKind
import app.zabanino.kids.core.localization.AppLanguage
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.data.model.Exercise
import app.zabanino.kids.data.model.ExerciseType
import app.zabanino.kids.data.model.SourceTag
import app.zabanino.kids.data.model.VocabularyItem
import app.zabanino.kids.data.model.learningPackDisplayName
import app.zabanino.kids.domain.exercisegenerator.QuizEvaluator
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
import app.zabanino.kids.ui.components.WordIllustrationRegistry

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
    learningSeriesLabel: String? = null,
    onAnswerEvaluated: (exercise: Exercise, isCorrect: Boolean) -> Unit = { _, _ -> },
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN

    // Active queue supports normal session OR immediate "Fix Mistakes" retry round!
    var activeQueue by remember(exercises) { mutableStateOf(exercises) }
    var isMistakeRetryMode by remember(exercises) { mutableStateOf(false) }
    val missedExercises = remember(exercises) { mutableStateListOf<Exercise>() }
    val failedOnFirstTryIds = remember(exercises) { mutableSetOf<String>() }

    var index by rememberSaveable { mutableIntStateOf(0) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var bestStreak by rememberSaveable { mutableIntStateOf(0) }
    var sessionXp by rememberSaveable { mutableIntStateOf(0) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var lastCorrect by rememberSaveable { mutableStateOf(false) }
    var answerAttemptRevision by rememberSaveable(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var completionRecorded by rememberSaveable { mutableStateOf(false) }

    var selectedOption by rememberSaveable(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateOf("") }
    var typedAnswer by rememberSaveable(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateOf("") }
    val selectedTiles = remember(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateListOf<Int>() }
    val eliminatedOptions = remember(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateListOf<String>() }

    // Pair matching state
    var selectedLeft by rememberSaveable(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateOf<String?>(null) }
    var selectedRight by rememberSaveable(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(activeQueue.getOrNull(index)?.id, isMistakeRetryMode) { mutableStateListOf<Pair<String, String>>() }

    val scrollState = rememberScrollState()

    LaunchedEffect(activeQueue.getOrNull(index)?.id) {
        scrollState.scrollTo(0)
    }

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
                    val questionPosition = tr("سوال ${index + 1} از ${activeQueue.size}", "Question ${index + 1} of ${activeQueue.size}")
                    learningSeriesLabel?.let { series ->
                        tr("مجموعه: $series • $questionPosition", "$series • $questionPosition")
                    } ?: questionPosition
                } else {
                    learningSeriesLabel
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
            val total = if (isMistakeRetryMode) exercises.size else activeQueue.size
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
                            failedOnFirstTryIds.clear()
                            activeQueue = exercises
                            isMistakeRetryMode = false
                            index = 0
                            correctCount = 0
                            streak = 0
                            bestStreak = 0
                            sessionXp = 0
                            submitted = false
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
        val activeOptions = remember(current.id, isEnglish, answerAttemptRevision) {
            val options = if (isEnglish && current.optionsEn.isNotEmpty()) current.optionsEn else current.options
            val shuffled = options.shuffled()
            if (shuffled == options && shuffled.size > 1) shuffled.reversed() else shuffled
        }
        val optionIllustrations = remember(current.id, activeOptions, allVocab) {
            resolveExerciseOptionIllustrations(activeOptions, allVocab)
        }
        val activeCorrectAnswer = remember(current.id, isEnglish) {
            if (isEnglish && !current.correctAnswerEn.isNullOrBlank()) current.correctAnswerEn
            else current.correctAnswer
        }
        val activePromptEn = current.promptEnOnly?.takeIf { it.isNotBlank() } ?: current.promptEn

        // Build a stable shuffled tile pool once for tile-based questions.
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
        val tiles = remember(current.id, isEnglish, answerAttemptRevision) {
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
                    if (current.type in setOf(ExerciseType.WORD_MATCHING, ExerciseType.MEMORY_CARDS, ExerciseType.DRAG_AND_DROP) && current.pairs.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = tr("دو کارت را به هر ترتیبی انتخاب کن؛ می‌توانی از واژه یا معنی شروع کنی.", "Select either side first, then choose its matching card."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Interactive Answer Area
                when (current.type) {
                    ExerciseType.WORD_MATCHING, ExerciseType.MEMORY_CARDS, ExerciseType.DRAG_AND_DROP -> {
                        if (current.pairs.isNotEmpty()) {
                            // In EN mode pair each English word with its dedicated picture illustration!
                            // In FA mode pair each English word with its Persian meaning (plus mini picture if available).
                            val rightPool = remember(current.id, isEnglish, answerAttemptRevision) {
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
                                            onClick = {
                                                if (!submitted && !isPaired) {
                                                    val right = selectedRight
                                                    if (right != null && matchedPairs.none { it.second == right }) {
                                                        matchedPairs.add(p.left to right)
                                                        selectedLeft = null
                                                        selectedRight = null
                                                        selectedOption = matchedPairs.joinToString("|") { "${it.first}=${it.second}" }
                                                    } else {
                                                        selectedLeft = p.left
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = when {
                                                isPaired && submitted && !lastCorrect -> PetalColors.BerryPinkLight
                                                isPaired -> PetalColors.MeadowGreenLight
                                                isActive -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 56.dp)
                                                .testTag("matching_left_${p.left}")
                                                .border(
                                                    width = if (isActive) 2.5.dp else 1.5.dp,
                                                    color = when {
                                                        isPaired && submitted && !lastCorrect -> PetalColors.BerryPink
                                                        isPaired -> PetalColors.MeadowGreen
                                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                                    },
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
                                        val isActive = selectedRight == matchKey
                                        Surface(
                                            onClick = {
                                                if (!submitted && !isPaired) {
                                                    val left = selectedLeft
                                                    if (left != null && matchedPairs.none { it.first == left }) {
                                                        matchedPairs.add(left to matchKey)
                                                        selectedLeft = null
                                                        selectedRight = null
                                                        selectedOption = matchedPairs.joinToString("|") { "${it.first}=${it.second}" }
                                                    } else {
                                                        selectedRight = matchKey
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = when {
                                                isPaired && submitted && !lastCorrect -> PetalColors.BerryPinkLight
                                                isPaired -> PetalColors.MeadowGreenLight
                                                isActive -> MaterialTheme.colorScheme.secondaryContainer
                                                else -> MaterialTheme.colorScheme.surface
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 56.dp)
                                                .testTag("matching_right_$matchKey")
                                                .border(
                                                    width = 1.5.dp,
                                                    color = when {
                                                        isPaired && submitted && !lastCorrect -> PetalColors.BerryPink
                                                        isPaired -> PetalColors.MeadowGreen
                                                        else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                                    },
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
                                                    val pairVocabulary = resolveExerciseOptionIllustration(imgKey, allVocab)
                                                        ?: resolveExerciseOptionIllustration(rightFa, allVocab)
                                                    if (pairVocabulary != null &&
                                                        WordIllustrationRegistry.hasDedicatedIllustration(pairVocabulary.imageKey, pairVocabulary.wordEn)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        ) {
                                                            WordIllustration(
                                                                visualTag = pairVocabulary.imageKey,
                                                                wordEn = pairVocabulary.wordEn,
                                                                size = 38.dp,
                                                            )
                                                            Text(rightFa, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                                                        }
                                                    } else {
                                                        Text(rightFa, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                                                    }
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
                                        selectedRight = null
                                        selectedOption = ""
                                    },
                                )
                            }
                        } else {
                            OptionButtonList(
                                options = activeOptions.ifEmpty { listOf(activeCorrectAnswer) },
                                selected = selectedOption,
                                submitted = submitted,
                                answerWasCorrect = lastCorrect,
                                correctAnswer = activeCorrectAnswer,
                                eliminated = eliminatedOptions,
                                illustrations = optionIllustrations,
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
                                answerWasCorrect = lastCorrect,
                                correctAnswer = activeCorrectAnswer,
                                eliminated = eliminatedOptions,
                                illustrations = optionIllustrations,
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
                            answerWasCorrect = lastCorrect,
                            correctAnswer = activeCorrectAnswer,
                            eliminated = eliminatedOptions,
                            illustrations = optionIllustrations,
                            onSelect = { selectedOption = it },
                        )
                    }
                }

                // RICH PEDAGOGICAL FEEDBACK CARD (Right & Wrong breakdown + Audio + Pronunciation!)
                if (submitted) {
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
                            append("اشکالی نداره؛ قبل از رفتن به سؤال بعدی دوباره تلاش کن.")
                        }
                    }
                    val feedbackEn = buildString {
                        if (lastCorrect) {
                            append("Awesome! ")
                            append(current.explanationEn.ifBlank { "That's completely correct!" })
                        } else {
                            append("Nice try! Try again before moving to the next question.")
                        }
                    }

                    PipSpeechCard(
                        emotion = if (lastCorrect) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                        messageFa = feedbackFa,
                        messageEn = feedbackEn,
                        englishSubtitle = if (lastCorrect && !isEnglish && !activeCorrectAnswer.contains("=")) {
                            activeCorrectAnswer.take(54)
                        } else null,
                    )

                    // Educational Spotlight Mini-Card (shows pronunciation + example + illustration when available!)
                    if (lastCorrect && correctVocab != null) {
                        val vocabularyAudio = resolveVocabularyAnswerAudioCues(correctVocab)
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
                                onPlayNormal = {
                                    onPlayAudio(vocabularyAudio.word.assetPath, vocabularyAudio.word.text, false)
                                },
                                onPlaySlow = {
                                    onPlayAudio(vocabularyAudio.word.assetPath, vocabularyAudio.word.text, true)
                                },
                                normalLabelFa = "شنیدن واژه",
                                normalLabelEn = "Hear Word",
                            )
                            vocabularyAudio.sentence?.let { sentenceCue ->
                                Spacer(Modifier.height(6.dp))
                                AudioActionRow(
                                    onPlayNormal = { onPlayAudio(sentenceCue.assetPath, sentenceCue.text, false) },
                                    onPlaySlow = { onPlayAudio(sentenceCue.assetPath, sentenceCue.text, true) },
                                    normalLabelFa = "شنیدن جملهٔ نمونه",
                                    normalLabelEn = "Hear Example Sentence",
                                )
                            }
                        }
                    } else {
                        val answerAudio = resolveExerciseAnswerAudioCue(
                            type = current.type,
                            answerAsset = current.answerAudioAsset,
                            answerText = current.answerAudioTextEn,
                            correctVocabulary = null,
                            expectedAnswer = activeCorrectAnswer,
                        )
                        val shouldOfferAnswerAudio = answerAudio.isSentence ||
                            !current.answerAudioAsset.isNullOrBlank() ||
                            !current.answerAudioTextEn.isNullOrBlank()
                        if (lastCorrect && shouldOfferAnswerAudio && answerAudio.text.isNotBlank()) {
                            AudioActionRow(
                                onPlayNormal = { onPlayAudio(answerAudio.assetPath, answerAudio.text, false) },
                                onPlaySlow = { onPlayAudio(answerAudio.assetPath, answerAudio.text, true) },
                                normalLabelFa = if (answerAudio.isSentence) "شنیدن جمله کامل" else "بشنو پاسخ درست",
                                normalLabelEn = if (answerAudio.isSentence) "Hear Full Sentence" else "Listen Answer",
                            )
                        }
                    }
                }
            }

            // Answer and navigation controls.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!submitted) {
                    PrimaryPillButton(
                        text = tr("بررسی پاسخ", "Check Answer"),
                        icon = Icons.Rounded.Check,
                        enabled = selectedOption.isNotBlank(),
                        modifier = Modifier.weight(1f).testTag("exercise_check_answer"),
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
                                if (!isMistakeRetryMode && current.id !in failedOnFirstTryIds) {
                                    correctCount += 1
                                    streak += 1
                                    if (streak > bestStreak) bestStreak = streak
                                    sessionXp += 15
                                }
                                // Keep first-try mistakes queued for the dedicated review round;
                                // a correct retry in the main session must not erase that learning signal.
                                if (isMistakeRetryMode) {
                                    missedExercises.removeAll { it.id == current.id }
                                }
                                onPlaySfx(SfxKind.CORRECT)
                            } else {
                                failedOnFirstTryIds.add(current.id)
                                streak = 0
                                if (missedExercises.none { it.id == current.id }) {
                                    missedExercises.add(current)
                                }
                                onPlaySfx(SfxKind.TRY_AGAIN)
                            }
                        },
                    )
                } else if (!lastCorrect) {
                    PrimaryPillButton(
                        text = tr("سوال بعدی؛ این را دوباره می‌پرسم", "Next; ask this again later"),
                        icon = Icons.Rounded.Refresh,
                        containerColor = PetalColors.WarmOrange,
                        modifier = Modifier.fillMaxWidth().testTag("exercise_retry"),
                        onClick = {
                            submitted = false
                            selectedOption = ""
                            typedAnswer = ""
                            selectedTiles.clear()
                            matchedPairs.clear()
                            selectedLeft = null
                            selectedRight = null
                            eliminatedOptions.clear()
                            lastCorrect = false
                            activeQueue = ExerciseQueuePolicy.moveCurrentToEnd(activeQueue, index)
                            answerAttemptRevision += 1
                        },
                    )
                } else {
                    PrimaryPillButton(
                        text = if (index < activeQueue.lastIndex) tr("سوال بعدی", "Next Question") else tr("دیدن نتیجه", "See Result"),
                        icon = Icons.Rounded.Check,
                        containerColor = PetalColors.MeadowGreen,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (index < activeQueue.lastIndex) {
                                index += 1
                                submitted = false
                            } else if (missedExercises.isNotEmpty()) {
                                activeQueue = missedExercises.distinctBy { it.id }
                                missedExercises.clear()
                                isMistakeRetryMode = true
                                index = 0
                                streak = 0
                                submitted = false
                            } else {
                                finished = true
                                onPlaySfx(SfxKind.CELEBRATE)
                                if (!completionRecorded) {
                                    onFinished(correctCount, exercises.size)
                                    completionRecorded = true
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
    answerWasCorrect: Boolean,
    correctAnswer: String,
    eliminated: List<String>,
    illustrations: Map<String, VocabularyItem> = emptyMap(),
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { option ->
            val optionIllustration = illustrations[option]?.takeIf {
                WordIllustrationRegistry.hasDedicatedIllustration(it.imageKey, it.wordEn)
            }
            val isEliminated = !submitted && eliminated.any { it.equals(option, ignoreCase = true) }
            val isSelected = selected.equals(option, ignoreCase = true)
            val isRight = option.equals(correctAnswer, ignoreCase = true)
            val bg = when {
                submitted && answerWasCorrect && isRight -> PetalColors.MeadowGreenLight
                submitted && isSelected && !isRight -> PetalColors.BerryPinkLight
                isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                submitted && answerWasCorrect && isRight -> PetalColors.MeadowGreen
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
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    optionIllustration?.let { item ->
                        WordIllustration(
                            visualTag = item.imageKey,
                            wordEn = item.wordEn,
                            size = 42.dp,
                        )
                    }
                    Text(
                        text = option,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isSelected || (submitted && answerWasCorrect && isRight)) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                // Crystal-clear ✓ / ✗ visual badge after submission!
                if (submitted && answerWasCorrect && isRight) {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).background(PetalColors.MeadowGreen)
                            .testTag("exercise_correct_answer_feedback"),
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
