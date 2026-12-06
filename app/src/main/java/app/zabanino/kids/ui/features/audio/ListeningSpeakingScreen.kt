package app.zabanino.kids.ui.features.audio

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.adaptive.currentAdaptiveInfo
import app.zabanino.kids.core.localization.AppLanguage
import app.zabanino.kids.core.localization.EnglishText
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.localization.PersianText
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.core.theme.parseHexColor
import app.zabanino.kids.ui.components.AudioActionRow
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PetalTopBar
import app.zabanino.kids.ui.components.WordIllustration
import app.zabanino.kids.ui.state.AppUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListeningSpeakingScreen(
    state: AppUiState,
    initialUnitId: String? = null,
    onBack: () -> Unit,
    onPlayAudio: (assetPath: String?, textEn: String, slow: Boolean) -> Unit,
) {
    val adaptive = currentAdaptiveInfo()
    val units = state.unlockedUnits
    var selectedUnitId by rememberSaveable {
        mutableStateOf(initialUnitId?.takeIf { id -> units.any { it.id == id } } ?: units.firstOrNull()?.id ?: "welcome")
    }
    val activeUnit = units.firstOrNull { it.id == selectedUnitId } ?: units.firstOrNull()

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("استودیو شنیدن و گفتن", "Listen & Speak Studio"),
                subtitle = tr("تلفظ انگلیسی آمریکایی آفلاین", "Offline American English Audio"),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(adaptive.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Unit selector strip
            item(key = "unit_filter") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = units, key = { it.id }) { u ->
                        FilterChip(
                            selected = u.id == activeUnit?.id,
                            onClick = { selectedUnitId = u.id },
                            label = {
                                Text(
                                    if (u.unitNumber == 0) tr("خوش‌آمد", "Welcome")
                                    else tr("یونیت ${u.unitNumber}", "Unit ${u.unitNumber}"),
                                )
                            },
                        )
                    }
                }
            }

            if (activeUnit != null) {
                val accent = parseHexColor(activeUnit.themeColorHex)

                // Phonics focus sound card
                item(key = "phonics_${activeUnit.id}") {
                    PetalCard(borderColor = PetalColors.Purple.copy(alpha = 0.35f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Hearing, contentDescription = null, tint = PetalColors.Purple)
                            Text(
                                text = tr("تمرین آوا و تلفظ این یونیت", "Unit Phonics Focus"),
                                style = MaterialTheme.typography.titleMedium,
                                color = PetalColors.Purple,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        EnglishText(text = activeUnit.phonics.sounds, style = MaterialTheme.typography.titleLarge)
                        Text(
                            tr(activeUnit.phonics.explanationFa, activeUnit.phonics.explanationEn.ifBlank { activeUnit.phonics.sounds }),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr("نمونه واژه‌ها را لمس کن تا صدای همان واژه را بشنوی:", "Tap a sample to hear that word:"),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        val isEnglish = LocalAppLanguage.current == AppLanguage.EN
                        if (activeUnit.phonics.blendWords.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                activeUnit.phonics.blendWords.forEach { sample ->
                                    Surface(
                                        onClick = { onPlayAudio(sample.audioAsset, sample.word, false) },
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                            Text(
                                                "${sample.parts}  →  ${sample.word}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            if (!isEnglish && sample.fa.isNotBlank()) {
                                                PersianText(sample.fa, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val samplesAudio = activeUnit.phonics.audioTextEn.ifBlank { activeUnit.phonics.sounds }
                            AudioActionRow(
                                onPlayNormal = { onPlayAudio(activeUnit.phonics.audioAsset, samplesAudio, false) },
                                onPlaySlow = { onPlayAudio(activeUnit.phonics.audioAsset, samplesAudio, true) },
                                normalLabelFa = "بشنو نمونه‌ها",
                                normalLabelEn = "Listen to samples",
                            )
                        }
                    }
                }

                // Listen & Repeat Word Deck (Word + Full Sentence Audio + Responsive Layout!)
                items(items = activeUnit.vocabulary, key = { it.id }) { item ->
                    val isEn = app.zabanino.kids.core.localization.LocalAppLanguage.current == app.zabanino.kids.core.localization.AppLanguage.EN
                    PetalCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            WordIllustration(
                                visualTag = item.imageKey.ifBlank { item.category },
                                wordEn = item.wordEn,
                                accentColor = accent,
                                size = 56.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishText(
                                    text = item.wordEn,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (!isEn) {
                                    if (item.pronunciationHintFa.isNotBlank()) {
                                        PersianText(
                                            text = item.pronunciationHintFa,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    PersianText(text = item.meaningFa, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        EnglishText(text = item.exampleEn, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    }
                }
            }
        }
    }
}
