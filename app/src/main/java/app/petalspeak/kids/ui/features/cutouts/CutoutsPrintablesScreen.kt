package app.petalspeak.kids.ui.features.cutouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.security.PrintablePdfExporter
import app.petalspeak.kids.core.theme.PetalColors
import app.petalspeak.kids.data.model.CutoutsCatalog
import app.petalspeak.kids.ui.components.PetalCard
import app.petalspeak.kids.ui.components.PetalTopBar
import app.petalspeak.kids.ui.components.PipEmotion
import app.petalspeak.kids.ui.components.PipSpeechCard
import app.petalspeak.kids.ui.components.PrimaryPillButton
import app.petalspeak.kids.ui.components.SecondaryPillButton
import app.petalspeak.kids.ui.components.TagPill
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CutoutsPrintablesScreen(
    catalog: CutoutsCatalog?,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val printErrorMsg = tr("سرویس چاپ روی این دستگاه در دسترس نیست.", "Printing service is not available on this device.")
    val shareErrorMsg = tr("امکان اشتراک‌گذاری فایل در این دستگاه وجود ندارد.", "Unable to share PDF on this device.")

    Scaffold(
        topBar = {
            PetalTopBar(
                title = tr("کاردستی‌ها و برگه‌های چاپی A4", "Cutouts & A4 Printables"),
                subtitle = tr("۷ بسته اختصاصی برای چاپ خانگی و کلاس", "7 original printable kits"),
                onBack = onBack,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (catalog == null) return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "cut_intro") {
                PipSpeechCard(
                    emotion = PipEmotion.HAPPY,
                    messageFa = catalog.descriptionFa,
                    messageEn = "Print A4 flashcards, matching cards, worksheets, and board games to play offline with family and teachers!",
                    englishSubtitle = "Print A4 • Cut • Play Offline!",
                )
            }

            items(items = catalog.items, key = { it.id }) { kit ->
                val unitLabel = when {
                    kit.unitRef.equals("all", ignoreCase = true) -> tr("همه یونیت‌ها", "All Units")
                    kit.unitRef.equals("welcome", ignoreCase = true) -> tr("خوش‌آمدگویی", "Welcome")
                    kit.unitRef.startsWith("unit_") -> {
                        val num = kit.unitRef.removePrefix("unit_").toIntOrNull()
                        if (num != null) tr("یونیت $num", "Unit $num") else kit.unitRef
                    }
                    else -> kit.unitRef
                }
                PetalCard(borderColor = PetalColors.MeadowGreen.copy(alpha = 0.35f)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TagPill(text = kit.category, color = PetalColors.MeadowGreen)
                        TagPill(text = "$unitLabel • A4 PDF", color = PetalColors.SkyBlue)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(tr(kit.titleFa, kit.titleEn), style = MaterialTheme.typography.titleMedium)
                    if (app.petalspeak.kids.core.localization.LocalAppLanguage.current != app.petalspeak.kids.core.localization.AppLanguage.EN) {
                        EnglishText(kit.titleEn, style = MaterialTheme.typography.labelMedium, color = PetalColors.MeadowGreen)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(kit.descriptionFa, kit.descriptionEn.ifBlank { kit.titleEn }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        kit.cards.take(4).forEach { w ->
                            TagPill(text = w, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PrimaryPillButton(
                            text = tr("چاپ A4", "Print A4"),
                            icon = Icons.Rounded.Print,
                            containerColor = PetalColors.MeadowGreen,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val ok = PrintablePdfExporter.printA4Pdf(context, kit.pdfAsset, kit.titleEn)
                                if (!ok) scope.launch { snackbarHostState.showSnackbar(printErrorMsg) }
                            },
                        )
                        SecondaryPillButton(
                            text = tr("اشتراک PDF", "Share PDF"),
                            icon = Icons.Rounded.Share,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val ok = PrintablePdfExporter.shareA4Pdf(context, kit.pdfAsset, kit.titleEn)
                                if (!ok) scope.launch { snackbarHostState.showSnackbar(shareErrorMsg) }
                            },
                        )
                    }
                }
            }
        }
    }
}
