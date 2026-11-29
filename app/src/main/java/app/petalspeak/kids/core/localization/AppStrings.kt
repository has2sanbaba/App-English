package app.petalspeak.kids.core.localization

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import app.petalspeak.kids.core.theme.NunitoFamily
import app.petalspeak.kids.core.theme.VazirmatnFamily
import app.petalspeak.kids.data.settings.UiLanguage

val LocalAppLanguage = staticCompositionLocalOf { UiLanguage.PERSIAN }

object AppLanguage {
    val FA: UiLanguage = UiLanguage.PERSIAN
    val EN: UiLanguage = UiLanguage.ENGLISH
}

@Composable
fun tr(fa: String, en: String): String {
    return if (LocalAppLanguage.current == UiLanguage.PERSIAN) fa else en
}

/**
 * Always renders English educational text cleanly Left-to-Right with Nunito font,
 * even when the surrounding UI is Persian RTL (Section 16.3).
 */
@Composable
fun EnglishText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(
                fontFamily = NunitoFamily,
                textDirection = TextDirection.Ltr,
            ),
            color = color,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}

/**
 * Always renders Persian instructional text cleanly Right-to-Left with Vazirmatn font.
 */
@Composable
fun PersianText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(
                fontFamily = VazirmatnFamily,
                textDirection = TextDirection.Rtl,
            ),
            color = color,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}
