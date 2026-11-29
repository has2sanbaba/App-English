package app.petalspeak.kids.ui.features.assessments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.audio.SfxKind
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.PersianText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.model.CheckpointContent
import app.petalspeak.kids.data.model.Exercise
import app.petalspeak.kids.data.model.StartersContent
import app.petalspeak.kids.domain.exercisegenerator.QuizEvaluator
import app.petalspeak.kids.ui.components.AudioActionRow
import app.petalspeak.kids.ui.components.PetalCard
import app.petalspeak.kids.ui.components.PetalTopBar
import app.petalspeak.kids.ui.components.PipEmotion
import app.petalspeak.kids.ui.components.PipSpeechCard
import app.petalspeak.kids.ui.components.PrimaryPillButton
import app.petalspeak.kids.ui.components.TagPill
import app.petalspeak.kids.ui.features.exercise.ExerciseRunnerScreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckpointScreen(
    checkpoints: List<CheckpointContent>,
    initialCheckpointId: String,
    allVocab: List<app.petalspeak.kids.data.model.VocabularyItem> = emptyList(),
    onBack: () -> Unit,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onAnswerEvaluated: (Exercise, Boolean) -> Unit = { _, _ -> },
    onCheckpointFinished: (checkpointId: String, titleFa: String, correct: Int, total: Int) -> Unit,
) {
    var selectedId by rememberSaveable { mutableStateOf(initialCheckpointId) }
    var runningQuiz by rememberSaveable { mutableStateOf(false) }
    val active = checkpoints.firstOrNull { it.id == selectedId } ?: checkpoints.firstOrNull()

    if (runningQuiz && active != null) {
        ExerciseRunnerScreen(
            titleFa = active.titleFa,
            titleEn = active.titleEn,
            exercises = active.exercises,
            allVocab = allVocab,
            onBack = { runningQuiz = false },
            onPlayAudio = onPlayAudio,
            onPlaySfx = onPlaySfx,
            onAnswerEvaluated = onAnswerEvaluated,
            onFinished = { correct, total ->
                onCheckpointFinished(active.id, active.titleFa, correct, total)
            },
        )
        return
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("ایستگاه‌های ارزیابی (Checkpoints)", "Checkpoints 1–3"),
                subtitle = tr("مرور و سنجش ترکیبی هر سه یونیت", "Review every 3 units"),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "cp_tabs") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    checkpoints.forEachIndexed { i, cp ->
                        FilterChip(
                            selected = cp.id == active?.id,
                            onClick = { selectedId = cp.id },
                            label = { Text(tr("ارزیابی ${i + 1}", "Checkpoint ${i + 1}"), maxLines = 1, softWrap = false) },
                        )
                    }
                }
            }

            if (active != null) {
                item(key = "cp_intro") {
                    PipSpeechCard(
                        emotion = PipEmotion.EXCITED,
                        messageFa = "در این ایستگاه ارزیابی، مهارت‌های ۳ یونیت اخیر را با هم مرور می‌کنیم!",
                        messageEn = "In this checkpoint, let's celebrate everything you learned in the last 3 units!",
                        englishSubtitle = active.titleEn,
                    )
                }

                item(key = "cp_card") {
                    val coveredNums = active.coveredUnitIds.mapNotNull { id ->
                        id.removePrefix("unit_").toIntOrNull()
                    }
                    val coveredLabelFa = if (coveredNums.isNotEmpty()) {
                        coveredNums.joinToString("، ") { "یونیت $it" }
                    } else {
                        active.coveredUnitIds.joinToString("، ")
                    }
                    val coveredLabelEn = if (coveredNums.isNotEmpty()) {
                        coveredNums.joinToString(", ") { "Unit $it" }
                    } else {
                        active.coveredUnitIds.joinToString(", ")
                    }
                    PetalCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = PetalColors.SunnyGold.copy(alpha = 0.45f),
                    ) {
                        Text(tr(active.titleFa, active.titleEn), style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr(
                                "پوشش بخش‌ها: $coveredLabelFa • ${active.exercises.size} سؤال ترکیبی",
                                "Covers: $coveredLabelEn • ${active.exercises.size} mixed questions",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tr(
                                active.canDoStatements.joinToString("\n✓ ", prefix = "✓ ") { it.fa },
                                active.canDoStatements.joinToString("\n✓ ", prefix = "✓ ") { it.en },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(14.dp))
                        PrimaryPillButton(
                            text = tr("شروع ارزیابی ایستگاه", "Start Checkpoint Quiz"),
                            icon = Icons.Rounded.PlayArrow,
                            containerColor = PetalColors.SunnyGold,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { runningQuiz = true },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CambridgeStartersScreen(
    content: StartersContent?,
    allVocab: List<app.petalspeak.kids.data.model.VocabularyItem> = emptyList(),
    onBack: () -> Unit,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onAnswerEvaluated: (Exercise, Boolean) -> Unit = { _, _ -> },
    onStartersCompleted: (correct: Int, total: Int) -> Unit,
) {
    var activePaperId by rememberSaveable { mutableStateOf<String?>(null) }
    var earnedShields by rememberSaveable { mutableIntStateOf(0) }

    val selectedPaper = content?.papers?.firstOrNull { it.id == activePaperId }
    val selectedExercises: List<Exercise> = selectedPaper?.exercises ?: emptyList()

    if (selectedPaper != null && selectedExercises.isNotEmpty()) {
        ExerciseRunnerScreen(
            titleFa = selectedPaper.titleFa,
            titleEn = selectedPaper.titleEn,
            exercises = selectedExercises,
            allVocab = allVocab,
            onBack = { activePaperId = null },
            onPlayAudio = onPlayAudio,
            onPlaySfx = onPlaySfx,
            onAnswerEvaluated = onAnswerEvaluated,
            onFinished = { correct, total ->
                earnedShields = QuizEvaluator.calculateStartersShields(correct, total)
                onStartersCompleted(correct, total)
            },
        )
        return
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("تمرین کمبریج Pre A1 Starters", "Pre A1 Starters Practice"),
                subtitle = tr("آزمون تمرینی مستقل • ۵ سپر انگیزشی", "Original Practice Paper • 5 Shields"),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        if (content == null) return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "st_intro") {
                PipSpeechCard(
                    emotion = PipEmotion.CONGRATULATIONS,
                    messageFa = "آماده تمرین شبیه‌ساز آزمون کمبریج Pre A1 Starters هستی؟ در این آزمون هیچ ردی وجود ندارد و ۱ تا ۵ سپر می‌گیری!",
                    messageEn = "Ready for Pre A1 Starters practice? There is no pass or fail — every learner earns 1 to 5 celebratory shields!",
                    englishSubtitle = "Pre A1 Starters • 1–5 Shields",
                )
            }

            item(key = "st_shields") {
                PetalCard(
                    containerColor = PetalColors.BerryPinkLight.copy(alpha = 0.5f),
                    borderColor = PetalColors.BerryPink.copy(alpha = 0.35f),
                ) {
                    Text(
                        text = tr("سپرهای کسب‌شده در تمرین کمبریج (از ۱ تا ۵ سپر)", "Practice Shields Meter (1 to 5 Shields)"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(5) { idx ->
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (idx < earnedShields) PetalColors.BerryPink else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(content.disclaimerFa, content.disclaimerEn.ifBlank { "Independent Pre-A1 Starters practice simulator." }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(items = content.papers, key = { it.id }) { paper ->
                PetalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TagPill(text = "${paper.maxShields} ${tr("سپر", "Shields")}", color = PetalColors.BerryPink)
                        Text("${paper.exercises.size} ${tr("سوال", "items")}", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(tr(paper.titleFa, paper.titleEn), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr(paper.descriptionFa, paper.descriptionEn.ifBlank { paper.titleEn }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryPillButton(
                        text = tr("شروع این بخش", "Start Section"),
                        icon = Icons.Rounded.PlayArrow,
                        containerColor = PetalColors.BerryPink,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { activePaperId = paper.id },
                    )
                }
            }

            item(key = "speaking_header") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = PetalColors.Purple)
                    Text(tr("کارت‌های آمادگی مکالمه (Speaking Prep)", "Speaking Preparation Prompts"), style = MaterialTheme.typography.titleLarge)
                }
            }

            items(items = content.speakingPrompts, key = { "sp_${it.part}" }) { prompt ->
                val isEn = app.petalspeak.kids.core.localization.LocalAppLanguage.current == app.petalspeak.kids.core.localization.AppLanguage.EN
                PetalCard(borderColor = PetalColors.Purple.copy(alpha = 0.3f)) {
                    TagPill(text = tr("بخش ${prompt.part}: ${prompt.titleFa}", "Part ${prompt.part}: ${prompt.titleEn}"), color = PetalColors.Purple)
                    Spacer(Modifier.height(6.dp))
                    EnglishText(prompt.examinerPromptEn, style = MaterialTheme.typography.titleMedium, color = PetalColors.Purple)
                    if (!isEn) {
                        PersianText(prompt.examinerPromptFa, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    EnglishText("${tr("نمونه پاسخ:", "Model answer:")} ${prompt.modelAnswerEn}", style = MaterialTheme.typography.bodyMedium)
                    if (!isEn) {
                        PersianText(prompt.modelAnswerFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AudioActionRow(
                            onPlayNormal = { onPlayAudio(prompt.audioAsset, prompt.examinerPromptEn, false) },
                            onPlaySlow = { onPlayAudio(prompt.audioAsset, prompt.examinerPromptEn, true) },
                            normalLabelFa = "بشنو سوال",
                            normalLabelEn = "Question",
                        )
                        AudioActionRow(
                            onPlayNormal = { onPlayAudio(prompt.modelAnswerAudioAsset, prompt.modelAnswerEn, false) },
                            onPlaySlow = { onPlayAudio(prompt.modelAnswerAudioAsset, prompt.modelAnswerEn, true) },
                            normalLabelFa = "بشنو پاسخ",
                            normalLabelEn = "Answer",
                        )
                    }
                }
            }
        }
    }
}
