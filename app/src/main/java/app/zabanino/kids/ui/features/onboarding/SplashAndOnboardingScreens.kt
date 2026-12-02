package app.zabanino.kids.ui.features.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.data.model.LearnerAgePolicy
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.ui.components.ChildAvatarPickerGrid
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipMascot
import app.zabanino.kids.ui.components.PrimaryPillButton
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isLoading: Boolean,
    onboardingCompleted: Boolean,
    onContinueToOnboarding: () -> Unit,
    onContinueToHome: () -> Unit,
    autoNavigate: Boolean = true,
) {
    LaunchedEffect(isLoading, onboardingCompleted, autoNavigate) {
        if (!isLoading && autoNavigate) {
            delay(900)
            if (onboardingCompleted) onContinueToHome() else onContinueToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PetalColors.SkyBlueLight,
                        MaterialTheme.colorScheme.background,
                        PetalColors.SunnyGoldLight.copy(alpha = 0.55f),
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 460.dp),
        ) {
            PipMascot(emotion = PipEmotion.EXCITED, size = 140.dp)
            Text(
                text = tr("زبانینو", "Zabanino"),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = tr(
                    "زبان یاد بگیر، دنیای تازه کشف کن!",
                    "Learn a Language, Discover a New World!",
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = tr(
                    "همراه شاد، ایمن و آفلاین یادگیری انگلیسی برای کودکان ۸ تا ۱۰ سال",
                    "A joyful, safe, offline English learning companion for kids ages 8–10",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            PrimaryPillButton(
                text = tr("بزن بریم!", "Let's Start!"),
                icon = Icons.Rounded.AutoAwesome,
                onClick = {
                    if (onboardingCompleted) onContinueToHome() else onContinueToOnboarding()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialLanguage: UiLanguage,
    onSelectLanguage: (UiLanguage) -> Unit,
    onComplete: (name: String, age: Int, avatarId: Int, language: UiLanguage) -> Unit,
) {
    val adaptive = currentAdaptiveInfo()
    var childName by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableIntStateOf(9) }
    var avatarId by rememberSaveable { mutableIntStateOf(0) }
    var selectedLang by rememberSaveable { mutableStateOf(initialLanguage) }

    val ageLabelsFa = mapOf(8 to "۸ سال", 9 to "۹ سال", 10 to "۱۰ سال", 11 to "۱۱ سال")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = adaptive.horizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Welcome banner with Zino the Explorer Songbird
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PetalColors.SkyBlueLight.copy(alpha = 0.85f),
                                PetalColors.SunnyGoldLight.copy(alpha = 0.65f),
                            ),
                        ),
                    )
                    .padding(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PipMascot(emotion = PipEmotion.HAPPY, size = 76.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr("سلام دوست خوبم! من زینو هستم", "Hi friend! I'm Zino!"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = tr(
                                "در «زبانینو» با بازی، داستان، صدا و کارت‌های رنگی دنیای تازه کشف می‌کنیم!",
                                "In Zabanino, learn a language and discover a new world with games, stories & audio!",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Language picker (responsive FlowRow)
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("زبان رابط برنامه", "App Interface Language"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = selectedLang == UiLanguage.PERSIAN,
                        onClick = {
                            selectedLang = UiLanguage.PERSIAN
                            onSelectLanguage(UiLanguage.PERSIAN)
                        },
                        label = { Text("فارسی (پیشنهادی)", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = selectedLang == UiLanguage.ENGLISH,
                        onClick = {
                            selectedLang = UiLanguage.ENGLISH
                            onSelectLanguage(UiLanguage.ENGLISH)
                        },
                        label = { EnglishText("English", maxLines = 1) },
                    )
                }
            }

            // Name & Age (responsive FlowRow — never wraps "11 سال" into multiple lines!)
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("اسمت چیه؟", "What is your name?"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = childName,
                    onValueChange = { if (it.length <= 24) childName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(tr("مثلاً: آریا، سارا، مهراد...", "e.g., Aria, Sara, Sam..."))
                    },
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = tr("چند سالته؟", "How old are you?"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LearnerAgePolicy.supportedAges.forEach { candidate ->
                        FilterChip(
                            selected = age == candidate,
                            onClick = { age = candidate },
                            label = {
                                Text(
                                    text = tr(ageLabelsFa[candidate] ?: "$candidate سال", "$candidate yrs"),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                        )
                    }
                }
            }

            // Real illustrated animal avatars in a clean 3x2 responsive grid!
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("شخصیت و آواتار خودت رو انتخاب کن", "Choose your character avatar"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                ChildAvatarPickerGrid(
                    selectedAvatarId = avatarId,
                    onSelect = { avatarId = it },
                )
            }

            // Privacy & Offline badge
            PetalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.55f),
                borderColor = PetalColors.MeadowGreen.copy(alpha = 0.35f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = PetalColors.MeadowGreen,
                    )
                    Text(
                        text = tr(
                            "کاملاً آفلاین و امن برای کودکان: بدون اینترنت، بدون تبلیغات و بدون جمع‌آوری اطلاعات شخصی.",
                            "100% offline & kid-safe: no internet required, no ads, and zero personal data collected.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            PrimaryPillButton(
                text = tr("شروع ماجراجویی انگلیسی", "Start English Adventure"),
                icon = Icons.Rounded.Check,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onComplete(childName, age, avatarId, selectedLang)
                },
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
