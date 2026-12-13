package app.zabanino.kids.ui.features.curriculum

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.core.theme.parseHexColor
import app.zabanino.kids.data.model.EducationalGameType
import app.zabanino.kids.data.model.UnitContent
import app.zabanino.kids.data.model.learningPackDisplayName
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipSpeechCard
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.ProgressPillBar
import app.zabanino.kids.ui.components.SecondaryPillButton
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.AppUiState

@Composable
fun CurriculumMapScreen(
    state: AppUiState,
    onOpenUnit: (String) -> Unit,
    onOpenCheckpoint: (String) -> Unit,
    onOpenStarters: () -> Unit,
    onOpenCutouts: () -> Unit,
) {
    val adaptive = currentAdaptiveInfo()
    val units = state.allUnits
    val activePackName = learningPackDisplayName(state.curriculum?.manifest?.referenceBook)
        ?: tr("مسیر یادگیری فعلی", "Current learning path")
    val checkpoints = state.curriculum?.checkpoints ?: emptyList()

    LazyVerticalGrid(
        columns = GridCells.Fixed(adaptive.gridColumns),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "map_intro", span = { GridItemSpan(maxLineSpan) }, contentType = "banner") {
            PipSpeechCard(
                emotion = PipEmotion.TEACHING,
                messageFa = "مجموعهٔ فعال: $activePackName. این نقشه فقط بخش‌های همین مسیر را نشان می‌دهد؛ برای عوض‌کردن مجموعه به خانه برگرد.",
                messageEn = "Current series: $activePackName. This roadmap shows only this learning path; return Home to choose another series.",
            )
        }

        // Welcome + Units 1..3
        val group1 = units.filter { it.unitNumber in 0..3 }
        items(items = group1, key = { it.id }, contentType = { "unit_card" }) { unit ->
            val locked = unit.unitNumber > state.settings.maxUnlockedUnitOrder
            UnitMapCard(
                unit = unit,
                progress = state.unitCompletionPercent(unit.id),
                isLockedByParent = locked,
                onClick = { if (!locked) onOpenUnit(unit.id) },
            )
        }

        checkpoints.firstOrNull { it.id == "checkpoint_01" }?.let { cp ->
            item(key = cp.id, span = { GridItemSpan(maxLineSpan) }, contentType = "checkpoint") {
                CheckpointBannerCard(
                    titleFa = cp.titleFa,
                    titleEn = cp.titleEn,
                    subtitleFa = "مرور و سنجش یونیت‌های ۱ تا ۳",
                    subtitleEn = "Review Units 1–3",
                    onClick = { onOpenCheckpoint(cp.id) },
                )
            }
        }

        // Units 4..6
        val group2 = units.filter { it.unitNumber in 4..6 }
        items(items = group2, key = { it.id }, contentType = { "unit_card" }) { unit ->
            val locked = unit.unitNumber > state.settings.maxUnlockedUnitOrder
            UnitMapCard(
                unit = unit,
                progress = state.unitCompletionPercent(unit.id),
                isLockedByParent = locked,
                onClick = { if (!locked) onOpenUnit(unit.id) },
            )
        }

        checkpoints.firstOrNull { it.id == "checkpoint_02" }?.let { cp ->
            item(key = cp.id, span = { GridItemSpan(maxLineSpan) }, contentType = "checkpoint") {
                CheckpointBannerCard(
                    titleFa = cp.titleFa,
                    titleEn = cp.titleEn,
                    subtitleFa = "مرور و سنجش یونیت‌های ۴ تا ۶",
                    subtitleEn = "Review Units 4–6",
                    onClick = { onOpenCheckpoint(cp.id) },
                )
            }
        }

        // Units 7..9
        val group3 = units.filter { it.unitNumber in 7..9 }
        items(items = group3, key = { it.id }, contentType = { "unit_card" }) { unit ->
            val locked = unit.unitNumber > state.settings.maxUnlockedUnitOrder
            UnitMapCard(
                unit = unit,
                progress = state.unitCompletionPercent(unit.id),
                isLockedByParent = locked,
                onClick = { if (!locked) onOpenUnit(unit.id) },
            )
        }

        checkpoints.firstOrNull { it.id == "checkpoint_03" }?.let { cp ->
            item(key = cp.id, span = { GridItemSpan(maxLineSpan) }, contentType = "checkpoint") {
                CheckpointBannerCard(
                    titleFa = cp.titleFa,
                    titleEn = cp.titleEn,
                    subtitleFa = "مرور و سنجش یونیت‌های ۷ تا ۹",
                    subtitleEn = "Review Units 7–9",
                    onClick = { onOpenCheckpoint(cp.id) },
                )
            }
        }

        // Final Exam Practice & Cutouts
        item(key = "starters_banner", span = { GridItemSpan(maxLineSpan) }, contentType = "special") {
            PetalCard(
                onClick = onOpenStarters,
                containerColor = PetalColors.BerryPinkLight.copy(alpha = 0.55f),
                borderColor = PetalColors.BerryPink.copy(alpha = 0.35f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.School, contentDescription = null, tint = PetalColors.BerryPink, modifier = Modifier.size(34.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("بخش ویژه: تمرین کمبریج Pre A1 Starters", "Special: Pre A1 Starters Practice"), style = MaterialTheme.typography.titleMedium)
                        Text(tr("شنیداری، خواندن و نوشتن، واژگان و آمادگی مکالمه (۵ سپر)", "Listening, Reading & Writing, Vocabulary & Speaking Prep"), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item(key = "cutouts_banner", span = { GridItemSpan(maxLineSpan) }, contentType = "special") {
            PetalCard(
                onClick = onOpenCutouts,
                containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.55f),
                borderColor = PetalColors.MeadowGreen.copy(alpha = 0.35f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = PetalColors.MeadowGreen, modifier = Modifier.size(34.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("کاردستی‌ها و برگه‌های چاپی A4", "Cutouts & A4 Printables"), style = MaterialTheme.typography.titleMedium)
                        Text(tr("فلش‌کارت، بازی تخته‌ای، کارت‌های تطبیق و تمرین نوشتن", "Flashcards, board game, matching cards & worksheets"), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitMapCard(
    unit: UnitContent,
    progress: Float,
    isLockedByParent: Boolean = false,
    onClick: () -> Unit,
) {
    val accent = if (isLockedByParent) PetalColors.TextSecondary else parseHexColor(unit.themeColorHex)
    val badgeLabel = if (unit.unitNumber == 0) tr("پیش‌یونیت", "Pre-Unit") else tr("یونیت ${unit.unitNumber}", "Unit ${unit.unitNumber}")
    PetalCard(
        onClick = if (isLockedByParent) null else onClick,
        borderColor = accent.copy(alpha = 0.35f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TagPill(text = badgeLabel, color = accent)
            Text(
                text = if (isLockedByParent) tr("🔒 والدین", "🔒 Parent") else "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = accent,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = tr(unit.titleFa, unit.titleEn),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        if (app.zabanino.kids.core.localization.LocalAppLanguage.current != app.zabanino.kids.core.localization.AppLanguage.EN) {
            EnglishText(
                text = unit.titleEn,
                style = MaterialTheme.typography.bodySmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = tr(
                "${unit.vocabulary.size} واژه • ${unit.lessons.size} درس • ${unit.exercises.size} تمرین",
                "${unit.vocabulary.size} words • ${unit.lessons.size} lessons • ${unit.exercises.size} exercises",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        ProgressPillBar(progress = progress, color = accent)
    }
}

@Composable
private fun CheckpointBannerCard(
    titleFa: String,
    titleEn: String,
    subtitleFa: String,
    subtitleEn: String,
    onClick: () -> Unit,
) {
    PetalCard(
        onClick = onClick,
        containerColor = PetalColors.SunnyGoldLight.copy(alpha = 0.65f),
        borderColor = PetalColors.SunnyGold.copy(alpha = 0.45f),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PetalColors.SunnyGold.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = Color(0xFFB45309))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(tr(titleFa, titleEn), style = MaterialTheme.typography.titleMedium)
                Text(tr(subtitleFa, subtitleEn), style = MaterialTheme.typography.bodySmall)
            }
            TagPill(text = tr("ارزیابی", "Check"), color = Color(0xFFB45309))
        }
    }
}

@Composable
fun UnitOverviewScreen(
    unit: UnitContent,
    state: AppUiState,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenExercises: () -> Unit,
    onOpenExtraPractice: () -> Unit,
    onOpenListeningStudio: () -> Unit,
    onOpenUnitGame: (EducationalGameType) -> Unit,
) {
    val accent = parseHexColor(unit.themeColorHex)

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr(unit.titleFa, unit.titleEn),
                subtitle = "${unit.titleEn} • ${learningPackDisplayName(state.curriculum?.manifest?.referenceBook) ?: "Big English 1"}",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "unit_intro") {
                PipSpeechCard(
                    emotion = PipEmotion.HAPPY,
                    messageFa = unit.subtitleFa,
                    messageEn = unit.subtitleEn.ifBlank { unit.titleEn },
                    englishSubtitle = unit.phonics.sounds,
                )
            }

            // Objectives Card
            item(key = "objectives") {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accent.copy(alpha = 0.3f),
                ) {
                    Text(
                        text = tr("اهداف یادگیری این بخش", "What You Will Learn"),
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                    )
                    Spacer(Modifier.height(8.dp))
                    val objectives = tr(
                        unit.objectives.joinToString("\n• ", prefix = "• ") { it.fa },
                        unit.objectives.joinToString("\n• ", prefix = "• ") { it.en },
                    )
                    Text(
                        text = objectives,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item(key = "book_alignment") {
                val alignment = unit.bookAlignment
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.TealLight.copy(alpha = 0.35f),
                    borderColor = PetalColors.Teal.copy(alpha = 0.3f),
                ) {
                    Text(
                        text = tr("هماهنگی این تمرین با کتاب", "Book companion alignment"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PetalColors.Teal,
                    )
                    Spacer(Modifier.height(6.dp))
                    val studentRef = alignment.studentBookPages.takeIf { it.isNotBlank() }
                        ?: tr("صفحه‌ها هنوز تطبیق نشده‌اند", "Page mapping is pending")
                    val workbookRef = alignment.workbookPages.takeIf { it.isNotBlank() }
                        ?: tr("صفحه‌های Workbook هنوز تطبیق نشده‌اند", "Workbook page mapping is pending")
                    Text(
                        text = tr("کتاب دانش‌آموز: $studentRef", "Student Book: $studentRef"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = tr("Workbook: $workbookRef", "Workbook: $workbookRef"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (alignment.alignedSections.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr("بخش‌های این تمرین مکمل:", "Companion sections:"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = tr(
                                alignment.alignedSections.joinToString(" • ") { it.fa },
                                alignment.alignedSections.joinToString(" • ") { it.en },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    val note = tr(alignment.noteFa, alignment.noteEn)
                    if (note.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Quick Unit Tools Row
            item(key = "tools") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PrimaryPillButton(
                            text = tr("واژگان (${unit.vocabulary.size})", "Words (${unit.vocabulary.size})"),
                            icon = Icons.Rounded.Style,
                            containerColor = accent,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenVocabulary,
                        )
                        PrimaryPillButton(
                            text = tr("تمرین‌ها (${unit.exercises.size})", "Exercises (${unit.exercises.size})"),
                            icon = Icons.Rounded.Quiz,
                            containerColor = PetalColors.Purple,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenExercises,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SecondaryPillButton(
                            text = tr("شنیدن و تلفظ", "Listen & Speak"),
                            icon = Icons.Rounded.GraphicEq,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenListeningStudio,
                        )
                        SecondaryPillButton(
                            text = tr("چالش بازی یونیت", "Unit Game"),
                            icon = Icons.Rounded.SportsEsports,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenUnitGame(EducationalGameType.UNIT_CHALLENGE) },
                        )
                    }
                    SecondaryPillButton(
                        text = tr("تمرین اضافه هوشمند (Extra Practice)", "Smart Extra Practice"),
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenExtraPractice,
                    )
                }
            }

            // Structured Lessons List
            item(key = "lessons_header") {
                Text(
                    text = tr("درس‌های این یونیت", "Unit Lessons"),
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            items(items = unit.lessons, key = { it.id }, contentType = { "lesson_row" }) { lesson ->
                val done = state.lessonProgress[lesson.id]?.completed == true
                val best = state.lessonProgress[lesson.id]?.bestScorePercent ?: 0
                PetalCard(
                    onClick = { onOpenLesson(lesson.id) },
                    borderColor = if (done) PetalColors.MeadowGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (done) PetalColors.MeadowGreenLight else accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = if (done) PetalColors.MeadowGreen else accent,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lesson.titleFa, lesson.titleEn),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            EnglishText(
                                text = lesson.titleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (done) {
                            TagPill(text = "$best%", color = PetalColors.MeadowGreen)
                        } else {
                            TagPill(text = tr("شروع", "Start"), color = accent)
                        }
                    }
                }
            }

            // CLIL / Culture / Values Preview Cards
            item(key = "connections") {
                PetalCard(containerColor = PetalColors.TealLight.copy(alpha = 0.45f), borderColor = PetalColors.Teal.copy(alpha = 0.3f)) {
                    Text(
                        text = tr("ارتباط علمی، فرهنگی و ارزشی این یونیت", "Content, Culture & Values"),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        color = PetalColors.Teal,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("• ${tr(unit.clil.titleFa, unit.clil.titleEn)}", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    Text("• ${tr(unit.culture.titleFa, unit.culture.titleEn)}", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    Text("• ${tr(unit.values.titleFa, unit.values.titleEn)}", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
