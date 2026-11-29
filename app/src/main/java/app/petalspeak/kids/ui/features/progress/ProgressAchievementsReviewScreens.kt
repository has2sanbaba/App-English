package app.petalspeak.kids.ui.features.progress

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import app.petalspeak.kids.core.theme.parseHexColor
import app.petalspeak.kids.data.database.WordMasteryState
import app.petalspeak.kids.domain.exercisegenerator.CustomExerciseGenerator
import app.petalspeak.kids.domain.gamification.GamificationEngine
import app.petalspeak.kids.ui.components.AudioActionRow
import app.petalspeak.kids.ui.components.PetalCard
import app.petalspeak.kids.ui.components.PetalTopBar
import app.petalspeak.kids.ui.components.PipEmotion
import app.petalspeak.kids.ui.components.PipSpeechCard
import app.petalspeak.kids.ui.components.PrimaryPillButton
import app.petalspeak.kids.ui.components.ProgressPillBar
import app.petalspeak.kids.ui.components.TagPill
import app.petalspeak.kids.ui.features.exercise.ExerciseRunnerScreen
import app.petalspeak.kids.ui.state.AppUiState

@Composable
fun ProgressAndAchievementsScreen(
    state: AppUiState,
    onBack: (() -> Unit)? = null,
) {
    val profile = state.activeProfile
    val totalStars = profile?.totalStars ?: 0
    val (levelNum, levelLabelFa) = GamificationEngine.computeLearnerLevel(totalStars)
    val (_, levelLabelEn) = GamificationEngine.computeLearnerLevelEn(totalStars)
    val badges = GamificationEngine.allBadges

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("پیشرفت و دستاوردها", "Progress & Achievements"),
                subtitle = profile?.nickname,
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
            item(key = "prog_hero") {
                PipSpeechCard(
                    emotion = PipEmotion.CELEBRATING,
                    messageFa = "سطح فعلی تو: $levelLabelFa (سطح $levelNum)! تا حالا $totalStars ستاره و ${state.totalMasteredWords()} واژه مسلط جمع کردی!",
                    messageEn = "Your current rank: $levelLabelEn (Level $levelNum)! You have $totalStars stars and ${state.totalMasteredWords()} mastered words!",
                    englishSubtitle = "Level $levelNum • $totalStars Stars",
                )
            }

            item(key = "prog_summary") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PetalCard(modifier = Modifier.weight(1f)) {
                        Text("$totalStars", style = MaterialTheme.typography.headlineMedium, color = PetalColors.SunnyGold)
                        Text(tr("ستاره‌ها", "Stars"), style = MaterialTheme.typography.labelMedium)
                    }
                    PetalCard(modifier = Modifier.weight(1f)) {
                        Text("${state.totalCompletedLessons()}", style = MaterialTheme.typography.headlineMedium, color = PetalColors.SkyBlue)
                        Text(tr("درس‌ها", "Lessons"), style = MaterialTheme.typography.labelMedium)
                    }
                    PetalCard(modifier = Modifier.weight(1f)) {
                        Text("${state.achievements.size}/${badges.size}", style = MaterialTheme.typography.headlineMedium, color = PetalColors.Purple)
                        Text(tr("مدال‌ها", "Badges"), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            item(key = "badges_header") {
                Text(tr("مدال‌های تشویقی (بدون استرس و بدون تنبیه)", "Encouraging Badges"), style = MaterialTheme.typography.titleLarge)
            }

            items(items = badges, key = { it.id }) { badge ->
                val unlocked = badge.id in state.achievements
                PetalCard(
                    containerColor = if (unlocked) PetalColors.SunnyGoldLight.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                    borderColor = if (unlocked) PetalColors.SunnyGold else MaterialTheme.colorScheme.outlineVariant,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (unlocked) PetalColors.SunnyGold else MaterialTheme.colorScheme.outline,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr(badge.titleFa, badge.titleEn), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = tr(badge.descriptionFa, badge.descriptionEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TagPill(
                            text = if (unlocked) tr("باز شد!", "Unlocked") else tr("در مسیر", "In Progress"),
                            color = if (unlocked) PetalColors.MeadowGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "units_header") {
                Text(tr("پیشرفت هر یونیت کتاب", "Progress by Unit"), style = MaterialTheme.typography.titleLarge)
            }

            items(items = state.allUnits, key = { "p_${it.id}" }) { unit ->
                val pct = state.unitCompletionPercent(unit.id)
                val accent = parseHexColor(unit.themeColorHex)
                PetalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(tr(unit.titleFa, unit.titleEn), style = MaterialTheme.typography.titleSmall)
                        Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    Spacer(Modifier.height(6.dp))
                    ProgressPillBar(progress = pct, color = accent)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReviewCenterScreen(
    state: AppUiState,
    onBack: (() -> Unit)? = null,
    onPlayAudio: (String?, String, Boolean) -> Unit,
    onPlaySfx: (SfxKind) -> Unit,
    onAnswerEvaluated: (app.petalspeak.kids.data.model.Exercise, Boolean) -> Unit = { _, _ -> },
    onRecordReviewSession: (correct: Int, total: Int) -> Unit,
) {
    val dueVocab = state.dueVocabItems()
    val favorites = state.allVocab.filter { state.wordProgress[it.id]?.isFavorite == true }
    var runningSmartReview by rememberSaveable { mutableStateOf(false) }

    if (runningSmartReview) {
        val sample = dueVocab.take(8).ifEmpty { state.allVocab.take(8) }
        val generated = remember(runningSmartReview, sample) {
            CustomExerciseGenerator.generateReviewSession(
                dueVocab = sample,
                allVocab = state.allVocab.ifEmpty { sample },
                seed = kotlin.random.Random.nextLong(),
            )
        }
        ExerciseRunnerScreen(
            titleFa = "جلسه مرور هوشمند واژگان",
            titleEn = "Smart Spaced Repetition Review",
            exercises = generated,
            allVocab = state.allVocab,
            onBack = { runningSmartReview = false },
            onPlayAudio = onPlayAudio,
            onPlaySfx = onPlaySfx,
            onAnswerEvaluated = onAnswerEvaluated,
            onFinished = { correct, total ->
                onRecordReviewSession(correct, total)
            },
        )
        return
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("مرکز مرور هوشمند (SRS)", "Smart Review Center"),
                subtitle = tr("${dueVocab.size} واژه آماده مرور", "${dueVocab.size} words ready"),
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
            item(key = "rev_intro") {
                PipSpeechCard(
                    emotion = PipEmotion.FRIENDLY_HINT,
                    messageFa = "مرور هوشمند بهت کمک می‌کنه واژه‌های جدید یا سخت‌تر را درست سرِ وقت یادآوری کنی و هیچ‌وقت فراموش نکنی!",
                    messageEn = "Spaced Repetition brings back tricky or new words at the right time so you remember them effortlessly!",
                )
            }

            item(key = "rev_cta") {
                PetalCard(borderColor = PetalColors.Teal.copy(alpha = 0.45f)) {
                    Text(tr("جلسه مرور ۵ دقیقه‌ای آماده است", "5-Minute Smart Review Ready"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr(
                            "شامل واژه‌های نیازمند تمرین بیشتر و واژه‌های نشان‌شده (${favorites.size} مورد)",
                            "Focuses on due words plus your ${favorites.size} bookmarked words",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryPillButton(
                        text = tr("شروع مرور هوشمند", "Start Smart Review"),
                        icon = Icons.Rounded.AutoAwesome,
                        containerColor = PetalColors.Teal,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { runningSmartReview = true },
                    )
                }
            }

            item(key = "due_header") {
                Text(tr("واژه‌های آماده مرور", "Words Due for Review"), style = MaterialTheme.typography.titleLarge)
            }

            items(items = dueVocab.take(20), key = { it.id }) { item ->
                val isEn = app.petalspeak.kids.core.localization.LocalAppLanguage.current == app.petalspeak.kids.core.localization.AppLanguage.EN
                val progress = state.wordProgress[item.id]
                val fraction = when (progress?.stateEnum() ?: WordMasteryState.NEW) {
                    WordMasteryState.NEW -> 0.05f
                    WordMasteryState.NEEDS_REVIEW -> 0.25f
                    WordMasteryState.LEARNING -> 0.40f
                    WordMasteryState.PRACTICING -> 0.65f
                    WordMasteryState.ALMOST_MASTERED -> 0.85f
                    WordMasteryState.MASTERED -> 1.0f
                }
                PetalCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            EnglishText(item.wordEn, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            if (!isEn) {
                                PersianText(item.meaningFa, style = MaterialTheme.typography.bodySmall)
                            } else if (item.exampleEn.isNotBlank()) {
                                EnglishText(item.exampleEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AudioActionRow(
                                onPlayNormal = { onPlayAudio(item.audioAsset, item.wordEn, false) },
                                onPlaySlow = { onPlayAudio(item.audioAsset, item.wordEn, true) },
                                normalLabelFa = "واژه",
                                normalLabelEn = "Word",
                            )
                            AudioActionRow(
                                onPlayNormal = { onPlayAudio(item.exampleAudioAsset, item.exampleEn, false) },
                                onPlaySlow = { onPlayAudio(item.exampleAudioAsset, item.exampleEn, true) },
                                normalLabelFa = "جمله",
                                normalLabelEn = "Sentence",
                            )
                        }
                        ProgressPillBar(progress = fraction, color = PetalColors.Teal)
                    }
                }
            }
        }
    }
}
