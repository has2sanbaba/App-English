package app.zabanino.kids.ui.features.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.PersianText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.core.theme.parseHexColor
import app.zabanino.kids.data.database.WordMasteryState
import app.zabanino.kids.data.model.LessonContent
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

internal fun audioAwareGrammarExampleInstruction(instructionFa: String, hasAudio: Boolean): String =
    if (hasAudio && instructionFa.contains("با صدای بلند بخوان")) {
        "با دکمهٔ پخش گوش بده؛ اگر خواستی، خودت هم تکرار کن."
    } else {
        instructionFa
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    unit: UnitContent,
    lesson: LessonContent,
    onBack: () -> Unit,
    onPlayAudio: (assetPath: String?, textEn: String, slow: Boolean) -> Unit,
    onCompleteLesson: (scorePercent: Int) -> Unit,
    onGoToExercises: () -> Unit,
) {
    val adaptive = currentAdaptiveInfo()
    val accent = parseHexColor(unit.themeColorHex)
    var step by rememberSaveable { mutableIntStateOf(0) }
    val totalSteps = 5
    var completed by rememberSaveable { mutableStateOf(false) }
    var selfAssessment by rememberSaveable { mutableIntStateOf(-1) }
    val lessonListState = rememberLazyListState()

    LaunchedEffect(step) {
        lessonListState.scrollToItem(0)
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr(lesson.titleFa, lesson.titleEn),
                subtitle = tr("گام ${step + 1} از $totalSteps", "Step ${step + 1} of $totalSteps"),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = adaptive.horizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProgressPillBar(progress = (step + 1).toFloat() / totalSteps.toFloat(), color = accent)

            LazyColumn(
                state = lessonListState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                when (step) {
                    // Step 0: Warmup & Key Vocabulary (Word + Example Sentence Audio!)
                    0 -> {
                        item(key = "s0_intro") {
                            PipSpeechCard(
                                emotion = PipEmotion.TEACHING,
                                messageFa = lesson.instructionFa,
                                messageEn = lesson.instructionEn.ifBlank { "Look at the picture cues, predict the topic, then listen and try the new words." },
                                englishSubtitle = if (app.zabanino.kids.core.localization.LocalAppLanguage.current == app.zabanino.kids.core.localization.AppLanguage.EN) null else lesson.titleEn,
                            )
                        }
                        val lessonVocab = unit.vocabulary.filter { it.id in lesson.vocabularyIds }.ifEmpty { unit.vocabulary.take(6) }
                        items(items = lessonVocab, key = { it.id }) { item ->
                            val isEn = app.zabanino.kids.core.localization.LocalAppLanguage.current == app.zabanino.kids.core.localization.AppLanguage.EN
                            PetalCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    WordIllustration(
                                        visualTag = item.imageKey.ifBlank { item.category },
                                        wordEn = item.wordEn,
                                        accentColor = accent,
                                        size = 60.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        EnglishText(
                                            text = item.wordEn,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = accent,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        if (!isEn) {
                                            if (item.pronunciationHintFa.isNotBlank()) {
                                                PersianText(
                                                    text = item.pronunciationHintFa,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            PersianText(
                                                text = item.meaningFa,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                AudioActionRow(
                                    onPlayNormal = { onPlayAudio(item.audioAsset, item.wordEn, false) },
                                    onPlaySlow = { onPlayAudio(item.audioAsset, item.wordEn, true) },
                                    normalLabelFa = "بشنو واژه",
                                    normalLabelEn = "Word",
                                )
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f))
                                        .padding(10.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        EnglishText(text = item.exampleEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        if (!isEn) {
                                            PersianText(
                                                text = item.exampleFa,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        AudioActionRow(
                                            onPlayNormal = { onPlayAudio(item.exampleAudioAsset, item.exampleEn, false) },
                                            onPlaySlow = { onPlayAudio(item.exampleAudioAsset, item.exampleEn, true) },
                                            normalLabelFa = "بشنو جمله",
                                            normalLabelEn = "Sentence",
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Step 1: Child-friendly Grammar Patterns (Audio on EVERY example!)
                    1 -> {
                        item(key = "s1_intro") {
                            PipSpeechCard(
                                emotion = PipEmotion.FRIENDLY_HINT,
                                messageFa = "بیایید الگوهای جمله‌سازی ساده این بخش را یاد بگیریم و با صدای انگلیسی گوش دهیم!",
                                messageEn = "Let's learn and listen to the simple sentence patterns for this unit!",
                            )
                        }
                        items(items = unit.grammarPatterns, key = { it.id }) { g ->
                            PetalCard(borderColor = accent.copy(alpha = 0.35f)) {
                                EnglishText(
                                    text = g.pattern,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tr(g.explanationFa, g.explanationEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Spacer(Modifier.height(8.dp))
                                g.examples.forEach { ex ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                            .padding(10.dp),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            EnglishText(text = ex.en, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                            if (app.zabanino.kids.core.localization.LocalAppLanguage.current != app.zabanino.kids.core.localization.AppLanguage.EN) {
                                                PersianText(
                                                    text = audioAwareGrammarExampleInstruction(ex.fa, !ex.audioAsset.isNullOrBlank()),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            AudioActionRow(
                                                onPlayNormal = { onPlayAudio(ex.audioAsset, ex.en, false) },
                                                onPlaySlow = { onPlayAudio(ex.audioAsset, ex.en, true) },
                                                normalLabelFa = "بشنو جمله",
                                                normalLabelEn = "Listen",
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Step 2: Story & Interactive Dialogue (Full Native Audio!)
                    2 -> {
                        val primaryDialogue = unit.dialogues.firstOrNull()
                        item(key = "s2_story_header") {
                            PipSpeechCard(
                                emotion = PipEmotion.LISTENING,
                                messageFa = "به داستان کوتاه و مکالمه گوش بده و با شخصیت‌ها تکرار کن!",
                                messageEn = "Listen to the short story and dialogue, then repeat aloud!",
                                englishSubtitle = primaryDialogue?.titleEn ?: unit.story.titleEn,
                            )
                        }
                        if (primaryDialogue != null) {
                            items(items = primaryDialogue.lines, key = { "${it.speaker}_${it.textEn}" }) { line ->
                                PetalCard {
                                    TagPill(text = line.speaker, color = accent)
                                    Spacer(Modifier.height(8.dp))
                                    EnglishText(
                                        text = line.textEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (app.zabanino.kids.core.localization.LocalAppLanguage.current != app.zabanino.kids.core.localization.AppLanguage.EN) {
                                        PersianText(
                                            text = line.textFa,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    AudioActionRow(
                                        onPlayNormal = { onPlayAudio(line.audioAsset, line.textEn, false) },
                                        onPlaySlow = { onPlayAudio(line.audioAsset, line.textEn, true) },
                                    )
                                }
                            }
                        }
                        if (unit.story.panels.isNotEmpty()) {
                            item(key = "s2_story_card") {
                                PetalCard(borderColor = PetalColors.Purple.copy(alpha = 0.3f)) {
                                    TagPill(text = tr("داستانک شنیداری (Mini Story)", "Mini Story"), color = PetalColors.Purple)
                                    Spacer(Modifier.height(6.dp))
                                    Text(tr(unit.story.titleFa, unit.story.titleEn), style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(8.dp))
                                    unit.story.panels.forEach { panel ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                                .padding(10.dp),
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                EnglishText(panel.en, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                if (app.zabanino.kids.core.localization.LocalAppLanguage.current != app.zabanino.kids.core.localization.AppLanguage.EN) {
                                                    PersianText(panel.fa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Spacer(Modifier.height(2.dp))
                                                AudioActionRow(
                                                    onPlayNormal = { onPlayAudio(panel.audioAsset, panel.en, false) },
                                                    onPlaySlow = { onPlayAudio(panel.audioAsset, panel.en, true) },
                                                    normalLabelFa = "بشنو جمله",
                                                    normalLabelEn = "Listen",
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    val fullStoryEn = unit.story.panels.joinToString(" ") { it.en }
                                    AudioActionRow(
                                        onPlayNormal = { onPlayAudio(unit.story.audioAsset, fullStoryEn, false) },
                                        onPlaySlow = { onPlayAudio(unit.story.audioAsset, fullStoryEn, true) },
                                        normalLabelFa = "پخش کل داستان",
                                        normalLabelEn = "Full Story",
                                    )
                                }
                            }
                        }
                    }

                    // Step 3: Phonics (Tap any word to hear!) + CLIL + Culture + Values (with motto audio!)
                    3 -> {
                        item(key = "s3_phonics") {
                            PetalCard(borderColor = PetalColors.Purple.copy(alpha = 0.35f)) {
                                TagPill(text = tr("تلفظ و آواشناسی (Phonics)", "Phonics & Sounds"), color = PetalColors.Purple)
                                Spacer(Modifier.height(6.dp))
                                EnglishText(text = unit.phonics.sounds, style = MaterialTheme.typography.titleLarge, color = PetalColors.Purple)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    tr(unit.phonics.explanationFa, unit.phonics.explanationEn.ifBlank { unit.phonics.sounds }),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    unit.phonics.blendWords.forEach { bw ->
                                        Surface(
                                            onClick = { onPlayAudio(bw.audioAsset, bw.word, false) },
                                            shape = RoundedCornerShape(14.dp),
                                            color = accent.copy(alpha = 0.14f),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = bw.word,
                                                    tint = accent,
                                                )
                                                EnglishText(
                                                    text = bw.word,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = accent,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                val sampleText = unit.phonics.audioTextEn.ifBlank {
                                    unit.phonics.blendWords.joinToString(", ") { it.word }
                                }
                                AudioActionRow(
                                    onPlayNormal = { onPlayAudio(unit.phonics.audioAsset, sampleText, false) },
                                    onPlaySlow = { onPlayAudio(unit.phonics.audioAsset, sampleText, true) },
                                    normalLabelFa = "بشنو همه آواها",
                                    normalLabelEn = "All Sounds",
                                )
                            }
                        }
                        item(key = "s3_clil") {
                            PetalCard(borderColor = PetalColors.Teal.copy(alpha = 0.35f)) {
                                TagPill(text = "${tr("ارتباط با", "Content Connection:")} ${unit.clil.area}", color = PetalColors.Teal)
                                Spacer(Modifier.height(6.dp))
                                Text(tr(unit.clil.titleFa, unit.clil.titleEn), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    tr(unit.clil.summaryFa, unit.clil.summaryEn.ifBlank { unit.clil.titleEn }),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                if (unit.clil.projectPromptEn.isNotBlank() || unit.clil.projectPromptFa.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = PetalColors.Teal.copy(alpha = 0.08f),
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                tr("پروژهٔ کوتاه تألیفی", "Original mini-project"),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PetalColors.Teal,
                                            )
                                            Text(
                                                tr(unit.clil.projectPromptFa, unit.clil.projectPromptEn),
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                }
                                if (unit.clil.titleEn.equals("Counting 1 to 10", ignoreCase = true)) {
                                    Spacer(Modifier.height(10.dp))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        unit.clil.keyWords.take(10).forEachIndexed { index, number ->
                                            val quantity = index + 1
                                            Surface(
                                                onClick = { onPlayAudio(number.audioAsset, number.en, false) },
                                                modifier = Modifier.fillMaxWidth(0.47f),
                                                shape = RoundedCornerShape(16.dp),
                                                color = PetalColors.Teal.copy(alpha = 0.09f),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, PetalColors.Teal.copy(alpha = 0.26f)),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Text(
                                                            text = quantity.toString(),
                                                            style = MaterialTheme.typography.headlineMedium,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = PetalColors.Teal,
                                                        )
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                            contentDescription = tr("شنیدن ${number.en}", "Hear ${number.en}"),
                                                            tint = PetalColors.Teal,
                                                        )
                                                    }
                                                    EnglishText(number.en, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    PersianText(number.fa, style = MaterialTheme.typography.bodySmall)
                                                    Canvas(Modifier.fillMaxWidth().height(30.dp)) {
                                                        val gap = 13.dp.toPx()
                                                        val radius = 4.dp.toPx()
                                                        val firstRowCount = minOf(quantity, 5)
                                                        val secondRowCount = (quantity - 5).coerceAtLeast(0)
                                                        for (dot in 0 until quantity) {
                                                            val row = dot / 5
                                                            val col = dot % 5
                                                            val rowCount = if (row == 0) firstRowCount else secondRowCount
                                                            val startX = (size.width - (rowCount - 1) * gap) / 2f
                                                            drawCircle(
                                                                color = PetalColors.Teal,
                                                                radius = radius,
                                                                center = Offset(startX + col * gap, 8.dp.toPx() + row * gap),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "s3_culture_value") {
                            PetalCard(borderColor = PetalColors.WarmOrange.copy(alpha = 0.35f)) {
                                TagPill(text = tr("فرهنگ و ارزش‌های خوب", "Culture & Values"), color = PetalColors.WarmOrange)
                                Spacer(Modifier.height(6.dp))
                                Text(tr(unit.culture.titleFa, unit.culture.titleEn), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    tr(unit.culture.summaryFa, unit.culture.summaryEn.ifBlank { unit.culture.titleEn }),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(tr("ارزش اخلاقی: ${unit.values.titleFa}", "Value: ${unit.values.titleEn}"), style = MaterialTheme.typography.titleSmall, color = PetalColors.MeadowGreen)
                                Text(
                                    tr(unit.values.descriptionFa, unit.values.descriptionEn.ifBlank { unit.values.practicePhraseEn }),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Spacer(Modifier.height(6.dp))
                                EnglishText(unit.values.practicePhraseEn, style = MaterialTheme.typography.bodyMedium, color = PetalColors.MeadowGreen, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                AudioActionRow(
                                    onPlayNormal = { onPlayAudio(unit.values.audioAsset, unit.values.practicePhraseEn, false) },
                                    onPlaySlow = { onPlayAudio(unit.values.audioAsset, unit.values.practicePhraseEn, true) },
                                    normalLabelFa = "بشنو جمله",
                                    normalLabelEn = "Listen",
                                )
                            }
                        }
                        item(key = "s3_active_rehearsal") {
                            PetalCard(containerColor = accent.copy(alpha = 0.08f), borderColor = accent.copy(alpha = 0.3f)) {
                                Text(
                                    text = tr("تمرین حرکتی کوتاه", "Quick move-and-say practice"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = tr(
                                        "بلند شو، یکی از واژه‌ها را با حرکت نشان بده و با الگوی جملهٔ درس درباره‌اش حرف بزن. اگر دوست نداری حرکت کنی، به یک واژه اشاره کن.",
                                        "Stand up, act out a word, and use the lesson pattern to talk about it. Prefer not to move? Point to a word instead.",
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }

                    // Step 4: Completion Celebration
                    else -> {
                        item(key = "s4_done") {
                            PipSpeechCard(
                                emotion = PipEmotion.CONGRATULATIONS,
                                messageFa = "آفرین قهرمان! این درس را با موفقیت به پایان رساندی و ستاره گرفتی!",
                                messageEn = "Bravo champion! You completed this lesson and earned stars!",
                                englishSubtitle = "Great job! Keep shining!",
                            )
                        }
                        item(key = "s4_reflection") {
                            PetalCard(borderColor = PetalColors.MeadowGreen.copy(alpha = 0.35f)) {
                                Text(
                                    text = tr("به یادگیری‌ات فکر کن", "Reflect on your learning"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PetalColors.MeadowGreen,
                                )
                                Spacer(Modifier.height(6.dp))
                                val selfCheck = tr(lesson.selfCheckFa, lesson.selfCheckEn).ifBlank {
                                    tr("یک واژه و یک جمله را برای هم‌کلاسی‌ات بگو.", "Say one new word and one sentence to a partner.")
                                }
                                Text(selfCheck, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = tr("حالا خودت انتخاب کن:", "Choose how you feel:"),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PrimaryPillButton(
                                        text = tr("می‌توانم به‌کار ببرم", "I can use it"),
                                        onClick = { selfAssessment = 1 },
                                        modifier = Modifier.weight(1f),
                                        containerColor = if (selfAssessment == 1) PetalColors.MeadowGreen else accent,
                                    )
                                    SecondaryPillButton(
                                        text = if (selfAssessment == 0) tr("✓ بیشتر تمرین می‌کنم", "✓ I need more practice") else tr("بیشتر تمرین می‌کنم", "I need more practice"),
                                        onClick = { selfAssessment = 0 },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        item(key = "s4_next") {
                            PetalCard {
                                Text(
                                    text = tr("حالا نوبت تمرین‌های سرگرم‌کننده است!", "Now try the fun interactive exercises!"),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(Modifier.height(10.dp))
                                PrimaryPillButton(
                                    text = tr("شروع تمرین‌های این یونیت", "Start Unit Exercises"),
                                    icon = Icons.Rounded.PlayArrow,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onGoToExercises,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom step navigation bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (step > 0) {
                    SecondaryPillButton(
                        text = tr("قبلی", "Back"),
                        modifier = Modifier.weight(1f),
                        onClick = { step -= 1 },
                    )
                }
                PrimaryPillButton(
                    text = if (step < totalSteps - 1) tr("مرحله بعدی", "Next Step") else tr("ثبت پایان درس", "Finish Lesson"),
                    icon = if (step < totalSteps - 1) Icons.Rounded.PlayArrow else Icons.Rounded.CheckCircle,
                    containerColor = accent,
                    modifier = Modifier.weight(1.4f),
                    enabled = step < totalSteps - 1 || selfAssessment >= 0,
                    onClick = {
                        if (step < totalSteps - 1) {
                            step += 1
                        } else {
                            if (!completed) {
                                completed = true
                                onCompleteLesson(if (selfAssessment == 1) 100 else 70)
                            }
                            onBack()
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabularyExplorerScreen(
    unit: UnitContent,
    state: AppUiState,
    onBack: () -> Unit,
    onPlayAudio: (assetPath: String?, textEn: String, slow: Boolean) -> Unit,
    onToggleFavorite: (vocabId: String) -> Unit,
    onMarkReview: (vocabId: String, known: Boolean) -> Unit,
) {
    val adaptive = currentAdaptiveInfo()
    val accent = parseHexColor(unit.themeColorHex)
    var filterMode by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Favorites, 2=Needs Practice
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var isFlipped by rememberSaveable { mutableStateOf(false) }

    val filtered = unit.vocabulary.filter { item ->
        val progress = state.wordProgress[item.id]
        when (filterMode) {
            1 -> progress?.isFavorite == true
            2 -> progress == null || progress.stateEnum() !in setOf(WordMasteryState.ALMOST_MASTERED, WordMasteryState.MASTERED)
            else -> true
        }
    }.ifEmpty { unit.vocabulary }

    val safeIndex = currentIndex.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
    val activeItem: VocabularyItem? = filtered.getOrNull(safeIndex)

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("واژگان: ${unit.titleFa}", "Vocabulary: ${unit.titleEn}"),
                subtitle = "${safeIndex + 1} / ${filtered.size}",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = adaptive.horizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0; currentIndex = 0; isFlipped = false },
                    label = { Text(tr("همه (${unit.vocabulary.size})", "All (${unit.vocabulary.size})"), maxLines = 1, softWrap = false) },
                )
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1; currentIndex = 0; isFlipped = false },
                    label = { Text(tr("نشان‌شده‌ها", "Favorites"), maxLines = 1, softWrap = false) },
                )
                FilterChip(
                    selected = filterMode == 2,
                    onClick = { filterMode = 2; currentIndex = 0; isFlipped = false },
                    label = { Text(tr("نیاز به تمرین", "Practice"), maxLines = 1, softWrap = false) },
                )
            }

            if (activeItem != null) {
                val progress = state.wordProgress[activeItem.id]
                val isFav = progress?.isFavorite == true
                val masteryLabel = when (progress?.stateEnum() ?: WordMasteryState.NEW) {
                    WordMasteryState.NEW -> tr("جدید", "New")
                    WordMasteryState.LEARNING, WordMasteryState.PRACTICING -> tr("در حال یادگیری", "Learning")
                    WordMasteryState.NEEDS_REVIEW -> tr("نیازمند مرور", "Needs Review")
                    WordMasteryState.ALMOST_MASTERED, WordMasteryState.MASTERED -> tr("مسلط", "Mastered")
                }

                PetalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable { isFlipped = !isFlipped },
                    borderColor = accent.copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TagPill(text = masteryLabel, color = accent)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleFavorite(activeItem.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = tr("نشان‌گذاری واژه", "Favorite word"),
                                    tint = PetalColors.SunnyGold,
                                )
                            }
                            IconButton(onClick = { isFlipped = !isFlipped }) {
                                Icon(
                                    imageVector = Icons.Rounded.Flip,
                                    contentDescription = tr("برگرداندن کارت", "Flip card"),
                                    tint = accent,
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            WordIllustration(
                                visualTag = activeItem.imageKey.ifBlank { activeItem.category },
                                wordEn = activeItem.wordEn,
                                accentColor = accent,
                                size = if (adaptive.isNarrowPhone) 86.dp else 104.dp,
                            )
                            val isEn = app.zabanino.kids.core.localization.LocalAppLanguage.current == app.zabanino.kids.core.localization.AppLanguage.EN
                            if (!isFlipped) {
                                EnglishText(
                                    text = activeItem.wordEn,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                )
                                if (!isEn && activeItem.pronunciationHintFa.isNotBlank()) {
                                    PersianText(
                                        text = activeItem.pronunciationHintFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = tr("برای دیدن معنی و مثال، روی کارت ضربه بزن", "Tap card to flip for example sentence"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                AudioActionRow(
                                    onPlayNormal = { onPlayAudio(activeItem.audioAsset, activeItem.wordEn, false) },
                                    onPlaySlow = { onPlayAudio(activeItem.audioAsset, activeItem.wordEn, true) },
                                    normalLabelFa = "بشنو واژه",
                                    normalLabelEn = "Word",
                                )
                            } else {
                                if (!isEn) {
                                    PersianText(
                                        text = activeItem.meaningFa,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                    )
                                } else {
                                    EnglishText(
                                        text = activeItem.wordEn,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                EnglishText(
                                    text = activeItem.exampleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                                if (!isEn) {
                                    PersianText(
                                        text = activeItem.exampleFa,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                AudioActionRow(
                                    onPlayNormal = { onPlayAudio(activeItem.exampleAudioAsset, activeItem.exampleEn, false) },
                                    onPlaySlow = { onPlayAudio(activeItem.exampleAudioAsset, activeItem.exampleEn, true) },
                                    normalLabelFa = "بشنو جمله",
                                    normalLabelEn = "Sentence",
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryPillButton(
                        text = tr("تمرین بیشتر", "Practice Again"),
                        icon = Icons.Rounded.Refresh,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onMarkReview(activeItem.id, false)
                            isFlipped = false
                            currentIndex = (safeIndex + 1) % filtered.size
                        },
                    )
                    PrimaryPillButton(
                        text = tr("بلدم!", "I Know It!"),
                        icon = Icons.Rounded.CheckCircle,
                        containerColor = PetalColors.MeadowGreen,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onMarkReview(activeItem.id, true)
                            isFlipped = false
                            currentIndex = (safeIndex + 1) % filtered.size
                        },
                    )
                }
            }
        }
    }
}
