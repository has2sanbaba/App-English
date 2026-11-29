package app.petalspeak.kids.ui.features.exercise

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.adaptive.currentAdaptiveInfo
import app.petalspeak.kids.core.audio.SfxKind
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.model.Exercise
import app.petalspeak.kids.data.model.ExerciseType
import app.petalspeak.kids.data.model.SourceTag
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
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var lastCorrect by rememberSaveable { mutableStateOf(false) }
    var showHint by rememberSaveable { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }

    var selectedOption by rememberSaveable(index) { mutableStateOf("") }
    var typedAnswer by rememberSaveable(index) { mutableStateOf("") }
    val selectedTiles = remember(index) { mutableStateListOf<Int>() }

    // Pair matching state
    var selectedLeft by rememberSaveable(index) { mutableStateOf<String?>(null) }
    val matchedPairs = remember(index) { mutableStateListOf<Pair<String, String>>() }

    val current = exercises.getOrNull(index)

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr(titleFa, titleEn),
                subtitle = if (exercises.isNotEmpty() && !finished) {
                    tr("سوال ${index + 1} از ${exercises.size}", "Question ${index + 1} of ${exercises.size}")
                } else {
                    null
                },
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        if (exercises.isEmpty()) {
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
            val percent = if (exercises.isNotEmpty()) (correctCount * 100) / exercises.size else 100
            val stars = QuizEvaluator.calculateStars(correctCount, exercises.size)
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
                    emotion = if (percent >= 65) PipEmotion.CONGRATULATIONS else PipEmotion.ENCOURAGING,
                    messageFa = if (percent >= 65) {
                        "فوق‌العاده بود! $correctCount از ${exercises.size} پاسخ درست دادی و $stars ستاره طلایی گرفتی!"
                    } else {
                        "تلاش عالی بود! $correctCount از ${exercises.size} پاسخ درست دادی. هر بار تمرین باعث پیشرفت بیشترت می‌شه!"
                    },
                    messageEn = "Awesome effort! You scored $correctCount / ${exercises.size} ($percent%) and earned $stars stars!",
                    englishSubtitle = "Well done! Keep practicing!",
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
                                modifier = Modifier.padding(6.dp),
                            )
                        }
                    }
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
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
                            index = 0
                            correctCount = 0
                            submitted = false
                            showHint = false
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

        val adaptive = currentAdaptiveInfo()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = adaptive.horizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProgressPillBar(progress = (index + 1).toFloat() / exercises.size.toFloat())

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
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
                            text = tr("تمرین اضافه (Extra Practice)", "Extra Practice"),
                            color = PetalColors.Purple,
                        )
                    }
                }

                PetalCard {
                    Text(
                        text = tr(current.promptFa, current.promptEn),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    EnglishText(
                        text = current.promptEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    // ZERO-SPOILER AUDIO: only play explicit pre-answer prompt audio (audioAsset / audioTextEn),
                    // NEVER falling back to current.correctAnswer!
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
                                size = 84.dp,
                            )
                        }
                    }
                }

                when (current.type) {
                    ExerciseType.WORD_MATCHING, ExerciseType.MEMORY_CARDS, ExerciseType.DRAG_AND_DROP -> {
                        if (current.pairs.isNotEmpty()) {
                            val rightPool = remember(current.id) { current.pairs.map { it.right }.shuffled() }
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
                                                .defaultMinSize(minHeight = 48.dp)
                                                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                                        ) {
                                            Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                                EnglishText(p.left, style = MaterialTheme.typography.titleSmall)
                                            }
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rightPool.forEach { rightVal ->
                                        val isPaired = matchedPairs.any { it.second == rightVal }
                                        Surface(
                                            onClick = {
                                                val left = selectedLeft
                                                if (!submitted && left != null && !isPaired) {
                                                    matchedPairs.add(left to rightVal)
                                                    selectedLeft = null
                                                    selectedOption = matchedPairs.joinToString("|") { "${it.first}=${it.second}" }
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isPaired) PetalColors.MeadowGreenLight else MaterialTheme.colorScheme.surface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                                        ) {
                                            Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                                Text(rightVal, style = MaterialTheme.typography.bodyMedium)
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
                                options = current.options.ifEmpty { listOf(current.correctAnswer) },
                                selected = selectedOption,
                                submitted = submitted,
                                correctAnswer = current.correctAnswer,
                                onSelect = { selectedOption = it },
                            )
                        }
                    }

                    ExerciseType.SENTENCE_BUILDER, ExerciseType.WORD_ORDERING, ExerciseType.SPELLING_PRACTICE, ExerciseType.WORD_PUZZLE -> {
                        val isLetterMode = current.type in setOf(ExerciseType.WORD_ORDERING, ExerciseType.SPELLING_PRACTICE, ExerciseType.WORD_PUZZLE)
                        val tiles = remember(current.id) {
                            if (current.options.isNotEmpty()) {
                                current.options
                            } else if (isLetterMode) {
                                val orig = current.correctAnswer.replace(" ", "").map { it.toString() }
                                val sh = orig.shuffled()
                                if (sh == orig && orig.size > 1) orig.reversed() else sh
                            } else {
                                val orig = current.correctAnswer.split(" ").filter { it.isNotBlank() }
                                val sh = orig.shuffled()
                                if (sh == orig && orig.size > 1) orig.reversed() else sh
                            }
                        }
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
                                color = MaterialTheme.colorScheme.primary,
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
                        if (current.options.isNotEmpty()) {
                            OptionButtonList(
                                options = current.options,
                                selected = selectedOption,
                                submitted = submitted,
                                correctAnswer = current.correctAnswer,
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
                        val options = current.options.ifEmpty { listOf("True", "False") }
                        OptionButtonList(
                            options = options,
                            selected = selectedOption,
                            submitted = submitted,
                            correctAnswer = current.correctAnswer,
                            onSelect = { selectedOption = it },
                        )
                    }
                }

                if (showHint && !submitted && !current.hintFa.isNullOrBlank()) {
                    PipSpeechCard(
                        emotion = PipEmotion.FRIENDLY_HINT,
                        messageFa = current.hintFa,
                        messageEn = current.hintFa,
                    )
                }

                if (submitted) {
                    PipSpeechCard(
                        emotion = if (lastCorrect) PipEmotion.CELEBRATING else PipEmotion.ENCOURAGING,
                        messageFa = if (lastCorrect) {
                            "آفرین! ${current.explanationFa}"
                        } else {
                            "اشکالی نداره دوست من! ${current.explanationFa}"
                        },
                        messageEn = if (lastCorrect) {
                            "Awesome! That's completely correct!"
                        } else {
                            "Nice try! Correct answer: ${current.correctAnswer}"
                        },
                        englishSubtitle = current.correctAnswer.take(54),
                    )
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!submitted) {
                    if (!current.hintFa.isNullOrBlank()) {
                        SecondaryPillButton(
                            text = tr("راهنمایی", "Hint"),
                            icon = Icons.Rounded.Lightbulb,
                            onClick = { showHint = !showHint },
                        )
                    }
                    PrimaryPillButton(
                        text = tr("بررسی پاسخ", "Check Answer"),
                        icon = Icons.Rounded.Check,
                        enabled = selectedOption.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val result = QuizEvaluator.evaluate(current, selectedOption, index)
                            lastCorrect = result.isCorrect
                            submitted = true
                            if (result.isCorrect) {
                                correctCount += 1
                                onPlaySfx(SfxKind.CORRECT)
                            } else {
                                onPlaySfx(SfxKind.TRY_AGAIN)
                            }
                        },
                    )
                } else {
                    PrimaryPillButton(
                        text = if (index < exercises.lastIndex) tr("سوال بعدی", "Next Question") else tr("دیدن نتیجه", "See Result"),
                        icon = Icons.Rounded.Check,
                        containerColor = if (lastCorrect) PetalColors.MeadowGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (index < exercises.lastIndex) {
                                index += 1
                                submitted = false
                                showHint = false
                            } else {
                                finished = true
                                onPlaySfx(SfxKind.CELEBRATE)
                                onFinished(correctCount, exercises.size)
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
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { option ->
            val isSelected = selected.equals(option, ignoreCase = true)
            val isRight = option.equals(correctAnswer, ignoreCase = true)
            val bg = when {
                submitted && isRight -> PetalColors.MeadowGreenLight
                submitted && isSelected && !isRight -> PetalColors.WarmOrangeLight
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                submitted && isRight -> PetalColors.MeadowGreen
                submitted && isSelected && !isRight -> PetalColors.WarmOrange
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg)
                    .border(2.dp, border, RoundedCornerShape(18.dp))
                    .clickable(enabled = !submitted) { onSelect(option) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected || (submitted && isRight)) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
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
