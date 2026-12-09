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
import androidx.compose.runtime.Composable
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
import app.zabanino.kids.data.model.LearningVerificationStatus
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipSpeechCard
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.ProgressPillBar
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.AppUiState
import app.zabanino.kids.ui.state.LearningSeriesCatalogUiState

private fun Int.toPersianDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")

@Composable
fun LearningSeriesLibraryScreen(
    catalogState: LearningSeriesCatalogUiState,
    appState: AppUiState,
    onBack: () -> Unit,
    onOpenAvailableLevel: (LearningBookLevel) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("learning_series_library"),
    ) {
        PetalTopBar(
            title = tr("مجموعه آموزشی", "Learning Library"),
            subtitle = tr("کتاب‌های قابل استفاده در زبانینو", "Learning series available in Zabanino"),
            onBack = onBack,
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
            catalogState.catalog?.series.isNullOrEmpty() -> {
                Text(
                    text = tr("هنوز مجموعه‌ای ثبت نشده است.", "No learning series are registered yet."),
                    modifier = Modifier.padding(24.dp),
                )
            }
            else -> {
                val series = catalogState.catalog!!.series
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("series_library_list"),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    series.forEach { entry ->
                        item(key = "series_header_${entry.seriesId}") {
                            SeriesHeader(entry)
                        }
                        items(
                            items = entry.levels.sortedBy { it.levelNumber },
                            key = { it.levelId },
                        ) { level ->
                            LevelCard(
                                level = level,
                                appState = appState,
                                onOpen = { onOpenAvailableLevel(level) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesHeader(series: LearningSeries) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = tr(series.titleFa, series.titleEn),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        EnglishText(
            text = "${series.editionTitle} · ${series.languageVariant}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (series.verificationStatus != LearningVerificationStatus.VERIFIED) {
            TagPill(
                text = tr("راستی‌آزمایی اطلاعات مجموعه در انتظار است", "Series metadata verification is pending"),
                color = PetalColors.WarmOrange,
            )
        }
        PipSpeechCard(
            emotion = PipEmotion.TEACHING,
            messageFa = "فعلاً فقط بسته آموزشی موجود در زبانینو باز است. سطح‌های دیگر تا آماده‌شدن محتوای مستقل و بررسی منبع و حقوق، قفل می‌مانند.",
            messageEn = "Only the existing Zabanino learning pack is available now. Other levels stay locked until original content and source and rights reviews are ready.",
        )
    }
}

@Composable
private fun LevelCard(
    level: LearningBookLevel,
    appState: AppUiState,
    onOpen: () -> Unit,
) {
    val available = level.packStatus == LearningPackStatus.CURRENT_APP_PACK
    val totalLessons = if (available) appState.allUnits.sumOf { it.lessons.size } else 0
    val completedLessons = if (available) {
        appState.allUnits.flatMap { it.lessons }.count { appState.lessonProgress[it.id]?.completed == true }
    } else {
        0
    }
    val progress = if (totalLessons > 0) completedLessons.toFloat() / totalLessons else 0f
    val accent = if (available) PetalColors.Teal else PetalColors.TextSecondary

    PetalCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("series_level_card"),
        onClick = if (available) onOpen else null,
        borderColor = accent.copy(alpha = 0.38f),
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
                    .background(accent.copy(alpha = 0.14f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = level.levelNumber.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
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
                    text = if (available) tr("بسته موجود در زبانینو", "Zabanino pack available")
                    else tr("هنوز در اپ پیاده‌سازی نشده", "Not implemented in the app yet"),
                    color = accent,
                )
                if (level.pageMappingStatus != LearningVerificationStatus.VERIFIED ||
                    level.sourceVerificationStatus != LearningVerificationStatus.VERIFIED ||
                    level.rightsReviewStatus != LearningVerificationStatus.VERIFIED
                ) {
                    Text(
                        text = tr(
                            "نقشه صفحه، منبع و حقوق این سطح هنوز مستقل تأیید نشده‌اند.",
                            "Page mapping, source, and rights for this level are not independently verified.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (available) {
                    Spacer(Modifier.height(3.dp))
                    ProgressPillBar(progress = progress, color = accent)
                    Text(
                        text = tr(
                            "$completedLessons از $totalLessons درس تکمیل شده",
                            "$completedLessons of $totalLessons lessons completed",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(3.dp))
                    PrimaryPillButton(
                        text = tr("ادامه یادگیری موجود", "Continue available learning"),
                        icon = Icons.Rounded.PlayArrow,
                        containerColor = accent,
                        modifier = Modifier.fillMaxWidth(),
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
