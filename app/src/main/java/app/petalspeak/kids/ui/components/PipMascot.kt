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
 * 10 distinct emotional states for Pip the Little Owl (پیپ),
 * our original PetalSpeak Kids mascot.
 */
enum class PipEmotion {
    HAPPY,           // 1. خوشحال
    EXCITED,         // 2. هیجان‌زده
    THINKING,        // 3. در حال فکر کردن
    TEACHING,        // 4. در حال توضیح دادن
    LISTENING,       // 5. در حال گوش دادن
    SURPRISED,       // 6. شگفت‌زده
    ENCOURAGING,     // 7. تشویق‌کننده بعد از خطا
    CELEBRATING,     // 8. جشن گرفتن موفقیت
    FRIENDLY_HINT,   // 9. راهنمایی دوستانه
    CONGRATULATIONS, // 10. تبریک پایان درس یا آزمون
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
        val transition = rememberInfiniteTransition(label = "pipBob")
        val value by transition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pipY",
        )
        value
    }

    val desc = tr(
        fa = when (emotion) {
            PipEmotion.HAPPY -> "پیپ، جغد کوچولو خوشحال است"
            PipEmotion.EXCITED -> "پیپ هیجان‌زده است"
            PipEmotion.THINKING -> "پیپ در حال فکر کردن است"
            PipEmotion.TEACHING -> "پیپ در حال آموزش دادن است"
            PipEmotion.LISTENING -> "پیپ با دقت گوش می‌دهد"
            PipEmotion.SURPRISED -> "پیپ شگفت‌زده است"
            PipEmotion.ENCOURAGING -> "پیپ تو را تشویق می‌کند"
            PipEmotion.CELEBRATING -> "پیپ موفقیتت را جشن می‌گیرد"
            PipEmotion.FRIENDLY_HINT -> "پیپ یک راهنمایی دوستانه دارد"
            PipEmotion.CONGRATULATIONS -> "پیپ به تو تبریک می‌گوید"
        },
        en = "Pip the little owl is ${emotion.name.lowercase().replace('_', ' ')}",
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
        val cx = w / 2f
        val cy = h * 0.54f
        val bodyR = w * 0.34f

        val bodyColor = Color(0xFF8B5CF6)
        val wingColor = Color(0xFF6D28D9)
        val bellyColor = Color(0xFFEDE9FE)
        val beakColor = Color(0xFFF59E0B)
        val leafGreen = Color(0xFF22C55E)
        val leafDark = Color(0xFF16A34A)
        val cheekPink = Color(0xFFF472B6).copy(alpha = 0.55f)
        val inkColor = Color(0xFF1E1B4B)

        // Soft aura behind Pip for celebratory states
        if (emotion in listOf(PipEmotion.CELEBRATING, PipEmotion.CONGRATULATIONS, PipEmotion.EXCITED)) {
            drawCircle(
                color = PetalColors.SunnyGold.copy(alpha = 0.22f),
                radius = w * 0.46f,
                center = Offset(cx, cy),
            )
        }

        // Little feet
        drawOval(
            color = beakColor,
            topLeft = Offset(cx - bodyR * 0.55f, cy + bodyR * 0.85f),
            size = Size(bodyR * 0.42f, bodyR * 0.22f),
        )
        drawOval(
            color = beakColor,
            topLeft = Offset(cx + bodyR * 0.13f, cy + bodyR * 0.85f),
            size = Size(bodyR * 0.42f, bodyR * 0.22f),
        )

        // Wings (pose changes with emotion!)
        val leftWingUp = emotion in listOf(PipEmotion.EXCITED, PipEmotion.CELEBRATING, PipEmotion.CONGRATULATIONS, PipEmotion.SURPRISED)
        val rightWingPointer = emotion in listOf(PipEmotion.TEACHING, PipEmotion.FRIENDLY_HINT, PipEmotion.EXCITED, PipEmotion.CELEBRATING, PipEmotion.CONGRATULATIONS)

        drawOval(
            color = wingColor,
            topLeft = Offset(
                cx - bodyR * 1.24f,
                if (leftWingUp) cy - bodyR * 0.55f else cy - bodyR * 0.12f,
            ),
            size = Size(bodyR * 0.52f, bodyR * 0.88f),
        )
        drawOval(
            color = wingColor,
            topLeft = Offset(
                cx + bodyR * 0.72f,
                if (rightWingPointer) cy - bodyR * 0.55f else cy - bodyR * 0.12f,
            ),
            size = Size(bodyR * 0.52f, bodyR * 0.88f),
        )

        // Owl ear tufts
        val leftTuft = Path().apply {
            moveTo(cx - bodyR * 0.68f, cy - bodyR * 0.55f)
            lineTo(cx - bodyR * 0.90f, cy - bodyR * 1.10f)
            lineTo(cx - bodyR * 0.22f, cy - bodyR * 0.82f)
            close()
        }
        val rightTuft = Path().apply {
            moveTo(cx + bodyR * 0.68f, cy - bodyR * 0.55f)
            lineTo(cx + bodyR * 0.90f, cy - bodyR * 1.10f)
            lineTo(cx + bodyR * 0.22f, cy - bodyR * 0.82f)
            close()
        }
        drawPath(leftTuft, color = wingColor)
        drawPath(rightTuft, color = wingColor)

        // Main owl body
        drawOval(
            color = bodyColor,
            topLeft = Offset(cx - bodyR, cy - bodyR * 0.96f),
            size = Size(bodyR * 2f, bodyR * 1.96f),
        )

        // Soft lavender belly
        drawOval(
            color = bellyColor,
            topLeft = Offset(cx - bodyR * 0.68f, cy - bodyR * 0.10f),
            size = Size(bodyR * 1.36f, bodyR * 1.02f),
        )

        // Sprouting green leaves on top of Pip's head (PetalSpeak brand emblem!)
        drawOval(
            color = leafGreen,
            topLeft = Offset(cx - bodyR * 0.42f, cy - bodyR * 1.34f),
            size = Size(bodyR * 0.42f, bodyR * 0.28f),
        )
        drawOval(
            color = leafDark,
            topLeft = Offset(cx, cy - bodyR * 1.38f),
            size = Size(bodyR * 0.44f, bodyR * 0.30f),
        )

        // White eye patches
        val eyeY = cy - bodyR * 0.28f
        val eyeOffset = bodyR * 0.36f
        val eyeWhiteR = bodyR * 0.32f
        drawCircle(Color.White, radius = eyeWhiteR, center = Offset(cx - eyeOffset, eyeY))
        drawCircle(Color.White, radius = eyeWhiteR, center = Offset(cx + eyeOffset, eyeY))

        // Eyes by emotion
        val pupilR = when (emotion) {
            PipEmotion.SURPRISED -> eyeWhiteR * 0.42f
            PipEmotion.EXCITED, PipEmotion.CELEBRATING -> eyeWhiteR * 0.60f
            else -> eyeWhiteR * 0.52f
        }
        val pupilShiftX = if (emotion == PipEmotion.THINKING) eyeWhiteR * 0.22f else 0f
        val pupilShiftY = if (emotion == PipEmotion.THINKING) -eyeWhiteR * 0.18f else 0f

        if (emotion == PipEmotion.HAPPY || emotion == PipEmotion.CONGRATULATIONS || emotion == PipEmotion.ENCOURAGING) {
            // Warm smiling eyes
            drawCircle(inkColor, radius = pupilR, center = Offset(cx - eyeOffset, eyeY))
            drawCircle(inkColor, radius = pupilR, center = Offset(cx + eyeOffset, eyeY))
            drawCircle(Color.White, radius = pupilR * 0.34f, center = Offset(cx - eyeOffset - pupilR * 0.25f, eyeY - pupilR * 0.25f))
            drawCircle(Color.White, radius = pupilR * 0.34f, center = Offset(cx + eyeOffset - pupilR * 0.25f, eyeY - pupilR * 0.25f))
        } else if (emotion == PipEmotion.CELEBRATING) {
            // Joyful arched happy eyes ^ ^
            val stroke = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
            drawArc(
                color = inkColor,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - eyeOffset - pupilR, eyeY - pupilR * 0.6f),
                size = Size(pupilR * 2f, pupilR * 1.6f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx + eyeOffset - pupilR, eyeY - pupilR * 0.6f),
                size = Size(pupilR * 2f, pupilR * 1.6f),
                style = stroke,
            )
        } else {
            drawCircle(inkColor, radius = pupilR, center = Offset(cx - eyeOffset + pupilShiftX, eyeY + pupilShiftY))
            drawCircle(inkColor, radius = pupilR, center = Offset(cx + eyeOffset + pupilShiftX, eyeY + pupilShiftY))
            drawCircle(Color.White, radius = pupilR * 0.35f, center = Offset(cx - eyeOffset + pupilShiftX - pupilR * 0.2f, eyeY + pupilShiftY - pupilR * 0.2f))
            drawCircle(Color.White, radius = pupilR * 0.35f, center = Offset(cx + eyeOffset + pupilShiftX - pupilR * 0.2f, eyeY + pupilShiftY - pupilR * 0.2f))
        }

        // Rosy cheeks
        drawOval(
            color = cheekPink,
            topLeft = Offset(cx - bodyR * 0.78f, cy + bodyR * 0.02f),
            size = Size(bodyR * 0.28f, bodyR * 0.16f),
        )
        drawOval(
            color = cheekPink,
            topLeft = Offset(cx + bodyR * 0.50f, cy + bodyR * 0.02f),
            size = Size(bodyR * 0.28f, bodyR * 0.16f),
        )

        // Cute golden beak
        val beak = Path().apply {
            moveTo(cx - bodyR * 0.16f, cy - bodyR * 0.04f)
            lineTo(cx + bodyR * 0.16f, cy - bodyR * 0.04f)
            lineTo(cx, cy + bodyR * 0.22f)
            close()
        }
        drawPath(beak, color = beakColor)

        // Emotion props!
        when (emotion) {
            PipEmotion.TEACHING -> {
                // Tiny round glasses
                val glassStroke = Stroke(width = w * 0.026f)
                drawCircle(Color(0xFF0284C7), radius = eyeWhiteR * 1.05f, center = Offset(cx - eyeOffset, eyeY), style = glassStroke)
                drawCircle(Color(0xFF0284C7), radius = eyeWhiteR * 1.05f, center = Offset(cx + eyeOffset, eyeY), style = glassStroke)
                drawLine(Color(0xFF0284C7), Offset(cx - eyeOffset + eyeWhiteR, eyeY), Offset(cx + eyeOffset - eyeWhiteR, eyeY), strokeWidth = w * 0.026f)
            }
            PipEmotion.LISTENING -> {
                // Sound wave arcs on the right
                val waveStroke = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                drawArc(PetalColors.SkyBlue, -40f, 80f, false, Offset(cx + bodyR * 0.85f, eyeY - bodyR * 0.3f), Size(bodyR * 0.45f, bodyR * 0.6f), style = waveStroke)
                drawArc(PetalColors.Teal, -45f, 90f, false, Offset(cx + bodyR * 1.02f, eyeY - bodyR * 0.45f), Size(bodyR * 0.55f, bodyR * 0.9f), style = waveStroke)
            }
            PipEmotion.THINKING -> {
                // Thought bubbles
                drawCircle(PetalColors.SkyBlueLight, radius = w * 0.035f, center = Offset(cx + bodyR * 0.92f, cy - bodyR * 0.72f))
                drawCircle(PetalColors.SkyBlue, radius = w * 0.055f, center = Offset(cx + bodyR * 1.12f, cy - bodyR * 1.02f))
            }
            PipEmotion.FRIENDLY_HINT -> {
                // Glowing golden lightbulb spark
                drawCircle(PetalColors.SunnyGold, radius = w * 0.075f, center = Offset(cx + bodyR * 0.95f, cy - bodyR * 0.92f))
                drawCircle(Color.White, radius = w * 0.03f, center = Offset(cx + bodyR * 0.93f, cy - bodyR * 0.94f))
            }
            PipEmotion.CONGRATULATIONS -> {
                // Little golden crown
                val crown = Path().apply {
                    moveTo(cx - bodyR * 0.45f, cy - bodyR * 0.92f)
                    lineTo(cx - bodyR * 0.35f, cy - bodyR * 1.32f)
                    lineTo(cx - bodyR * 0.12f, cy - bodyR * 1.08f)
                    lineTo(cx, cy - bodyR * 1.40f)
                    lineTo(cx + bodyR * 0.12f, cy - bodyR * 1.08f)
                    lineTo(cx + bodyR * 0.35f, cy - bodyR * 1.32f)
                    lineTo(cx + bodyR * 0.45f, cy - bodyR * 0.92f)
                    close()
                }
                drawPath(crown, color = PetalColors.SunnyGold)
            }
            PipEmotion.CELEBRATING, PipEmotion.EXCITED -> {
                // Confetti dots
                drawCircle(PetalColors.SunnyGold, radius = w * 0.04f, center = Offset(cx - bodyR * 1.1f, cy - bodyR * 0.95f))
                drawCircle(PetalColors.BerryPink, radius = w * 0.035f, center = Offset(cx + bodyR * 1.12f, cy - bodyR * 0.85f))
                drawCircle(PetalColors.Teal, radius = w * 0.03f, center = Offset(cx + bodyR * 0.98f, cy - bodyR * 1.25f))
            }
            PipEmotion.ENCOURAGING -> {
                // Little caring heart badge
                drawRoundRect(
                    color = PetalColors.BerryPink,
                    topLeft = Offset(cx + bodyR * 0.82f, cy - bodyR * 0.95f),
                    size = Size(w * 0.13f, w * 0.13f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                )
            }
            PipEmotion.SURPRISED -> {
                // Little exclamation spark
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
