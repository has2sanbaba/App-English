package app.petalspeak.kids.ui.features.settings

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.BuildConfig
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.PersianText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.database.LearnerProfileEntity
import app.petalspeak.kids.data.settings.ThemeMode
import app.petalspeak.kids.data.settings.UiLanguage
import app.petalspeak.kids.ui.components.ChildAvatarCircle
import app.petalspeak.kids.ui.components.ChildAvatarPickerGrid
import app.petalspeak.kids.ui.components.PetalCard
import app.petalspeak.kids.ui.components.PetalTopBar
import app.petalspeak.kids.ui.components.PipEmotion
import app.petalspeak.kids.ui.components.PipMascot
import app.petalspeak.kids.ui.components.PipSpeechCard
import app.petalspeak.kids.ui.components.PrimaryPillButton
import app.petalspeak.kids.ui.components.SecondaryPillButton
import app.petalspeak.kids.ui.components.TagPill
import app.petalspeak.kids.ui.state.AppUiState
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: AppUiState,
    onBack: (() -> Unit)? = null,
    onSetLanguage: (UiLanguage) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetMusic: (Boolean) -> Unit,
    onSetSlowSpeech: (Boolean) -> Unit = {},
    onSetReduceMotion: (Boolean) -> Unit,
    onSetTextScale: (Float) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onResetProgress: () -> Unit,
    onOpenParentArea: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val settings = state.settings
    var showResetConfirm by rememberSaveable { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(tr("بازنشانی پیشرفت این پروفایل؟", "Reset Active Profile Progress?")) },
            text = {
                Text(
                    tr(
                        "همه ستاره‌ها، مدال‌ها و سابقه مرور پروفایل فعال پاک می‌شوند و از صفر شروع می‌کنید.",
                        "All stars, badges, and review history for the active profile will be cleared.",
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
                    Text(tr("بله، پاک شود", "Yes, Reset"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(tr("انصراف", "Cancel"))
                }
            },
        )
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("تنظیمات برنامه", "Settings"),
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
            item(key = "set_lang") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("زبان رابط کاربری", "Interface Language"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = settings.language == UiLanguage.PERSIAN,
                            onClick = { onSetLanguage(UiLanguage.PERSIAN) },
                            label = { Text("فارسی (پیش‌فرض)") },
                        )
                        FilterChip(
                            selected = settings.language == UiLanguage.ENGLISH,
                            onClick = { onSetLanguage(UiLanguage.ENGLISH) },
                            label = { EnglishText("English") },
                        )
                    }
                }
            }

            item(key = "set_theme") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("تم ظاهری برنامه", "Theme Appearance"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.LIGHT,
                            onClick = { onSetTheme(ThemeMode.LIGHT) },
                            label = { Text(tr("روشن", "Light")) },
                        )
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.DARK,
                            onClick = { onSetTheme(ThemeMode.DARK) },
                            label = { Text(tr("تیره", "Dark")) },
                        )
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetTheme(ThemeMode.SYSTEM) },
                            label = { Text(tr("سیستم", "System")) },
                        )
                    }
                }
            }

            item(key = "set_text") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("اندازه متن و خوانایی", "Text Size"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = abs(settings.textScaleMultiplier - 1.0f) < 0.05f,
                            onClick = { onSetTextScale(1.0f) },
                            label = { Text(tr("عادی", "Normal")) },
                        )
                        FilterChip(
                            selected = abs(settings.textScaleMultiplier - 1.15f) < 0.05f,
                            onClick = { onSetTextScale(1.15f) },
                            label = { Text(tr("بزرگ", "Large")) },
                        )
                        FilterChip(
                            selected = settings.textScaleMultiplier >= 1.28f,
                            onClick = { onSetTextScale(1.30f) },
                            label = { Text(tr("خیلی بزرگ", "XL")) },
                        )
                    }
                }
            }

            item(key = "set_toggles") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        title = tr("پخش تلفظ و افکت‌های صوتی", "Speech & Sound Effects"),
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = onSetSound,
                    )
                    SettingSwitchRow(
                        title = tr("موسیقی ملایم پس‌زمینه", "Gentle Background Music"),
                        checked = settings.musicEnabled,
                        onCheckedChange = onSetMusic,
                    )
                    SettingSwitchRow(
                        title = tr("پخش آهسته پیش‌فرض تلفظ انگلیسی", "Slow English Pronunciation by Default"),
                        checked = settings.slowSpeechDefault,
                        onCheckedChange = onSetSlowSpeech,
                    )
                    SettingSwitchRow(
                        title = tr("کاهش انیمیشن‌ها (Reduce Motion)", "Reduce Motion Animations"),
                        checked = settings.reduceMotion,
                        onCheckedChange = onSetReduceMotion,
                    )
                }
            }

            item(key = "set_goal") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(tr("هدف یادگیری روزانه", "Daily Practice Goal"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 15, 20, 30).forEach { mins ->
                            FilterChip(
                                selected = settings.dailyGoalMinutes == mins,
                                onClick = { onSetDailyGoal(mins) },
                                label = { Text(tr("$mins دقیقه", "$mins min")) },
                            )
                        }
                    }
                }
            }

            item(key = "set_links") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryPillButton(
                        text = tr("بخش والدین و معلمان (مدیریت چند پروفایل)", "Parent & Teacher Area (Multi-Profile)"),
                        icon = Icons.Rounded.AdminPanelSettings,
                        containerColor = PetalColors.Purple,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenParentArea,
                    )
                    SecondaryPillButton(
                        text = tr("درباره شادزبان و مجوزها", "About JoyWord Kids & Licenses"),
                        icon = Icons.Rounded.Info,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenAbout,
                    )
                    SecondaryPillButton(
                        text = tr("بازنشانی پیشرفت محلی این پروفایل", "Reset Active Profile Progress"),
                        icon = Icons.Rounded.RestartAlt,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showResetConfirm = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ParentAreaScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onCreateProfile: (name: String, avatarId: Int) -> Unit,
    onSwitchProfile: (profileId: Long) -> Unit,
    onDeleteProfile: (LearnerProfileEntity) -> Unit,
) {
    var unlocked by rememberSaveable { mutableStateOf(false) }
    var gateInput by rememberSaveable { mutableStateOf("") }
    var gateError by rememberSaveable { mutableStateOf(false) }

    var newChildName by rememberSaveable { mutableStateOf("") }
    var newChildAvatar by rememberSaveable { mutableIntStateOf(0) }

    fun normalizeDigits(raw: String): String = buildString {
        raw.forEach { ch ->
            when (ch) {
                in '0'..'9' -> append(ch)
                in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - 0x06F0)).toChar())
                in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - 0x0660)).toChar())
            }
        }
    }

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("بخش والدین و معلمان", "Parent & Teacher Area"),
                subtitle = tr("گزارش یادگیری و مدیریت چند کودک", "Reports & Multi-Profile Manager"),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        if (!unlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PipSpeechCard(
                    emotion = PipEmotion.THINKING,
                    messageFa = "برای جلوگیری از ورود تصادفی کودکان، لطفاً حاصل این ضرب ساده را بنویسید: ۷ × ۴ = ؟",
                    messageEn = "To prevent accidental child entry, please solve this quick adult check: 7 × 4 = ?",
                )
                OutlinedTextField(
                    value = gateInput,
                    onValueChange = {
                        gateInput = it.filter { ch -> ch.isDigit() }
                        gateError = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(tr("پاسخ عددی (مثلاً ۲۸ یا 28)", "Numeric answer")) },
                    isError = gateError,
                    shape = RoundedCornerShape(16.dp),
                )
                if (gateError) {
                    Text(
                        text = tr("پاسخ نادرست است. دوباره تلاش کنید.", "Incorrect answer. Please try again."),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                PrimaryPillButton(
                    text = tr("ورود به بخش والدین", "Unlock Parent Area"),
                    icon = Icons.Rounded.LockOpen,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (normalizeDigits(gateInput.trim()) == "28") {
                            unlocked = true
                        } else {
                            gateError = true
                        }
                    },
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "parent_privacy") {
                PetalCard(
                    containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.55f),
                    borderColor = PetalColors.MeadowGreen.copy(alpha = 0.35f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = PetalColors.MeadowGreen)
                        Text(
                            text = tr(
                                "تمام داده‌های یادگیری و پروفایل‌های کودک فقط روی حافظه داخلی دستگاه نگهداری می‌شوند. برنامه هیچ دسترسی اینترنت، تبلیغ یا ردیابی ندارد.",
                                "All profiles and learning reports stay 100% locally on-device. Zero internet permissions, ads, or trackers.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            item(key = "profiles_title") {
                Text(tr("پروفایل‌های کودکان روی این دستگاه (${state.profiles.size})", "Local Child Profiles (${state.profiles.size})"), style = MaterialTheme.typography.titleLarge)
            }

            items(items = state.profiles, key = { it.id }) { profile ->
                val isActive = profile.id == state.activeProfile?.id
                PetalCard(
                    onClick = { onSwitchProfile(profile.id) },
                    borderColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ChildAvatarCircle(avatarId = profile.avatarId, name = profile.nickname, sizeDp = 44)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.nickname, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = tr(
                                    "${profile.totalStars} ستاره • ${profile.streakDays} روز تمرین پیاپی",
                                    "${profile.totalStars} stars • ${profile.streakDays} day streak",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (isActive) {
                            TagPill(text = tr("فعال", "Active"), color = MaterialTheme.colorScheme.primary)
                        }
                        if (state.profiles.size > 1) {
                            IconButton(onClick = { onDeleteProfile(profile) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = tr("حذف پروفایل", "Delete profile"))
                            }
                        }
                    }
                }
            }

            item(key = "create_profile") {
                PetalCard {
                    Text(tr("افزودن پروفایل کودک جدید", "Add Another Child Profile"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newChildName,
                        onValueChange = { if (it.length <= 24) newChildName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(tr("نام کودک", "Child's Name")) },
                        shape = RoundedCornerShape(14.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(tr("انتخاب شخصیت آواتار", "Choose Character Avatar"), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    ChildAvatarPickerGrid(
                        selectedAvatarId = newChildAvatar,
                        onSelect = { newChildAvatar = it },
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryPillButton(
                        text = tr("ساخت و فعال‌سازی پروفایل", "Create & Switch Profile"),
                        icon = Icons.Rounded.Add,
                        enabled = newChildName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onCreateProfile(newChildName, newChildAvatar)
                            newChildName = ""
                            newChildAvatar = (newChildAvatar + 1) % 6
                        },
                    )
                }
            }

            item(key = "parent_tips") {
                PetalCard {
                    Text(tr("راهنمای آموزشی والدین و معلمان", "Parent & Teacher Guide"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(
                            "• روزانه ۱۰ تا ۱۵ دقیقه تمرین منظم بهتر از جلسات طولانی است.\n" +
                                "• پس از هر ۳ یونیت، ایستگاه ارزیابی (Checkpoint) را انجام دهید.\n" +
                                "• از برگه‌های چاپی A4 در بخش «کاردستی‌ها» برای بازی گروهی و کاردستی خانگی استفاده کنید.\n" +
                                "• تمرین‌های «Extra Practice» مکمل آموزشی اختصاصی برنامه هستند.",
                            "• Consistent 10–15 minute daily sessions work best for ages 8–10.\n" +
                                "• Complete each Checkpoint after every 3 units.\n" +
                                "• Print the A4 Cutouts kits for screen-free tabletop games and classroom flashcards.\n" +
                                "• Extra Practice items are supplemental original exercises created for reinforcement.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("درباره شادزبان", "About JoyWord Kids"),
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "about_brand") {
                PetalCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PipMascot(emotion = PipEmotion.HAPPY, size = 96.dp)
                        Text("شادزبان", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        EnglishText("JoyWord Kids", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                        TagPill(text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", color = PetalColors.Teal)
                    }
                }
            }

            item(key = "about_authors") {
                PetalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PetalColors.SkyBlueLight.copy(alpha = 0.6f),
                    borderColor = PetalColors.SkyBlue.copy(alpha = 0.4f),
                ) {
                    Text(
                        text = tr("سازندگان برنامه", "Creators"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    PersianText(
                        text = "ساخته شده توسط سید مهراد و مرصاد حسینی",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            item(key = "about_disclaimer") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr("سلب مسئولیت و استقلال حقوقی", "Independence & Copyright Notice"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(
                            "«شادزبان» (JoyWord Kids) یک همراه آموزشی مستقل و اختصاصی برای یادگیری زبان انگلیسی در سطح مقدماتی (Pre-A1، هم‌راستا با سرفصل‌های آموزشی Big English 1 – Second Edition) است. این برنامه هیچ وابستگی، تأییدیه رسمی یا نمایندگی از انتشارات Pearson Education یا Cambridge University Press & Assessment ندارد و از هیچ صفحه اسکن‌شده، تصویر، صوت یا آزمون کپی‌شده‌ای استفاده نمی‌کند. تمامی تمرین‌ها، داستان‌ها، تصویرسازی‌ها، برگه‌های چاپی، موسیقی پس‌زمینه و فایل‌های صوتی اختصاصی و اصلی هستند.",
                            "JoyWord Kids (شادزبان) is an independent educational Learning Companion aligned with Pre-A1 curriculum themes (including Big English 1 – Second Edition topics). It is not affiliated with, endorsed by, or officially connected to Pearson Education or Cambridge University Press & Assessment. No copyrighted pages, artwork, audio recordings, or official tests are copied; all exercises, illustrations, stories, printables, background music, and audio are original.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            item(key = "about_licenses") {
                PetalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr("فونت‌ها و کتابخانه‌های متن‌باز", "Open-Source Fonts & Libraries"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    EnglishText(
                        text = "• Vazirmatn Font — SIL Open Font License 1.1 (Saber Rastikerdar)\n" +
                            "• Nunito Font — SIL Open Font License 1.1 (Vernon Adams et al.)\n" +
                            "• Jetpack Compose, Material 3, Room, DataStore, Navigation — Apache License 2.0\n" +
                            "• Kotlin & Kotlinx Serialization — Apache License 2.0",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
