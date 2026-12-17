package app.zabanino.kids.ui.features.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.data.model.LearningBookLevel
import app.zabanino.kids.data.model.LearningPackStatus
import app.zabanino.kids.data.model.LearningSeries
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipSpeechCard
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.LearningSeriesCatalogUiState

private fun Int.toPersianDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")

@Composable
fun LearningSeriesLibraryScreen(
    catalogState: LearningSeriesCatalogUiState,
    activeManifestPath: String = "manifest.json",
    onBack: () -> Unit,
    onOpenAvailableLevel: (LearningBookLevel) -> Unit,
) {
    var selectedSeriesId by rememberSaveable { mutableStateOf<String?>(null) }
    val series = catalogState.catalog?.series.orEmpty()
    val selectedSeries = series.firstOrNull { it.seriesId == selectedSeriesId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("learning_series_library"),
    ) {
        PetalTopBar(
            title = selectedSeries?.let { tr(it.titleFa, it.titleEn) } ?: tr("انتخاب مجموعه", "Choose a Book Series"),
            subtitle = selectedSeries?.let {
                tr("در حال انتخاب سطح از این مجموعه", "Choose a level from this series")
            } ?: tr("اول مجموعه را انتخاب کن؛ سطح‌ها جداگانه نمایش داده می‌شوند", "Choose a series first; its levels will be shown separately"),
            onBack = {
                if (selectedSeriesId != null) selectedSeriesId = null else onBack()
            },
            trailing = if (selectedSeriesId != null) {
                {
                    TextButton(
                        onClick = { selectedSeriesId = null },
                        modifier = Modifier.testTag("change_learning_series"),
                    ) {
                        Text(tr("تغییر مجموعه", "Change series"), maxLines = 1)
                    }
                }
            } else {
                null
            },
        )

        when {
            catalogState.isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(tr("در حال بارگذاری فهرست...", "Loading the catalog..."))
                }
            }
            catalogState.error != null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = tr("فهرست مجموعه‌ها بارگذاری نشد", "The series catalog could not be loaded"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(catalogState.error, textAlign = TextAlign.Center)
                }
            }
            series.isEmpty() -> {
                Text(
                    text = tr("هنوز مجموعه‌ای ثبت نشده است.", "No learning series are registered yet."),
                    modifier = Modifier.padding(24.dp),
                )
            }
            selectedSeries == null -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("series_library_list"),
                    contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "series_picker_intro") {
                        PipSpeechCard(
                            emotion = PipEmotion.TEACHING,
                            messageFa = "نام روی جلد کتاب را نگاه کن: اگر نوشته Big English، کارت آبی را بزن؛ اگر نوشته New Big Fun، کارت صورتی را انتخاب کن. بعد فقط سطح‌های همان مجموعه را می‌بینی.",
                            messageEn = "Check the book cover: choose Big English for a Big English book, or New Big Fun for a New Big Fun book. The next screen will show only that series' levels.",
                        )
                    }
                    items(series, key = { it.seriesId }) { entry ->
                        SeriesChoiceCard(
                            series = entry,
                            activeLevelNumber = entry.levels.firstOrNull {
                                it.currentContentManifest == activeManifestPath
                            }?.levelNumber,
                            onChoose = { selectedSeriesId = entry.seriesId },
                        )
                    }
                    item(key = "series_picker_rights_note") {
                        Text(
                            text = tr(
                                "این‌ها بسته‌های تمرین مستقل زبانینو هستند؛ کتاب کامل یا بازسازی صفحه‌به‌صفحه نیستند. بررسی منبع، صفحه و حقوق هنوز در انتظار تأیید است.",
                                "These are independent Zabanino practice packs, not complete books or page-by-page copies. Source, page mapping, and rights checks are still pending.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
            }
            else -> {
                val accent = seriesAccent(selectedSeries.seriesId)
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("series_library_list"),
                    contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "active_series_banner") {
                        PetalCard(
                            modifier = Modifier.fillMaxWidth().testTag("active_series_banner"),
                            containerColor = accent.copy(alpha = 0.10f),
                            borderColor = accent.copy(alpha = 0.38f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(30.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr("مجموعهٔ انتخاب‌شده", "Selected series"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = tr(selectedSeries.titleFa, selectedSeries.titleEn),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent,
                                    )
                                }
                                TagPill(
                                    text = tr("${selectedSeries.levels.size.toPersianDigits()} سطح", "${selectedSeries.levels.size} levels"),
                                    color = accent,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tr(
                                    "فقط سطح‌های همین مجموعه نمایش داده می‌شوند.",
                                    "Only levels from this series are shown below.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(
                        items = selectedSeries.levels.sortedBy { it.levelNumber },
                        key = { it.levelId },
                    ) { level ->
                        LevelCard(
                            level = level,
                            accent = accent,
                            isCurrentlyLearning = level.currentContentManifest == activeManifestPath,
                            onOpen = { onOpenAvailableLevel(level) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesChoiceCard(
    series: LearningSeries,
    activeLevelNumber: Int?,
    onChoose: () -> Unit,
) {
    val accent = seriesAccent(series.seriesId)
    val availableCount = series.levels.count { it.packStatus == LearningPackStatus.CURRENT_APP_PACK }
    val isBigFun = series.seriesId == "newbigfun"

    PetalCard(
        modifier = Modifier.fillMaxWidth().testTag("series_choice_${series.seriesId}"),
        containerColor = accent.copy(alpha = 0.08f),
        borderColor = accent.copy(alpha = 0.45f),
        onClick = onChoose,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.size(58.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(30.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = tr(series.titleFa, series.titleEn),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                )
                EnglishText(
                    text = series.editionTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (isBigFun) {
                        tr("بسته‌های تمرین مستقل New Big Fun", "Independent New Big Fun practice packs")
                    } else {
                        tr("بسته‌های تمرین مستقل Big English", "Independent Big English practice packs")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPill(text = tr("${series.levels.size.toPersianDigits()} سطح", "${series.levels.size} levels"), color = accent)
                    TagPill(text = tr("${availableCount.toPersianDigits()} بسته در اپ", "$availableCount in-app packs"), color = accent)
                }
                if (activeLevelNumber != null) {
                    TagPill(
                        text = tr(
                            "مجموعهٔ فعلی • سطح ${activeLevelNumber.toPersianDigits()}",
                            "Currently learning • Level $activeLevelNumber",
                        ),
                        color = PetalColors.MeadowGreen,
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = tr("انتخاب مجموعه", "Choose series"),
                tint = accent,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

private fun seriesAccent(seriesId: String): Color = when (seriesId) {
    "newbigfun" -> PetalColors.BerryPink
    else -> PetalColors.SkyBlue
}

@Composable
private fun LevelCard(
    level: LearningBookLevel,
    accent: Color,
    isCurrentlyLearning: Boolean,
    onOpen: () -> Unit,
) {
    val available = level.packStatus == LearningPackStatus.CURRENT_APP_PACK
    val cardAccent = if (available) accent else PetalColors.TextSecondary

    PetalCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("series_level_${level.levelId}"),
        onClick = if (available) onOpen else null,
        borderColor = cardAccent.copy(alpha = 0.38f),
        containerColor = if (available) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(cardAccent.copy(alpha = 0.14f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = level.levelNumber.toPersianDigits(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = cardAccent,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = tr("سطح ${level.levelNumber.toPersianDigits()}", "Level ${level.levelNumber}"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                EnglishText(
                    text = level.titleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TagPill(
                    text = if (isCurrentlyLearning) tr("مجموعهٔ فعلی", "Currently learning")
                    else if (available) tr("بستهٔ تمرین موجود در زبانینو", "Practice pack in Zabanino")
                    else tr("هنوز در اپ پیاده‌سازی نشده", "Not implemented in the app yet"),
                    color = if (isCurrentlyLearning) PetalColors.MeadowGreen else cardAccent,
                )
                if (available) {
                    Spacer(Modifier.height(3.dp))
                    PrimaryPillButton(
                        text = tr("ورود به این مجموعه", "Open this series level"),
                        icon = Icons.Rounded.PlayArrow,
                        containerColor = accent,
                        modifier = Modifier.fillMaxWidth().testTag("series_open_${level.levelId}"),
                        onClick = onOpen,
                    )
                } else {
                    Text(
                        text = tr(
                            "محتوای این سطح هنوز در برنامه نیست؛ شماره صفحه یا درس برای آن حدس زده نشده است.",
                            "This level has no in-app lessons yet; page numbers and lesson details have not been guessed.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!available) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = tr("در دسترس نیست", "Unavailable"),
                    tint = Color.Gray,
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = accent,
                )
            }
        }
    }
}
