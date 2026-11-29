package app.petalspeak.kids.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.localization.tr
import app.petalspeak.kids.core.theme.LocalReduceMotion
import app.petalspeak.kids.core.theme.PetalColors

/**
 * 10 distinct joyful emotional states for Zino the Explorer Songbird (زینو),
 * the official Zabanino (زبانینو) mascot matching the app launcher icon.
 */
enum class PipEmotion {
    HAPPY,           // 1. Happy
    EXCITED,         // 2. Excited
    THINKING,        // 3. Thinking
    TEACHING,        // 4. Teaching
    LISTENING,       // 5. Listening
    SURPRISED,       // 6. Surprised
    ENCOURAGING,     // 7. Encouraging after mistake
    CELEBRATING,     // 8. Celebrating success
    FRIENDLY_HINT,   // 9. Friendly hint
    CONGRATULATIONS, // 10. Lesson or quiz completion congratulations
}

@Composable
fun PipMascot(
    emotion: PipEmotion = PipEmotion.HAPPY,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val bobOffset = if (reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "pipoBob")
        val value by transition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1350, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pipoY",
        )
        value
    }

    val desc = tr(
        fa = when (emotion) {
            PipEmotion.HAPPY -> "زینو، پرنده کاوشگر زبانینو خوشحال است"
            PipEmotion.EXCITED -> "زینو هیجان‌زده است"
            PipEmotion.THINKING -> "زینو در حال فکر کردن است"
            PipEmotion.TEACHING -> "زینو در حال آموزش دادن است"
            PipEmotion.LISTENING -> "زینو با دقت گوش می‌دهد"
            PipEmotion.SURPRISED -> "زینو شگفت‌زده است"
            PipEmotion.ENCOURAGING -> "زینو تو را تشویق می‌کند"
            PipEmotion.CELEBRATING -> "زینو موفقیتت را جشن می‌گیرد"
            PipEmotion.FRIENDLY_HINT -> "زینو یک راهنمایی دوستانه دارد"
            PipEmotion.CONGRATULATIONS -> "زینو به تو تبریک می‌گوید"
        },
        en = "Zino the explorer songbird is ${emotion.name.lowercase().replace('_', ' ')}",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = desc }
            .graphicsLayer {
                translationY = bobOffset
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val cy = h * 0.56f
        val bodyR = w * 0.33f

        val goldOuter = Color(0xFFF59E0B)
        val goldBody = Color(0xFFFBBF24)
        val goldShine = Color(0xFFFEF08A).copy(alpha = 0.45f)
        val creamBelly = Color(0xFFFFFBEB)
        val wingDark = Color(0xFF0EA5E9)
        val wingLight = Color(0xFF38BDF8)
        val beakDark = Color(0xFFEA580C)
        val beakLight = Color(0xFFFB923C)
        val crestMint = Color(0xFF34D399)
        val crestCoral = Color(0xFFFB7185)
        val crestOrange = Color(0xFFF97316)
        val cheekPink = Color(0xFFFB7185).copy(alpha = 0.52f)
        val inkColor = Color(0xFF1E1B4B)

        // Radiant celebration halo
        if (emotion in listOf(PipEmotion.CELEBRATING, PipEmotion.CONGRATULATIONS, PipEmotion.EXCITED)) {
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.20f),
                radius = w * 0.47f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = PetalColors.SunnyGold.copy(alpha = 0.16f),
                radius = w * 0.39f,
                center = Offset(cx, cy),
            )
        }

        // Cute little orange feet
        drawOval(
            color = beakDark,
            topLeft = Offset(cx - bodyR * 0.52f, cy + bodyR * 0.84f),
            size = Size(bodyR * 0.38f, bodyR * 0.20f),
        )
        drawOval(
            color = beakDark,
            topLeft = Offset(cx + bodyR * 0.14f, cy + bodyR * 0.84f),
            size = Size(bodyR * 0.38f, bodyR * 0.20f),
        )

        // Joyful rainbow 3-feather crest on head
        rotate(degrees = -26f, pivot = Offset(cx - bodyR * 0.34f, cy - bodyR * 1.05f)) {
            drawOval(
                color = crestMint,
                topLeft = Offset(cx - bodyR * 0.52f, cy - bodyR * 1.38f),
                size = Size(bodyR * 0.36f, bodyR * 0.62f),
            )
        }
        rotate(degrees = -2f, pivot = Offset(cx, cy - bodyR * 1.15f)) {
            drawOval(
                color = crestCoral,
                topLeft = Offset(cx - bodyR * 0.20f, cy - bodyR * 1.50f),
                size = Size(bodyR * 0.40f, bodyR * 0.72f),
            )
        }
        rotate(degrees = 24f, pivot = Offset(cx + bodyR * 0.32f, cy - bodyR * 1.05f)) {
            drawOval(
                color = crestOrange,
                topLeft = Offset(cx + bodyR * 0.14f, cy - bodyR * 1.38f),
                size = Size(bodyR * 0.36f, bodyR * 0.64f),
            )
        }

        // Fluttering turquoise wings (pose animates by emotion!)
        val leftWingUp = emotion in listOf(
            PipEmotion.EXCITED,
            PipEmotion.CELEBRATING,
            PipEmotion.CONGRATULATIONS,
            PipEmotion.SURPRISED,
        )
        val rightWingUp = emotion in listOf(
            PipEmotion.TEACHING,
            PipEmotion.FRIENDLY_HINT,
            PipEmotion.EXCITED,
            PipEmotion.CELEBRATING,
            PipEmotion.CONGRATULATIONS,
        )

        rotate(degrees = if (leftWingUp) 38f else 16f, pivot = Offset(cx - bodyR * 0.95f, cy)) {
            drawOval(
                color = wingDark,
                topLeft = Offset(cx - bodyR * 1.34f, if (leftWingUp) cy - bodyR * 0.58f else cy - bodyR * 0.26f),
                size = Size(bodyR * 0.62f, bodyR * 0.92f),
            )
            drawOval(
                color = wingLight,
                topLeft = Offset(cx - bodyR * 1.24f, if (leftWingUp) cy - bodyR * 0.46f else cy - bodyR * 0.14f),
                size = Size(bodyR * 0.42f, bodyR * 0.66f),
            )
        }
        rotate(degrees = if (rightWingUp) -38f else -16f, pivot = Offset(cx + bodyR * 0.95f, cy)) {
            drawOval(
                color = wingDark,
                topLeft = Offset(cx + bodyR * 0.72f, if (rightWingUp) cy - bodyR * 0.58f else cy - bodyR * 0.26f),
                size = Size(bodyR * 0.62f, bodyR * 0.92f),
            )
            drawOval(
                color = wingLight,
                topLeft = Offset(cx + bodyR * 0.82f, if (rightWingUp) cy - bodyR * 0.46f else cy - bodyR * 0.14f),
                size = Size(bodyR * 0.42f, bodyR * 0.66f),
            )
        }

        // Plump sunny-gold songbird body
        drawOval(
            color = goldOuter,
            topLeft = Offset(cx - bodyR * 1.03f, cy - bodyR * 0.96f),
            size = Size(bodyR * 2.06f, bodyR * 1.92f),
        )
        drawOval(
            color = goldBody,
            topLeft = Offset(cx - bodyR * 0.96f, cy - bodyR * 0.93f),
            size = Size(bodyR * 1.92f, bodyR * 1.80f),
        )
        // Soft sunlit forehead sheen
        drawOval(
            color = goldShine,
            topLeft = Offset(cx - bodyR * 0.72f, cy - bodyR * 0.86f),
            size = Size(bodyR * 1.44f, bodyR * 0.90f),
        )

        // Warm cream belly
        drawOval(
            color = creamBelly,
            topLeft = Offset(cx - bodyR * 0.64f, cy - bodyR * 0.04f),
            size = Size(bodyR * 1.28f, bodyR * 0.92f),
        )

        // Zino's signature Persian-Turquoise Explorer Scarf + golden pin!
        val scarfBand = Path().apply {
            moveTo(cx - bodyR * 0.82f, cy + bodyR * 0.44f)
            quadraticTo(cx, cy + bodyR * 0.78f, cx + bodyR * 0.82f, cy + bodyR * 0.44f)
            lineTo(cx + bodyR * 0.72f, cy + bodyR * 0.70f)
            quadraticTo(cx, cy + bodyR * 1.00f, cx - bodyR * 0.72f, cy + bodyR * 0.70f)
            close()
        }
        drawPath(scarfBand, color = Color(0xFF0891B2))
        val scarfTail = Path().apply {
            moveTo(cx + bodyR * 0.28f, cy + bodyR * 0.62f)
            lineTo(cx + bodyR * 0.62f, cy + bodyR * 0.54f)
            lineTo(cx + bodyR * 0.74f, cy + bodyR * 1.04f)
            lineTo(cx + bodyR * 0.40f, cy + bodyR * 1.10f)
            close()
        }
        drawPath(scarfTail, color = Color(0xFF22D3EE))
        drawCircle(
            color = Color(0xFFFDE047),
            radius = bodyR * 0.10f,
            center = Offset(cx + bodyR * 0.44f, cy + bodyR * 0.66f),
        )

        // Rosy peach cheeks
        drawOval(
            color = cheekPink,
            topLeft = Offset(cx - bodyR * 0.84f, cy + bodyR * 0.02f),
            size = Size(bodyR * 0.34f, bodyR * 0.20f),
        )
        drawOval(
            color = cheekPink,
            topLeft = Offset(cx + bodyR * 0.50f, cy + bodyR * 0.02f),
            size = Size(bodyR * 0.34f, bodyR * 0.20f),
        )

        // Big friendly eyes
        val eyeY = cy - bodyR * 0.22f
        val eyeOffset = bodyR * 0.36f
        val eyeWhiteR = bodyR * 0.31f
        drawCircle(Color.White, radius = eyeWhiteR, center = Offset(cx - eyeOffset, eyeY))
        drawCircle(Color.White, radius = eyeWhiteR, center = Offset(cx + eyeOffset, eyeY))

        val pupilR = when (emotion) {
            PipEmotion.SURPRISED -> eyeWhiteR * 0.44f
            PipEmotion.EXCITED, PipEmotion.CELEBRATING -> eyeWhiteR * 0.62f
            else -> eyeWhiteR * 0.56f
        }
        val pupilShiftX = if (emotion == PipEmotion.THINKING) eyeWhiteR * 0.20f else 0f
        val pupilShiftY = if (emotion == PipEmotion.THINKING) -eyeWhiteR * 0.16f else 0f

        if (emotion == PipEmotion.CELEBRATING) {
            // Joyful arched eyes ^ ^
            val stroke = Stroke(width = w * 0.046f, cap = StrokeCap.Round)
            drawArc(
                color = inkColor,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - eyeOffset - pupilR, eyeY - pupilR * 0.55f),
                size = Size(pupilR * 2f, pupilR * 1.5f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx + eyeOffset - pupilR, eyeY - pupilR * 0.55f),
                size = Size(pupilR * 2f, pupilR * 1.5f),
                style = stroke,
            )
        } else {
            drawCircle(inkColor, radius = pupilR, center = Offset(cx - eyeOffset + pupilShiftX, eyeY + pupilShiftY))
            drawCircle(inkColor, radius = pupilR, center = Offset(cx + eyeOffset + pupilShiftX, eyeY + pupilShiftY))
            // Primary & secondary specular catchlights
            drawCircle(Color.White, radius = pupilR * 0.34f, center = Offset(cx - eyeOffset + pupilShiftX + pupilR * 0.26f, eyeY + pupilShiftY - pupilR * 0.26f))
            drawCircle(Color.White, radius = pupilR * 0.34f, center = Offset(cx + eyeOffset + pupilShiftX + pupilR * 0.26f, eyeY + pupilShiftY - pupilR * 0.26f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = pupilR * 0.16f, center = Offset(cx - eyeOffset + pupilShiftX - pupilR * 0.28f, eyeY + pupilShiftY + pupilR * 0.26f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = pupilR * 0.16f, center = Offset(cx + eyeOffset + pupilShiftX - pupilR * 0.28f, eyeY + pupilShiftY + pupilR * 0.26f))
        }

        // Cheerful golden-orange smiling beak
        val beak = Path().apply {
            moveTo(cx - bodyR * 0.20f, cy + bodyR * 0.01f)
            lineTo(cx + bodyR * 0.20f, cy + bodyR * 0.01f)
            lineTo(cx, cy + bodyR * 0.34f)
            close()
        }
        drawPath(beak, color = beakDark)
        val upperBeak = Path().apply {
            moveTo(cx - bodyR * 0.14f, cy + bodyR * 0.03f)
            lineTo(cx + bodyR * 0.14f, cy + bodyR * 0.03f)
            lineTo(cx, cy + bodyR * 0.18f)
            close()
        }
        drawPath(upperBeak, color = beakLight)

        // Emotion props!
        when (emotion) {
            PipEmotion.TEACHING -> {
                val glassStroke = Stroke(width = w * 0.028f)
                drawCircle(Color(0xFF2563EB), radius = eyeWhiteR * 1.08f, center = Offset(cx - eyeOffset, eyeY), style = glassStroke)
                drawCircle(Color(0xFF2563EB), radius = eyeWhiteR * 1.08f, center = Offset(cx + eyeOffset, eyeY), style = glassStroke)
                drawLine(Color(0xFF2563EB), Offset(cx - eyeOffset + eyeWhiteR, eyeY), Offset(cx + eyeOffset - eyeWhiteR, eyeY), strokeWidth = w * 0.028f)
            }
            PipEmotion.LISTENING -> {
                val waveStroke = Stroke(width = w * 0.030f, cap = StrokeCap.Round)
                drawArc(PetalColors.SkyBlue, -40f, 80f, false, Offset(cx + bodyR * 0.88f, eyeY - bodyR * 0.30f), Size(bodyR * 0.44f, bodyR * 0.60f), style = waveStroke)
                drawArc(PetalColors.Teal, -45f, 90f, false, Offset(cx + bodyR * 1.06f, eyeY - bodyR * 0.44f), Size(bodyR * 0.54f, bodyR * 0.88f), style = waveStroke)
            }
            PipEmotion.THINKING -> {
                drawCircle(PetalColors.SkyBlueLight, radius = w * 0.038f, center = Offset(cx + bodyR * 0.92f, cy - bodyR * 0.72f))
                drawCircle(PetalColors.SkyBlue, radius = w * 0.058f, center = Offset(cx + bodyR * 1.12f, cy - bodyR * 1.02f))
            }
            PipEmotion.FRIENDLY_HINT -> {
                drawCircle(Color(0xFFFDE047), radius = w * 0.085f, center = Offset(cx + bodyR * 0.96f, cy - bodyR * 0.90f))
                drawCircle(Color.White, radius = w * 0.034f, center = Offset(cx + bodyR * 0.94f, cy - bodyR * 0.93f))
            }
            PipEmotion.CONGRATULATIONS -> {
                val crown = Path().apply {
                    moveTo(cx - bodyR * 0.42f, cy - bodyR * 0.92f)
                    lineTo(cx - bodyR * 0.34f, cy - bodyR * 1.32f)
                    lineTo(cx - bodyR * 0.12f, cy - bodyR * 1.08f)
                    lineTo(cx, cy - bodyR * 1.40f)
                    lineTo(cx + bodyR * 0.12f, cy - bodyR * 1.08f)
                    lineTo(cx + bodyR * 0.34f, cy - bodyR * 1.32f)
                    lineTo(cx + bodyR * 0.42f, cy - bodyR * 0.92f)
                    close()
                }
                drawPath(crown, color = Color(0xFFFACC15))
            }
            PipEmotion.CELEBRATING, PipEmotion.EXCITED -> {
                drawCircle(Color(0xFFFDE047), radius = w * 0.042f, center = Offset(cx - bodyR * 1.12f, cy - bodyR * 0.92f))
                drawCircle(PetalColors.BerryPink, radius = w * 0.038f, center = Offset(cx + bodyR * 1.12f, cy - bodyR * 0.85f))
                drawCircle(PetalColors.Teal, radius = w * 0.032f, center = Offset(cx + bodyR * 0.96f, cy - bodyR * 1.24f))
            }
            PipEmotion.ENCOURAGING -> {
                drawRoundRect(
                    color = PetalColors.BerryPink,
                    topLeft = Offset(cx + bodyR * 0.82f, cy - bodyR * 0.95f),
                    size = Size(w * 0.13f, w * 0.13f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                )
            }
            PipEmotion.SURPRISED -> {
                drawLine(PetalColors.WarmOrange, Offset(cx + bodyR * 1.0f, cy - bodyR * 1.25f), Offset(cx + bodyR * 1.0f, cy - bodyR * 0.92f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawCircle(PetalColors.WarmOrange, radius = w * 0.026f, center = Offset(cx + bodyR * 1.0f, cy - bodyR * 0.78f))
            }
            PipEmotion.HAPPY -> Unit
        }
    }
}

@Composable
fun PipSpeechCard(
    emotion: PipEmotion,
    messageFa: String,
    messageEn: String,
    englishSubtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
            .border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PipMascot(emotion = emotion, size = 64.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = tr(messageFa, messageEn),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!englishSubtitle.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    EnglishText(
                        text = englishSubtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
