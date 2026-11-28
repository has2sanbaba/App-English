package app.petalspeak.kids.ui.features.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.settings.UiLanguage
import app.petalspeak.kids.ui.components.ChildAvatarCircle
import app.petalspeak.kids.ui.components.PetalCard
import app.petalspeak.kids.ui.components.PipEmotion
import app.petalspeak.kids.ui.components.PipMascot
import app.petalspeak.kids.ui.components.PrimaryPillButton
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
                        PetalColors.PurpleLight.copy(alpha = 0.55f),
                    ),
                ),
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.widthIn(max = 460.dp),
        ) {
            PipMascot(emotion = PipEmotion.EXCITED, size = 132.dp)
            Text(
                text = "جوانه‌زبان",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            EnglishText(
                text = "PetalSpeak Kids",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = tr(
                    "همراه شاد و کاملاً آفلاین یادگیری انگلیسی برای کودکان ۸ تا ۱۰ سال",
                    "A joyful 100% offline English learning companion for ages 8–10",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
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

@Composable
fun OnboardingScreen(
    initialLanguage: UiLanguage,
    onSelectLanguage: (UiLanguage) -> Unit,
    onComplete: (name: String, age: Int, avatarId: Int, language: UiLanguage) -> Unit,
) {
    var childName by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableIntStateOf(9) }
    var avatarId by rememberSaveable { mutableIntStateOf(0) }
    var selectedLang by rememberSaveable { mutableStateOf(initialLanguage) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PipMascot(emotion = PipEmotion.HAPPY, size = 76.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("سلام دوست خوبم! من پیپ هستم", "Hi friend! I'm Pip!"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = tr(
                            "با هم انگلیسی رو با بازی، داستان، صدا و کارت‌های رنگی یاد می‌گیریم!",
                            "Let's learn English together with games, stories, audio, and flashcards!",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Language picker (Persian default)
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("زبان رابط برنامه", "App Interface Language"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = selectedLang == UiLanguage.PERSIAN,
                        onClick = {
                            selectedLang = UiLanguage.PERSIAN
                            onSelectLanguage(UiLanguage.PERSIAN)
                        },
                        label = { Text("فارسی (پیشنهادی)") },
                    )
                    FilterChip(
                        selected = selectedLang == UiLanguage.ENGLISH,
                        onClick = {
                            selectedLang = UiLanguage.ENGLISH
                            onSelectLanguage(UiLanguage.ENGLISH)
                        },
                        label = { EnglishText("English") },
                    )
                }
            }

            // Name & Age
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("اسمت چیه؟", "What is your name?"),
                    style = MaterialTheme.typography.titleMedium,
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
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(8, 9, 10, 11).forEach { candidate ->
                        FilterChip(
                            selected = age == candidate,
                            onClick = { age = candidate },
                            label = {
                                Text(tr("$candidate سال", "$candidate yrs"))
                            },
                        )
                    }
                }
            }

            // Avatar color picker
            PetalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("آواتار خودت رو انتخاب کن", "Choose your avatar color"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    (0..5).forEach { idx ->
                        val isSelected = avatarId == idx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable { avatarId = idx }
                                .padding(3.dp),
                        ) {
                            ChildAvatarCircle(
                                avatarId = idx,
                                name = childName.ifBlank { "پ" },
                                sizeDp = 48,
                            )
                        }
                    }
                }
            }

            // Privacy & Offline badge
            PetalCard(
                containerColor = PetalColors.MeadowGreenLight.copy(alpha = 0.55f),
                borderColor = PetalColors.MeadowGreen.copy(alpha = 0.3f),
            ) {
                Text(
                    text = tr(
                        "کاملاً آفلاین و امن برای کودکان: بدون اینترنت، بدون تبلیغات و بدون جمع‌آوری اطلاعات شخصی.",
                        "100% offline & kid-safe: no internet required, no ads, and zero personal data collected.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            PrimaryPillButton(
                text = tr("شروع ماجراجویی انگلیسی", "Start English Adventure"),
                icon = Icons.Rounded.Check,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onComplete(childName, age, avatarId, selectedLang)
                },
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
