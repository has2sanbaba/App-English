package app.petalspeak.kids.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import app.petalspeak.kids.R
import app.petalspeak.kids.data.settings.ThemeMode

object PetalColors {
    val SkyBlue = Color(0xFF0891B2) // Luminous Persian Turquoise — signature Zabanino primary
    val SkyBlueLight = Color(0xFFE0F7FA)
    val Purple = Color(0xFF7C3AED)
    val PurpleLight = Color(0xFFEDE9FE)
    val Teal = Color(0xFF0D9488)
    val TealLight = Color(0xFFCCFBF1)
    val SunnyGold = Color(0xFFF59E0B)
    val SunnyGoldLight = Color(0xFFFEF3C7)
    val MeadowGreen = Color(0xFF16A34A)
    val MeadowGreenLight = Color(0xFFDCFCE7)
    val WarmOrange = Color(0xFFEA580C)
    val WarmOrangeLight = Color(0xFFFFEDD5)
    val BerryPink = Color(0xFFF43F5E)
    val BerryPinkLight = Color(0xFFFFE4E6)
    val Coral = Color(0xFFEF4444)
    val CoralLight = Color(0xFFFEE2E2)
    val CloudBg = Color(0xFFF7FBFD)
    val CardWhite = Color(0xFFFFFFFF)
    val InkDark = Color(0xFF0F172A)
    val InkMuted = Color(0xFF475569)
    val TextSecondary = Color(0xFF64748B)
    val BorderSoft = Color(0xFFE2E8F0)
}

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

val NunitoFamily = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

private val LightColorScheme = lightColorScheme(
    primary = PetalColors.SkyBlue,
    onPrimary = Color.White,
    primaryContainer = PetalColors.SkyBlueLight,
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = PetalColors.Purple,
    onSecondary = Color.White,
    secondaryContainer = PetalColors.PurpleLight,
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = PetalColors.Teal,
    onTertiary = Color.White,
    tertiaryContainer = PetalColors.TealLight,
    onTertiaryContainer = Color(0xFF115E59),
    background = PetalColors.CloudBg,
    onBackground = PetalColors.InkDark,
    surface = PetalColors.CardWhite,
    onSurface = PetalColors.InkDark,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = PetalColors.InkMuted,
    outline = Color(0xFFCBD5E1),
    outlineVariant = PetalColors.BorderSoft,
    error = PetalColors.WarmOrange,
    onError = Color.White,
    errorContainer = PetalColors.WarmOrangeLight,
    onErrorContainer = Color(0xFF9A3412),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF075985),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF2E1065),
    secondaryContainer = Color(0xFF5B21B6),
    onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = Color(0xFF2DD4BF),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF115E59),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF334155),
    error = Color(0xFFFB923C),
    onError = Color(0xFF431407),
    errorContainer = Color(0xFF7C2D12),
    onErrorContainer = Color(0xFFFFEDD5),
)

val LocalReduceMotion = staticCompositionLocalOf { false }

private fun buildTypography(fontFamily: FontFamily): Typography = Typography(
    displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp),
)

@Composable
fun PetalSpeakTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    isPersian: Boolean = true,
    textScaleMultiplier: Float = 1.0f,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = buildTypography(if (isPersian) VazirmatnFamily else NunitoFamily)
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = (baseDensity.fontScale * textScaleMultiplier).coerceIn(0.85f, 2.0f),
    )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            content = content,
        )
    }
}

fun parseHexColor(hex: String, fallback: Color = PetalColors.SkyBlue): Color {
    return runCatching {
        val cleaned = hex.removePrefix("#")
        val value = cleaned.toLong(16)
        if (cleaned.length == 6) Color(0xFF000000L or value) else Color(value)
    }.getOrDefault(fallback)
}
