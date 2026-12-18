package app.zabanino.kids.ui.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.core.theme.parseHexColor
import app.zabanino.kids.data.model.learningPackDisplayName
import app.zabanino.kids.ui.components.ChildAvatarCircle
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipMascot
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.ProgressPillBar
import app.zabanino.kids.ui.components.StarCounterChip
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.AppUiState

private data class HomeQuickTile(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit,
)

@Composable
fun HomeDashboardScreen(
    state: AppUiState,
    onOpenUnit: (String) -> Unit,
    onOpenCurriculum: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenListeningStudio: () -> Unit,
    onOpenStarters: () -> Unit,
    onOpenCutouts: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCheckpoint: (String) -> Unit,
    onOpenProfiles: () -> Unit = {},
    onOpenSeriesLibrary: () -> Unit = {},
) {
    val adaptive = currentAdaptiveInfo()
    val profile = state.activeProfile
    val units = state.unlockedUnits
    val nextUnit = units.firstOrNull { state.unitCompletionPercent(it.id) < 1f } ?: units.firstOrNull()
    val dueCount = state.dueVocabItems().size
    val activePackName = learningPackDisplayName(state.curriculum?.manifest?.referenceBook)
        ?: tr("مسیر یادگیری فعلی", "Current learning path")

    val quickTiles = listOf(
        HomeQuickTile(
            id = "map",
            titleFa = "نقشه کل کتاب",
            titleEn = "Curriculum Map",
            subtitleFa = "۱۰ بخش + ۳ ارزیابی",
            subtitleEn = "10 Units + 3 Checkpoints",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            color = PetalColors.SkyBlue,
            onClick = onOpenCurriculum,
        ),
        HomeQuickTile(
            id = "games",
            titleFa = "شهر بازی انگلیسی",
            titleEn = "10 Fun Games",
            subtitleFa = "۱۰ بازی واقعی و آموزشی",
            subtitleEn = "Play & learn words",
            icon = Icons.Rounded.SportsEsports,
            color = PetalColors.Purple,
            onClick = onOpenGames,
        ),
        HomeQuickTile(
            id = "review",
            titleFa = "مرکز مرور هوشمند",
            titleEn = "Smart Review",
            subtitleFa = "$dueCount واژه آماده مرور",
            subtitleEn = "$dueCount words due",
            icon = Icons.Rounded.AutoAwesome,
            color = PetalColors.Teal,
            onClick = onOpenReview,
        ),
        HomeQuickTile(
            id = "studio",
            titleFa = "استودیو شنیدن و گفتن",
            titleEn = "Listen & Speak",
            subtitleFa = "تلفظ آفلاین و تکرار",
            subtitleEn = "Offline audio practice",
            icon = Icons.Rounded.GraphicEq,
            color = PetalColors.WarmOrange,
            onClick = onOpenListeningStudio,
        ),
        HomeQuickTile(
            id = "starters",
            titleFa = "تمرین کمبریج استارترز",
            titleEn = "Pre A1 Starters",
            subtitleFa = "آزمون ۵ سپر تمرینی",
            subtitleEn = "5-Shield Practice Paper",
            icon = Icons.Rounded.School,
            color = PetalColors.BerryPink,
            onClick = onOpenStarters,
        ),
        HomeQuickTile(
            id = "cutouts",
            titleFa = "کاردستی و برگه چاپی A4",
            titleEn = "Cutouts & PDFs",
            subtitleFa = "۷ بسته کارت و بازی چاپی",
            subtitleEn = "7 printable A4 packs",
            icon = Icons.Rounded.ContentCut,
            color = PetalColors.MeadowGreen,
            onClick = onOpenCutouts,
        ),
        HomeQuickTile(
            id = "checkpoints",
            titleFa = "ایستگاه‌های ارزیابی",
            titleEn = "Checkpoints 1–3",
            subtitleFa = "مرور هر سه یونیت",
            subtitleEn = "Review every 3 units",
            icon = Icons.Rounded.FactCheck,
            color = Color(0xFF2563EB),
            onClick = { onOpenCheckpoint("checkpoint_01") },
        ),
        HomeQuickTile(
            id = "progress",
            titleFa = "پیشرفت و مدال‌ها",
            titleEn = "Progress & Badges",
            subtitleFa = "${state.achievements.size} مدال باز شده",
            subtitleEn = "${state.achievements.size} badges earned",
            icon = Icons.Rounded.EmojiEvents,
            color = PetalColors.SunnyGold,
            onClick = onOpenProgress,
        ),
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(adaptive.cardGridColumns),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(
            start = adaptive.horizontalPadding,
            top = adaptive.horizontalPadding,
            end = adaptive.horizontalPadding,
            bottom = adaptive.horizontalPadding + 28.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header row with profile + stars + settings (weight-safe on 320dp/360dp narrow phones!)
        item(key = "header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenProfiles)
                        .testTag("home_profile_switcher")
                        .padding(vertical = 2.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ChildAvatarCircle(
                        avatarId = profile?.avatarId ?: 0,
                        name = profile?.nickname ?: "",
                        sizeDp = 48,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("سلام ${profile?.nickname ?: "دوست خوبم"}!", "Hi ${profile?.nickname ?: "Friend"}!"),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = tr("مدیریت پروفایل‌ها", "Manage Profiles"),
                                tint = PetalColors.Teal,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (state.profiles.size > 1) {
                                    tr(
                                        "تغییر پروفایل (${state.profiles.size})",
                                        "Switch profile (${state.profiles.size})",
                                    )
                                } else {
                                    tr("پروفایل‌ها • آماده یادگیری هستی؟", "Profiles • Ready to learn?")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StarCounterChip(stars = profile?.totalStars ?: 0)
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = tr("تنظیمات", "Settings"),
                        )
                    }
                }
            }
        }

        // Keep book selection prominent, outside the two-column quick-action grid.
        item(key = "active_series_selector", span = { GridItemSpan(maxLineSpan) }, contentType = "series_selector") {
            PetalCard(
                modifier = Modifier.fillMaxWidth().testTag("home_active_series_selector"),
                onClick = onOpenSeriesLibrary,
                borderColor = PetalColors.SkyBlue.copy(alpha = 0.42f),
                containerColor = PetalColors.SkyBlueLight.copy(alpha = 0.34f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(PetalColors.SkyBlue.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = PetalColors.SkyBlue)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr("مجموعهٔ فعال", "Active book series"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = activePackName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TagPill(text = tr("تغییر", "Change"), color = PetalColors.SkyBlue)
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = PetalColors.SkyBlue)
                }
            }
        }

        // Hero Continue Learning Card with Pip Mascot
        if (nextUnit != null) {
            item(key = "hero", span = { GridItemSpan(maxLineSpan) }, contentType = "hero") {
                val unitColor = parseHexColor(nextUnit.themeColorHex)
                val unitProgress = state.unitCompletionPercent(nextUnit.id)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    unitColor.copy(alpha = 0.16f),
                                    PetalColors.PurpleLight.copy(alpha = 0.45f),
                                ),
                            ),
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TagPill(
                                text = tr("مجموعهٔ فعلی: $activePackName", "Current series: $activePackName"),
                                color = if (activePackName.startsWith("New Big Fun")) PetalColors.BerryPink else PetalColors.SkyBlue,
                            )
                            TagPill(
                                text = tr("ادامه یادگیری", "Continue Learning"),
                                color = unitColor,
                            )
                            Text(
                                text = tr(nextUnit.titleFa, nextUnit.titleEn),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            val isEn = app.zabanino.kids.core.localization.LocalAppLanguage.current == app.zabanino.kids.core.localization.AppLanguage.EN
                            if (isEn) {
                                Text(
                                    text = nextUnit.subtitleEn.ifBlank { "Explore words, stories & games!" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = unitColor,
                                )
                            } else {
                                EnglishText(
                                    text = nextUnit.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = unitColor,
                                )
                            }
                            ProgressPillBar(progress = unitProgress, color = unitColor)
                            PrimaryPillButton(
                                text = tr("ورود به این بخش", "Open This Unit"),
                                icon = Icons.Rounded.PlayArrow,
                                containerColor = unitColor,
                                onClick = { onOpenUnit(nextUnit.id) },
                            )
                        }
                        PipMascot(emotion = PipEmotion.EXCITED, size = 86.dp)
                    }
                }
            }
        }

        // Daily Stats Strip
        item(key = "stats", span = { GridItemSpan(maxLineSpan) }, contentType = "stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PetalCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.totalMasteredWords().toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PetalColors.Teal,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr("واژه مسلط", "Mastered"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                PetalCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.totalCompletedLessons().toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PetalColors.Purple,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr("درس کامل", "Lessons"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                PetalCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${state.settings.dailyGoalMinutes}m",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PetalColors.WarmOrange,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr("هدف روزانه", "Daily Goal"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Section title
        item(key = "quick_title", span = { GridItemSpan(maxLineSpan) }, contentType = "section_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = tr("بخش‌های یادگیری و بازی", "Explore Learning & Games"),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }

        // Quick access tiles
        items(
            items = quickTiles,
            key = { it.id },
            contentType = { "quick_tile" },
        ) { tile ->
            PetalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(adaptive.cardAspectRatio)
                    .testTag("home_quick_tile_${tile.id}"),
                onClick = tile.onClick,
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = tile.color.copy(alpha = 0.25f),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tile.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = null,
                        tint = tile.color,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr(tile.titleFa, tile.titleEn),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tr(tile.subtitleFa, tile.subtitleEn),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
