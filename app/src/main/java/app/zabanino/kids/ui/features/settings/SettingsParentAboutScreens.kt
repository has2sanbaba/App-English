package app.zabanino.kids.ui.features.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.zabanino.kids.BuildConfig
import app.zabanino.kids.core.localization.AppLanguage
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.security.ParentGateCrypto
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.data.database.LearnerProfileEntity
import app.zabanino.kids.data.settings.ThemeMode
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.ui.components.ChildAvatarCircle
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipMascot
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.ProgressPillBar
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.state.AppUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSetLanguage: (UiLanguage) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetReduceMotion: (Boolean) -> Unit,
    onSetTextScale: (Float) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onResetProgress: () -> Unit,
    onOpenProfiles: () -> Unit = {},
    onOpenParentArea: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenAppUpdate: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val s = state.settings
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("تنظیمات زبانینو", "Zabanino Settings"),
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Learner profile management card: switch, add, and delete isolated profiles.
            item {
                val activeProf = state.activeProfile
                PetalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_profiles_card"),
                    containerColor = PetalColors.SkyBlueLight.copy(alpha = 0.52f),
                    borderColor = PetalColors.SkyBlue.copy(alpha = 0.4f),
                    onClick = onOpenProfiles,
                ) {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ChildAvatarCircle(
                                avatarId = activeProf?.avatarId ?: 0,
                                name = activeProf?.nickname ?: "",
                                sizeDp = 46,
                            )
                            Text(
                                text = tr("مدیریت پروفایل‌های زبان‌آموزان", "Learner Profiles"),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            TagPill(
                                text = tr("${state.profiles.size} پروفایل", "${state.profiles.size}"),
                                color = PetalColors.SkyBlue,
                            )
                        }
                        Text(
                            text = tr(
                                "پروفایل فعال: ${activeProf?.nickname ?: "—"} • ساخت، انتخاب یا حذف پروفایل‌های کاملاً مجزا",
                                "Active: ${activeProf?.nickname ?: "—"} • Add, switch or remove isolated profiles",
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Language & Theme
            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("زبان محیط برنامه", "App Interface Language"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = s.language == UiLanguage.PERSIAN,
                            onClick = { onSetLanguage(UiLanguage.PERSIAN) },
                            label = { Text("فارسی") },
                        )
                        FilterChip(
                            selected = s.language == UiLanguage.ENGLISH,
                            onClick = { onSetLanguage(UiLanguage.ENGLISH) },
                            label = { EnglishText("English", maxLines = 1) },
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(tr("پوسته نمایشی", "Display Theme"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            ThemeMode.LIGHT to tr("روشن", "Light"),
                            ThemeMode.DARK to tr("تاریک", "Dark"),
                            ThemeMode.SYSTEM to tr("خودکار", "System"),
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = s.themeMode == mode,
                                onClick = { onSetTheme(mode) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }

            // Audio & Accessibility
            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("صدا و دسترس‌پذیری", "Audio & Accessibility"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = tr("جلوه‌های صوتی و تشویق", "Sound Effects & Celebrations"),
                        checked = s.soundEffectsEnabled,
                        onCheckedChange = onSetSound,
                    )
                    SettingSwitchRow(
                        title = tr("کاهش انیمیشن‌ها (مناسب حساسیت حرکت)", "Reduce Motion & Animations"),
                        checked = s.reduceMotion,
                        onCheckedChange = onSetReduceMotion,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "اندازه متن: ${(s.textScaleMultiplier * 100).toInt()}٪",
                            "Text Size: ${(s.textScaleMultiplier * 100).toInt()}%",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Slider(
                        value = s.textScaleMultiplier,
                        onValueChange = onSetTextScale,
                        valueRange = 0.85f..1.35f,
                        steps = 4,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(
                            "هدف مطالعه روزانه: ${s.dailyGoalMinutes} دقیقه",
                            "Daily Study Goal: ${s.dailyGoalMinutes} min",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Slider(
                        value = s.dailyGoalMinutes.toFloat(),
                        onValueChange = { onSetDailyGoal(it.toInt()) },
                        valueRange = 5f..45f,
                        steps = 7,
                    )
                }
            }

            // Specialized Parental Control Center
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.TealLight.copy(alpha = 0.45f),
                    borderColor = PetalColors.Teal.copy(alpha = 0.35f),
                    onClick = onOpenParentArea,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = PetalColors.Teal,
                            modifier = Modifier.size(30.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("پنل تخصصی کنترل والدین", "Specialized Parental Controls"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                tr(
                                    "تحلیل یادگیری، محدودیت زمان، ساعات استراحت، قفل بازی و رمز ۴ رقمی والدین",
                                    "Learning analytics, screen-time limits, quiet hours, game lock & 4-digit Parent PIN",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (s.hasParentPin) {
                            TagPill(text = tr("قفل PIN", "PIN On"), color = PetalColors.Teal)
                        }
                    }
                }
            }

            // Parent-triggered release version check
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.PurpleLight.copy(alpha = 0.42f),
                    borderColor = PetalColors.Purple.copy(alpha = 0.3f),
                    onClick = onOpenAppUpdate,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = PetalColors.Purple,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("بررسی نسخه زبانینو", "Check for Updates"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                tr(
                                    "نسخه فعلی ${BuildConfig.VERSION_NAME} • بررسی نسخه و مشاهده در صفحه رسمی GitHub",
                                    "Installed v${BuildConfig.VERSION_NAME} • Check the official GitHub release page",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Private Feedback
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.48f),
                    borderColor = PetalColors.MeadowGreen.copy(alpha = 0.3f),
                    onClick = onOpenFeedback,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Feedback,
                            contentDescription = null,
                            tint = PetalColors.MeadowGreen,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("گزارش خطا و پیشنهاد خصوصی", "Private Bug Report & Suggestions"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                tr(
                                    "ارسال کاملاً محرمانه به توسعه‌دهنده (بدون نمایش عمومی)",
                                    "Send feedback privately to the developer (never publicly visible)",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        val queued = state.feedbackReports.size
                        if (queued > 0) {
                            TagPill(text = "$queued", color = PetalColors.MeadowGreen)
                        }
                    }
                }
            }

            // About Zabanino
            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenAbout,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = PetalColors.Teal)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("درباره زبانینو و حریم خصوصی", "About Zabanino & Privacy"),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                tr(
                                    "ساخته شده توسط سید مهراد و مرصاد حسینی • نسخه ${BuildConfig.VERSION_NAME}",
                                    "Created by Seyed Mehrad & Mersad Hosseini • v${BuildConfig.VERSION_NAME}",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Reset progress
            item {
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Text(
                        text = tr("بازنشانی پیشرفت پروفایل فعال", "Reset Active Profile Progress"),
                        color = PetalColors.Coral,
                    )
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(tr("بازنشانی پیشرفت؟", "Reset Progress?")) },
            text = {
                Text(
                    tr(
                        "همه ستاره‌ها، مدال‌ها و سابقه مرور این پروفایل پاک می‌شود و از نو شروع می‌شود.",
                        "All stars, badges, and word mastery records for this profile will be cleared.",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                ) {
                    Text(tr("بله، بازنشانی شود", "Yes, Reset"), color = PetalColors.Coral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(tr("انصراف", "Cancel"))
                }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/**
 * Four-tab parent center. First use creates a private PIN; every later entry requires it.
 * Tabs can be changed either with the tab strip or by swiping horizontally.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ParentAreaScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onCreateProfile: (name: String, avatarId: Int, createdByParent: Boolean, switchImmediately: Boolean) -> Unit,
    onUpdateProfile: (profileId: Long, name: String, avatarId: Int) -> Unit = { _, _, _ -> },
    onSwitchProfile: (Long) -> Unit,
    onDeleteProfile: (LearnerProfileEntity) -> Unit,
    onResetProfileProgress: (Long) -> Unit = {},
    onSetParentPin: (String, String) -> Unit,
    onClearParentPin: () -> Unit,
    onSetDailyTimeLimit: (Int) -> Unit,
    onSetQuietHours: (enabled: Boolean, startHour: Int, endHour: Int) -> Unit,
    onSetLockGamesUntilLesson: (Boolean) -> Unit,
    onSetMaxUnlockedUnitOrder: (Int) -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenAppUpdate: () -> Unit,
    initialUnlocked: Boolean = false,
    initialTab: Int = 0,
) {
    val settings = state.settings
    var unlocked by remember { mutableStateOf(initialUnlocked) }
    val pagerState = rememberPagerState(
        initialPage = initialTab.coerceIn(0, 3),
        pageCount = { 4 },
    )
    val scope = rememberCoroutineScope()
    val tabs = listOf(
        Triple(0, tr("تحلیل یادگیری", "Analytics"), Icons.Rounded.Analytics),
        Triple(1, tr("زمان و محدودیت", "Controls"), Icons.Rounded.Tune),
        Triple(2, tr("پروفایل‌ها", "Profiles"), Icons.Rounded.People),
        Triple(3, tr("امنیت و رمز", "Security"), Icons.Rounded.Security),
    )

    BackHandler(enabled = unlocked) {
        unlocked = false
        onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("پنل تخصصی والدین", "Parental Control Center"),
            onBack = {
                unlocked = false
                onBack()
            },
        )

        if (!unlocked) {
            ParentNonMathGateContent(
                hasPin = settings.hasParentPin,
                pinSalt = settings.parentPinSalt,
                pinHash = settings.parentPinHash,
                recoveryAnswerSalt = settings.parentRecoveryAnswerSalt,
                recoveryAnswerHash = settings.parentRecoveryAnswerHash,
                onUnlocked = { unlocked = true },
                onSetPin = onSetParentPin,
                onClearPinAfterRecovery = onClearParentPin,
            )
        } else {
            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = 12.dp,
            ) {
                tabs.forEach { (idx, label, icon) ->
                    Tab(
                        selected = pagerState.currentPage == idx,
                        onClick = { scope.launch { pagerState.animateScrollToPage(idx) } },
                        text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().testTag("parent_tabs_pager"),
            ) { page ->
                when (page) {
                    0 -> ParentAnalyticsTab(state = state)
                    1 -> ParentControlsTab(
                        state = state,
                        onSetDailyTimeLimit = onSetDailyTimeLimit,
                        onSetQuietHours = onSetQuietHours,
                        onSetLockGamesUntilLesson = onSetLockGamesUntilLesson,
                        onSetMaxUnlockedUnitOrder = onSetMaxUnlockedUnitOrder,
                    )
                    2 -> ParentProfilesTab(
                        state = state,
                        onCreateProfile = onCreateProfile,
                        onUpdateProfile = onUpdateProfile,
                        onSwitchProfile = onSwitchProfile,
                        onDeleteProfile = onDeleteProfile,
                        onResetProfileProgress = onResetProfileProgress,
                    )
                    else -> ParentSecurityTab(
                        hasPin = settings.hasParentPin,
                        onSetParentPin = onSetParentPin,
                        onClearParentPin = onClearParentPin,
                        onOpenFeedback = onOpenFeedback,
                        onOpenAppUpdate = onOpenAppUpdate,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentNonMathGateContent(
    hasPin: Boolean,
    pinSalt: String,
    pinHash: String,
    recoveryAnswerSalt: String,
    recoveryAnswerHash: String,
    onUnlocked: () -> Unit,
    onSetPin: (String, String) -> Unit,
    onClearPinAfterRecovery: () -> Unit,
) {
    var enteredPin by remember { mutableStateOf("") }
    var setupPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var setupError by remember { mutableStateOf<String?>(null) }
    var recoveryMode by remember { mutableStateOf(false) }
    var setupRecoveryAnswer by remember { mutableStateOf("") }
    var recoveryAnswerInput by remember { mutableStateOf("") }
    var recoveryAnswerError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PetalColors.TealLight.copy(alpha = 0.4f),
                borderColor = PetalColors.Teal.copy(alpha = 0.35f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = PetalColors.Teal, modifier = Modifier.size(32.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr("ورود امن والدین", "Secure Parent Access"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            when {
                                !hasPin -> tr(
                                    "یک رمز ۴ رقمی و پاسخ پرسش امنیتی را برای بازیابی تنظیم کنید.",
                                    "Create a 4-digit PIN and a security-answer recovery phrase.",
                                )
                                recoveryMode -> tr(
                                    "پاسخ پرسش امنیتی را وارد کنید تا قفل PIN پاک شود.",
                                    "Answer your security question to clear the forgotten PIN.",
                                )
                                else -> tr(
                                    "رمز ۴ رقمی والدین را وارد کنید تا تنظیمات کودک محفوظ بماند.",
                                    "Enter your 4-digit Parent PIN to access parental controls.",
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (!hasPin) {
            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = setupPin,
                        onValueChange = { value ->
                            val digits = ParentGateCrypto.normalizeDigits(value).filter(Char::isDigit).take(4)
                            setupPin = digits
                            setupError = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("parent_pin_setup_input"),
                        singleLine = true,
                        label = { Text(tr("رمز جدید ۴ رقمی", "New 4-digit PIN")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { value ->
                            val digits = ParentGateCrypto.normalizeDigits(value).filter(Char::isDigit).take(4)
                            confirmPin = digits
                            setupError = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("parent_pin_confirm_input"),
                        singleLine = true,
                        label = { Text(tr("تکرار رمز", "Confirm PIN")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = setupRecoveryAnswer,
                        onValueChange = { value ->
                            setupRecoveryAnswer = value.take(80)
                            setupError = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("parent_setup_recovery_answer_input"),
                        singleLine = true,
                        label = { Text(tr("پاسخ پرسش امنیتی: خودروی مورد علاقه", "Security answer: favorite car")) },
                        shape = RoundedCornerShape(16.dp),
                    )
                    setupError?.let { message ->
                        Spacer(Modifier.height(8.dp))
                        Text(message, color = PetalColors.Coral, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(12.dp))
                    val pinLengthError = tr("رمز باید ۴ رقم باشد.", "PIN must contain 4 digits.")
                    val recoveryAnswerErrorText = tr("پاسخ بازیابی را حداقل با ۲ نویسه وارد کنید.", "Enter a recovery answer with at least 2 characters.")
                    val pinMismatchError = tr("دو رمز یکسان نیستند.", "The two PIN entries do not match.")
                    PrimaryPillButton(
                        text = tr("ذخیره رمز و ورود", "Save PIN & Continue"),
                        icon = Icons.Rounded.VerifiedUser,
                        enabled = setupPin.length == 4 && confirmPin.length == 4 && setupRecoveryAnswer.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth().testTag("parent_pin_setup_submit"),
                        onClick = {
                            when {
                                setupPin.length != 4 -> setupError = pinLengthError
                                setupRecoveryAnswer.trim().length < 2 -> setupError = recoveryAnswerErrorText
                                setupPin != confirmPin -> {
                                    setupError = pinMismatchError
                                    confirmPin = ""
                                }
                                else -> {
                                    onSetPin(setupPin, setupRecoveryAnswer)
                                    onUnlocked()
                                }
                            }
                        },
                    )
                }
            }
        } else if (!recoveryMode) {
            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(4) { index ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (index < enteredPin.length) PetalColors.Teal else Color.Transparent)
                                        .border(2.dp, if (pinError) PetalColors.Coral else PetalColors.Teal, CircleShape),
                                )
                            }
                        }
                    }
                    if (pinError) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr("رمز واردشده صحیح نیست. دوباره تلاش کنید.", "Incorrect PIN. Please try again."),
                            style = MaterialTheme.typography.bodySmall,
                            color = PetalColors.Coral,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "⌫"))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { row ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    row.forEach { key ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(54.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                                .clickable {
                                                    pinError = false
                                                    when (key) {
                                                        "C" -> enteredPin = ""
                                                        "⌫" -> enteredPin = enteredPin.dropLast(1)
                                                        else -> if (enteredPin.length < 4) {
                                                            enteredPin += key
                                                            if (enteredPin.length == 4) {
                                                                if (ParentGateCrypto.verifyPin(enteredPin, pinSalt, pinHash)) {
                                                                    onUnlocked()
                                                                } else {
                                                                    pinError = true
                                                                    enteredPin = ""
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (key == "⌫") {
                                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = tr("حذف رقم", "Delete digit"))
                                            } else {
                                                Text(key, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (recoveryAnswerHash.isNotBlank() && recoveryAnswerSalt.isNotBlank()) {
                        TextButton(onClick = { recoveryMode = true }) {
                            Text(tr("رمز را فراموش کرده‌اید؟ پرسش امنیتی", "Forgot PIN? Use security question"))
                        }
                    } else {
                        Text(
                            tr("برای این PIN قدیمی پرسش بازیابی ثبت نشده است. پس از ورود با PIN، در بخش امنیت پاسخ را ثبت کنید.", "This older PIN has no recovery answer. Sign in with the PIN and add one in Security settings."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        tr("خودروی مورد علاقه‌تان چیست؟", "What is your favorite car?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = recoveryAnswerInput,
                        onValueChange = { value ->
                            recoveryAnswerInput = value.take(80)
                            recoveryAnswerError = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("parent_recovery_answer_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        shape = RoundedCornerShape(16.dp),
                    )
                    if (recoveryAnswerError) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr("پاسخ درست نیست. دوباره تلاش کنید.", "That answer did not match. Try again."),
                            color = PetalColors.Coral,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    PrimaryPillButton(
                        text = tr("تأیید پاسخ و پاک‌کردن PIN", "Verify Answer & Clear PIN"),
                        icon = Icons.Rounded.VerifiedUser,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (ParentGateCrypto.verifyRecoveryAnswer(recoveryAnswerInput, recoveryAnswerSalt, recoveryAnswerHash)) {
                                onClearPinAfterRecovery()
                                onUnlocked()
                            } else {
                                recoveryAnswerError = true
                            }
                        },
                    )
                    TextButton(onClick = { recoveryMode = false; recoveryAnswerInput = "" }) {
                        Text(tr("بازگشت به ورود با رمز", "Back to PIN entry"))
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentAnalyticsTab(state: AppUiState) {
    val active = state.activeProfile
    val weakWords = remember(state.wordProgress, state.curriculum) { state.weakVocabItems().take(8) }
    val isEn = LocalAppLanguage.current == AppLanguage.EN

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PetalColors.TealLight.copy(alpha = 0.35f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChildAvatarCircle(
                        avatarId = active?.avatarId ?: 0,
                        name = active?.nickname ?: "",
                        sizeDp = 52,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(
                                "گزارش یادگیری ${active?.nickname ?: "کودک"}",
                                "Learning Summary — ${active?.nickname ?: "Learner"}",
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = tr(
                                "⭐ ${active?.totalStars ?: 0} ستاره • 🔥 ${active?.streakDays ?: 1} روز پیاپی • ✅ ${state.totalCompletedLessons()} درس • 📚 ${state.totalMasteredWords()} واژه مسلط",
                                "⭐ ${active?.totalStars ?: 0} stars • 🔥 ${active?.streakDays ?: 1}d streak • ✅ ${state.totalCompletedLessons()} lessons • 📚 ${state.totalMasteredWords()} mastered",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        // Weak words spotlight for parents
        item {
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (weakWords.isNotEmpty()) PetalColors.CoralLight.copy(alpha = 0.35f) else PetalColors.MeadowGreenLight.copy(alpha = 0.4f),
            ) {
                Text(
                    text = tr("واژه‌های نیازمند تمرین بیشتر در خانه", "Words Needing Extra Home Practice"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                if (weakWords.isEmpty()) {
                    Text(
                        tr(
                            "عالی! فعلاً واژه‌ای با خطای پرتکرار ثبت نشده است. با انجام تمرین‌ها، گزارش دقیق نقاط ضعف این‌جا نمایش داده می‌شود.",
                            "Great news! No tricky words logged yet. As your child completes exercises, any words needing extra review appear right here.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    weakWords.forEach { (vocab, prog) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishText(
                                    text = vocab.wordEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (!isEn) {
                                    Text(
                                        text = vocab.meaningFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            TagPill(
                                text = tr("${prog.wrongCount} خطا", "${prog.wrongCount} misses"),
                                color = PetalColors.Coral,
                            )
                        }
                    }
                }
            }
        }

        // Unit-by-unit completion breakdown
        item {
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    tr("پیشرفت به تفکیک هر ۱۰ یونیت کتاب", "Progress Across All 10 Curriculum Units"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                state.allUnits.forEach { unit ->
                    val pct = state.unitCompletionPercent(unit.id)
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = tr("${unit.unitNumber}. ${unit.titleFa}", "${unit.unitNumber}. ${unit.titleEn}"),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${(pct * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = PetalColors.Teal,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        ProgressPillBar(progress = pct, color = PetalColors.Teal)
                    }
                }
            }
        }

        item {
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PetalColors.SunnyGoldLight.copy(alpha = 0.45f),
            ) {
                Text(tr("توصیه آموزشی برای والدین", "Parent Home-Study Tip"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(
                        "روزانه ۱۵ تا ۲۰ دقیقه تمرین منظم بسیار مؤثرتر از جلسات طولانی است. پس از هر ۳ یونیت، ایستگاه ارزیابی را همراه کودک انجام دهید و برگه‌های کاردستی A4 را چاپ کنید تا یادگیری از صفحه نمایش به دنیای واقعی منتقل شود.",
                        "Short 15–20 minute daily sessions build stronger memory than long marathons. Try a Checkpoint review every 3 units and print the A4 cutouts for screen-free speaking practice!",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParentControlsTab(
    state: AppUiState,
    onSetDailyTimeLimit: (Int) -> Unit,
    onSetQuietHours: (enabled: Boolean, startHour: Int, endHour: Int) -> Unit,
    onSetLockGamesUntilLesson: (Boolean) -> Unit,
    onSetMaxUnlockedUnitOrder: (Int) -> Unit,
) {
    val s = state.settings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Daily Screen-Time Cap
        item {
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    tr("سقف زمان استفاده روزانه (Screen-Time Limit)", "Daily Screen-Time Limit"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(
                        "پس از رسیدن به سقف انتخابی، زبانینو به‌آرامی زمان استراحت چشم‌ها را یادآوری می‌کند.",
                        "When reached, Zabanino displays a gentle rest-your-eyes reminder.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0, 15, 20, 30, 45, 60).forEach { mins ->
                        FilterChip(
                            selected = s.dailyTimeLimitMinutes == mins,
                            onClick = { onSetDailyTimeLimit(mins) },
                            label = {
                                Text(
                                    if (mins == 0) tr("نامحدود", "No limit")
                                    else tr("$mins دقیقه", "${mins}m"),
                                )
                            },
                        )
                    }
                }
            }
        }

        // Study-first Game Lock
        item {
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                SettingSwitchRow(
                    title = tr("قفل شهر بازی تا اتمام درس روزانه", "Unlock Games Only After Daily Lesson"),
                    subtitle = tr(
                        "کودک ابتدا باید یک درس یا تمرین روزانه انجام دهد تا ۱۰ بازی آموزشی باز شوند.",
                        "Child completes at least 1 lesson or quiz today before accessing the 10 educational games.",
                    ),
                    checked = s.lockGamesUntilDailyLesson,
                    onCheckedChange = onSetLockGamesUntilLesson,
                )
            }
        }

        // Bedtime Quiet Hours
        item {
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                SettingSwitchRow(
                    title = tr("ساعات آرامش و خواب شبانه", "Bedtime Quiet Hours"),
                    subtitle = tr(
                        "بازه فعلی: ساعت ${s.quietHoursStartHour}:00 شب تا ${s.quietHoursEndHour}:00 صبح",
                        "Current window: ${s.quietHoursStartHour}:00 to ${s.quietHoursEndHour}:00",
                    ),
                    checked = s.quietHoursEnabled,
                    onCheckedChange = { enabled ->
                        onSetQuietHours(enabled, s.quietHoursStartHour, s.quietHoursEndHour)
                    },
                )
                if (s.quietHoursEnabled) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            20 to 7,
                            21 to 7,
                            22 to 7,
                            22 to 8,
                        ).forEach { (start, end) ->
                            FilterChip(
                                selected = s.quietHoursStartHour == start && s.quietHoursEndHour == end,
                                onClick = { onSetQuietHours(true, start, end) },
                                label = { Text("$start:00 – $end:00") },
                            )
                        }
                    }
                }
            }
        }

        // Unit pacing cap
        item {
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    tr(
                        "محدوده یونیت‌های در دسترس: تا یونیت ${s.maxUnlockedUnitOrder}",
                        "Unlocked Curriculum Units: Up to Unit ${s.maxUnlockedUnitOrder}",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(
                        "اگر می‌خواهید کودک همگام با کلاس مدرسه جلو برود، سقف یونیت باز را تنظیم کنید.",
                        "Pace your child chapter-by-chapter alongside school classes, or keep all 10 units open.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = s.maxUnlockedUnitOrder.toFloat(),
                    onValueChange = { onSetMaxUnlockedUnitOrder(it.toInt()) },
                    valueRange = 0f..9f,
                    steps = 8,
                )
                LinearProgressIndicator(
                    progress = { (s.maxUnlockedUnitOrder + 1) / 10f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = PetalColors.Teal,
                )
            }
        }
    }
}

@Composable
private fun ParentProfilesTab(
    state: AppUiState,
    onCreateProfile: (name: String, avatarId: Int, createdByParent: Boolean, switchImmediately: Boolean) -> Unit,
    onUpdateProfile: (profileId: Long, name: String, avatarId: Int) -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onDeleteProfile: (LearnerProfileEntity) -> Unit,
    onResetProfileProgress: (Long) -> Unit,
) {
    var newChildName by remember { mutableStateOf("") }
    var newAvatarId by remember { mutableIntStateOf((state.profiles.size) % 6) }
    var switchImmediately by remember { mutableStateOf(true) }
    var editingProfile by remember { mutableStateOf<LearnerProfileEntity?>(null) }
    var deletingProfile by remember { mutableStateOf<LearnerProfileEntity?>(null) }
    var resettingProfile by remember { mutableStateOf<LearnerProfileEntity?>(null) }

    val childCreatedCount = state.profiles.count { !it.createdByParent }
    val parentCreatedCount = state.profiles.count { it.createdByParent }
    val parentCreateHeading = tr("ساخت پروفایل جدید توسط والدین", "Create New Child Profile (Parent)")
    val parentCreateSubtitle = tr(
        "پیشرفت، واژگان، ستاره‌ها و محدودیت روزانه بازی این پروفایل کاملاً جدا از سایر پروفایل‌ها نگهداری می‌شود.",
        "Stars, words, lessons, badges, and daily game lock for this profile stay 100% separate.",
    )
    val parentCreateSubmitLabel = tr("افزودن پروفایل جدید", "Add New Profile")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("parent_profiles_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PetalColors.TealLight.copy(alpha = 0.45f),
                borderColor = PetalColors.Teal.copy(alpha = 0.35f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.People, contentDescription = null, tint = PetalColors.Teal, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr(
                                "مدیریت پروفایل‌های زبان‌آموزان (${state.profiles.size} پروفایل)",
                                "Learner Profiles (${state.profiles.size})",
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            tr(
                                "از اینجا می‌توانید پروفایل جدید بسازید یا هر پروفایلی (حتی پروفایل‌های ساخته‌شده توسط کودکان) را ویرایش، بازنشانی یا حذف کنید.",
                                "Create new profiles or edit, reset, and remove ANY profile — including profiles created by children.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPill(
                        text = tr("ساخته والدین: $parentCreatedCount", "Parent: $parentCreatedCount"),
                        color = PetalColors.Teal,
                    )
                    TagPill(
                        text = tr("ساخته کودک: $childCreatedCount", "Child: $childCreatedCount"),
                        color = PetalColors.WarmOrange,
                    )
                }
            }
        }

        items(state.profiles, key = { it.id }) { prof ->
            val isActive = prof.id == state.activeProfile?.id
            val summary = state.summaryFor(prof.id)
            IsolatedProfileCard(
                profile = prof,
                summary = summary,
                isActive = isActive,
                canDelete = state.profiles.size > 1,
                showResetButton = true,
                onSwitch = { onSwitchProfile(prof.id) },
                onEdit = { editingProfile = prof },
                onResetProgress = { resettingProfile = prof },
                onRequestDelete = { deletingProfile = prof },
            )
        }

        if (state.profiles.size <= 1) {
            item {
                Text(
                    tr(
                        "نکته: حداقل یک پروفایل باید در برنامه باقی بماند؛ پس از ساخت پروفایل دوم می‌توانید هر پروفایل دیگری را حذف کنید.",
                        "Note: At least one profile must remain active. Once a second profile exists, any profile can be deleted.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        createProfileFormItems(
            heading = parentCreateHeading,
            subtitle = parentCreateSubtitle,
            name = newChildName,
            onNameChange = { if (it.length <= 24) newChildName = it },
            avatarId = newAvatarId,
            onAvatarChange = { newAvatarId = it },
            nameInputTag = "parent_new_profile_name",
            submitButtonTag = "parent_create_profile_btn",
            submitLabel = parentCreateSubmitLabel,
            extraContent = {
                SettingSwitchRow(
                    title = tr("بلافاصله به این پروفایل سوییچ شود", "Switch to this profile immediately"),
                    checked = switchImmediately,
                    onCheckedChange = { switchImmediately = it },
                )
            },
            onSubmit = {
                if (newChildName.isNotBlank()) {
                    onCreateProfile(newChildName.trim(), newAvatarId, true, switchImmediately)
                    newChildName = ""
                    newAvatarId = (newAvatarId + 1) % 6
                }
            },
        )
    }

    editingProfile?.let { target ->
        ProfileEditDialog(
            profile = target,
            onDismiss = { editingProfile = null },
            onSave = { name, avatar ->
                onUpdateProfile(target.id, name, avatar)
                editingProfile = null
            },
        )
    }

    deletingProfile?.let { target ->
        ProfileDeleteConfirmDialog(
            profile = target,
            isParentAction = true,
            onDismiss = { deletingProfile = null },
            onConfirmDelete = {
                onDeleteProfile(target)
                deletingProfile = null
            },
        )
    }

    resettingProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { resettingProfile = null },
            title = {
                Text(
                    tr("بازنشانی پیشرفت «${target.nickname}»؟", "Reset Progress for \"${target.nickname}\"?"),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    tr(
                        "ستاره‌ها، درس‌ها، واژگان و مدال‌های «${target.nickname}» صفر می‌شوند، ولی خود پروفایل و سایر پروفایل‌ها حفظ می‌گردند.",
                        "Stars, lessons, words, and badges for \"${target.nickname}\" will be reset to zero while keeping the profile and all other profiles intact.",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProfileProgress(target.id)
                        resettingProfile = null
                    },
                ) {
                    Text(tr("بله، بازنشانی شود", "Yes, Reset"), color = PetalColors.Coral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { resettingProfile = null }) {
                    Text(tr("انصراف", "Cancel"))
                }
            },
        )
    }
}

@Composable
private fun ParentSecurityTab(
    hasPin: Boolean,
    onSetParentPin: (String, String) -> Unit,
    onClearParentPin: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenAppUpdate: () -> Unit,
) {
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var recoveryAnswer by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = PetalColors.Teal)
                    Text(
                        text = if (hasPin) {
                            tr("تغییر یا حذف رمز ۴ رقمی والدین", "Change or Remove 4-Digit Parent PIN")
                        } else {
                            tr("تنظیم رمز ۴ رقمی والدین (توصیه‌شده)", "Set a 4-Digit Parent PIN (Recommended)")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(
                        "رمز والدین با الگوریتم رمزنگاری SHA-256 روی دستگاه ذخیره می‌شود و ورود به پنل والدین را بدون سوالات ریاضی محافظت می‌کند.",
                        "Your PIN is securely hashed with salted SHA-256 on-device, protecting parental controls without math puzzles.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 4) pin1 = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    label = { Text(tr("رمز ۴ رقمی جدید", "New 4-digit PIN")) },
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 4) pin2 = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    label = { Text(tr("تکرار رمز ۴ رقمی", "Confirm 4-digit PIN")) },
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = recoveryAnswer,
                    onValueChange = { recoveryAnswer = it.take(80) },
                    modifier = Modifier.fillMaxWidth().testTag("parent_security_answer_input"),
                    singleLine = true,
                    label = { Text(tr("پاسخ بازیابی: خودروی مورد علاقه", "Recovery answer: favorite car")) },
                    shape = RoundedCornerShape(16.dp),
                )
                statusMsg?.let { msg ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (statusIsError) PetalColors.Coral else PetalColors.MeadowGreen,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(12.dp))
                val pinErrLen = tr("رمز باید دقیقاً ۴ رقم باشد.", "PIN must be exactly 4 digits.")
                val pinErrMatch = tr("تکرار رمز مطابقت ندارد.", "PIN confirmation does not match.")
                val recoveryAnswerErr = tr("پاسخ بازیابی را حداقل با ۲ نویسه وارد کنید.", "Enter a recovery answer with at least 2 characters.")
                val pinSavedMsg = tr("رمز والدین با موفقیت ذخیره شد!", "Parent PIN saved securely!")
                PrimaryPillButton(
                    text = tr("ذخیره رمز والدین", "Save Parent PIN"),
                    icon = Icons.Rounded.Check,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val c1 = ParentGateCrypto.normalizeDigits(pin1.trim())
                        val c2 = ParentGateCrypto.normalizeDigits(pin2.trim())
                        when {
                            c1.length != 4 || !c1.all { it.isDigit() } -> {
                                statusIsError = true
                                statusMsg = pinErrLen
                            }
                            c1 != c2 -> {
                                statusIsError = true
                                statusMsg = pinErrMatch
                            }
                            recoveryAnswer.trim().length < 2 -> {
                                statusIsError = true
                                statusMsg = recoveryAnswerErr
                            }
                            else -> {
                                onSetParentPin(c1, recoveryAnswer)
                                pin1 = ""
                                pin2 = ""
                                recoveryAnswer = ""
                                statusIsError = false
                                statusMsg = pinSavedMsg
                            }
                        }
                    },
                )
                if (hasPin) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onClearParentPin()
                            statusIsError = false
                            statusMsg = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Text(tr("حذف رمز ۴ رقمی", "Remove 4-Digit PIN"), color = PetalColors.Coral)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenAppUpdate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(tr("بررسی آپدیت", "Check Updates"), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenFeedback,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(tr("ارسال گزارش خصوصی", "Private Feedback"), maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.EN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PetalTopBar(
            title = tr("درباره زبانینو", "About Zabanino"),
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PetalColors.Teal, PetalColors.Purple),
                            ),
                        )
                        .padding(22.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PipMascot(emotion = PipEmotion.EXCITED, size = 94.dp)
                        Text(
                            text = tr("زبانینو", "Zabanino"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = tr(
                                "زبان یاد بگیر، دنیای تازه کشف کن!",
                                "Learn a Language, Discover a New World!",
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.94f),
                            textAlign = TextAlign.Center,
                        )
                        TagPill(
                            text = "v${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}",
                            color = Color.White,
                        )
                    }
                }
            }

            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr("سازندگان", "Creators"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PetalColors.Teal,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isEn) {
                            "Created by Seyed Mehrad & Mersad Hosseini"
                        } else {
                            "ساخته شده توسط سید مهراد و مرصاد حسینی"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr(
                            "زبانینو یک همراه آموزشی مستقل، امن و دوزبانه برای کودکان است که مسیر یادگیری انگلیسی را از سطح مبتدی تا آمادگی Cambridge Starters با ۱۵۶ تصویر برداری OpenMoji، ۵۴۴ فایل گفتاری آفلاین، ۱۰ بازی آموزشی و ۷ بسته کاردستی چاپی A4 پوشش می‌دهد.",
                            "Zabanino is an independent, child-safe bilingual English learning companion for young learners, guiding learners from first words to Cambridge Starters readiness with 156 OpenMoji vector illustrations, 544 offline speech clips, 10 educational games, and 7 printable A4 craft packs.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr("اعتبار تصاویر برداری", "Vector Illustration Credits"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PetalColors.Purple,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(
                            "تصاویر برداری از OpenMoji، نسخه 17.0.0، با مجوز Creative Commons Attribution-ShareAlike 4.0 استفاده و به قالب برداری اندروید تبدیل شده‌اند. اطلاعات: openmoji.org — مجوز: creativecommons.org/licenses/by-sa/4.0/ . متن کامل مجوز در دارایی‌های برنامه موجود است.",
                            "Vector artwork adapted from OpenMoji 17.0.0. Attribution: openmoji.org. Licensed under CC BY-SA 4.0: creativecommons.org/licenses/by-sa/4.0/. Full license text is bundled with the app assets.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            item {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.55f),
                ) {
                    Text(tr("تعهد حریم خصوصی و امنیت کودک", "Child Privacy & Offline Safety"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr(
                            "• تمامی درس‌ها، فایل‌های صوتی، تمرین‌ها و بازی‌ها ۱۰۰٪ آفلاین کار می‌کنند.\n• بدون تبلیغات، بدون ردیاب، بدون پرداخت درون‌برنامه‌ای و بدون جمع‌آوری اطلاعات کودک.\n• اینترنت فقط با لمس مستقیم والدین برای «بررسی آپدیت از گیت‌هاب» یا «ارسال گزارش خصوصی» استفاده می‌شود.",
                            "• All lessons, 544 audio tracks, exercises, and games run 100% offline.\n• Zero ads, zero trackers, zero in-app purchases, and zero personal data collection.\n• Network access is used ONLY when a parent explicitly taps Check for Updates or Send Private Feedback.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
