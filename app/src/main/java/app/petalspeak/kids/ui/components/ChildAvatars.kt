package app.petalspeak.kids.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.localization.tr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class ChildAvatarSpec(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val bgColor: Color,
    val ringColor: Color,
)

val childAvatarCatalog: List<ChildAvatarSpec> = listOf(
    ChildAvatarSpec(0, "روباه کوچولو", "Foxy", Color(0xFFFFEDD5), Color(0xFFF97316)),
    ChildAvatarSpec(1, "خرگوش", "Bunny", Color(0xFFE0F2FE), Color(0xFF0EA5E9)),
    ChildAvatarSpec(2, "پاندا", "Panda", Color(0xFFCCFBF1), Color(0xFF0D9488)),
    ChildAvatarSpec(3, "شیر کوچولو", "Leo", Color(0xFFFEF3C7), Color(0xFFF59E0B)),
    ChildAvatarSpec(4, "پیشی", "Kitty", Color(0xFFFCE7F3), Color(0xFFEC4899)),
    ChildAvatarSpec(5, "خرس کوچولو", "Teddy", Color(0xFFDCFCE7), Color(0xFF16A34A)),
)

/**
 * Real original vector-illustrated animal avatars for kids — replacing plain single-letter circles!
 */
@Composable
fun ChildAvatarIllustration(
    avatarId: Int,
    sizeDp: Int = 54,
    modifier: Modifier = Modifier,
) {
    val spec = childAvatarCatalog[avatarId.coerceAtLeast(0) % childAvatarCatalog.size]
    val desc = tr("آواتار ${spec.nameFa}", "${spec.nameEn} avatar")

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(spec.bgColor)
            .border(2.dp, spec.ringColor.copy(alpha = 0.45f), CircleShape)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size((sizeDp * 0.88f).dp)) {
            when (spec.id) {
                0 -> drawFoxAvatar()
                1 -> drawBunnyAvatar()
                2 -> drawPandaAvatar()
                3 -> drawLionAvatar()
                4 -> drawKittyAvatar()
                else -> drawBearAvatar()
            }
        }
    }
}

/**
 * Spacious 3x2 responsive avatar picker grid that fits cleanly on 320dp, 360dp, 412dp & tablets
 * without ever squishing or crushing circles.
 */
@Composable
fun ChildAvatarPickerGrid(
    selectedAvatarId: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = childAvatarCatalog.chunked(3)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { spec ->
                    val selected = selectedAvatarId % childAvatarCatalog.size == spec.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) spec.bgColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
                            )
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) spec.ringColor else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(18.dp),
                            )
                            .clickable { onSelect(spec.id) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                ChildAvatarIllustration(
                                    avatarId = spec.id,
                                    sizeDp = 52,
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(spec.ringColor)
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = tr(spec.nameFa, spec.nameEn),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selected) spec.ringColor else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawCuteEyesAndSmile(
    cx: Float,
    eyeY: Float,
    eyeDx: Float,
    eyeR: Float,
    noseY: Float,
    noseColor: Color = Color(0xFF1E293B),
    cheekColor: Color = Color(0xFFFB7185).copy(alpha = 0.45f),
) {
    val ink = Color(0xFF1E1B4B)
    // Eyes
    drawCircle(ink, radius = eyeR, center = Offset(cx - eyeDx, eyeY))
    drawCircle(ink, radius = eyeR, center = Offset(cx + eyeDx, eyeY))
    drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx - eyeDx + eyeR * 0.25f, eyeY - eyeR * 0.28f))
    drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx + eyeDx + eyeR * 0.25f, eyeY - eyeR * 0.28f))
    // Rosy cheeks
    drawOval(cheekColor, Offset(cx - eyeDx * 1.55f, eyeY + eyeR * 1.0f), Size(eyeR * 1.9f, eyeR * 1.1f))
    drawOval(cheekColor, Offset(cx + eyeDx * 0.72f, eyeY + eyeR * 1.0f), Size(eyeR * 1.9f, eyeR * 1.1f))
    // Nose
    drawOval(noseColor, Offset(cx - eyeR * 0.75f, noseY - eyeR * 0.45f), Size(eyeR * 1.5f, eyeR * 1.0f))
    // Smile
    drawArc(
        color = ink,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - eyeR * 1.5f, noseY + eyeR * 0.2f),
        size = Size(eyeR * 3.0f, eyeR * 1.7f),
        style = Stroke(width = size.width * 0.036f, cap = StrokeCap.Round),
    )
}

// 0. Cute Orange Fox (روباه کوچولو)
private fun DrawScope.drawFoxAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val orange = Color(0xFFEA580C)
    val brightOrange = Color(0xFFFB923C)
    val cream = Color(0xFFFFF7ED)

    // Pointed ears
    val leftEar = Path().apply {
        moveTo(w * 0.16f, h * 0.44f); lineTo(w * 0.22f, h * 0.10f); lineTo(w * 0.44f, h * 0.30f); close()
    }
    val rightEar = Path().apply {
        moveTo(w * 0.84f, h * 0.44f); lineTo(w * 0.78f, h * 0.10f); lineTo(w * 0.56f, h * 0.30f); close()
    }
    drawPath(leftEar, orange)
    drawPath(rightEar, orange)

    // Inner cream ears
    val leftInner = Path().apply {
        moveTo(w * 0.22f, h * 0.40f); lineTo(w * 0.25f, h * 0.19f); lineTo(w * 0.38f, h * 0.32f); close()
    }
    val rightInner = Path().apply {
        moveTo(w * 0.78f, h * 0.40f); lineTo(w * 0.75f, h * 0.19f); lineTo(w * 0.62f, h * 0.32f); close()
    }
    drawPath(leftInner, cream)
    drawPath(rightInner, cream)

    // Head
    drawOval(brightOrange, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.64f))
    // White-cream fox cheek fur
    drawOval(cream, Offset(w * 0.16f, h * 0.52f), Size(w * 0.34f, h * 0.32f))
    drawOval(cream, Offset(w * 0.50f, h * 0.52f), Size(w * 0.34f, h * 0.32f))
    drawOval(cream, Offset(w * 0.30f, h * 0.56f), Size(w * 0.40f, h * 0.32f))

    drawCuteEyesAndSmile(cx, h * 0.50f, w * 0.14f, w * 0.055f, h * 0.64f)
}

// 1. Cute White Bunny (خرگوش)
private fun DrawScope.drawBunnyAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val fur = Color(0xFFFFFFFF)
    val shadow = Color(0xFFE2E8F0)
    val earPink = Color(0xFFF9A8D4)

    // Tall bunny ears
    drawOval(shadow, Offset(w * 0.24f, h * 0.04f), Size(w * 0.20f, h * 0.48f))
    drawOval(fur, Offset(w * 0.25f, h * 0.05f), Size(w * 0.18f, h * 0.45f))
    drawOval(earPink, Offset(w * 0.29f, h * 0.11f), Size(w * 0.10f, h * 0.32f))

    drawOval(shadow, Offset(w * 0.56f, h * 0.04f), Size(w * 0.20f, h * 0.48f))
    drawOval(fur, Offset(w * 0.57f, h * 0.05f), Size(w * 0.18f, h * 0.45f))
    drawOval(earPink, Offset(w * 0.61f, h * 0.11f), Size(w * 0.10f, h * 0.32f))

    // Fluffy head
    drawOval(shadow, Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.56f))
    drawOval(fur, Offset(w * 0.18f, h * 0.35f), Size(w * 0.64f, h * 0.53f))

    drawCuteEyesAndSmile(cx, h * 0.58f, w * 0.14f, w * 0.054f, h * 0.68f, noseColor = Color(0xFFF472B6))
}

// 2. Friendly Panda (پاندا)
private fun DrawScope.drawPandaAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val charcoal = Color(0xFF1E293B)

    // Round black ears
    drawCircle(charcoal, w * 0.13f, Offset(w * 0.23f, h * 0.26f))
    drawCircle(charcoal, w * 0.13f, Offset(w * 0.77f, h * 0.26f))
    // White head
    drawOval(Color(0xFFE2E8F0), Offset(w * 0.14f, h * 0.23f), Size(w * 0.72f, h * 0.64f))
    drawOval(Color.White, Offset(w * 0.16f, h * 0.24f), Size(w * 0.68f, h * 0.61f))
    // Classic panda dark eye patches
    drawOval(charcoal, Offset(w * 0.22f, h * 0.40f), Size(w * 0.22f, h * 0.20f))
    drawOval(charcoal, Offset(w * 0.56f, h * 0.40f), Size(w * 0.22f, h * 0.20f))
    // Sparkling eyes inside patches
    drawCircle(Color.White, w * 0.048f, Offset(w * 0.34f, h * 0.49f))
    drawCircle(Color.White, w * 0.048f, Offset(w * 0.66f, h * 0.49f))
    drawCircle(charcoal, w * 0.026f, Offset(w * 0.345f, h * 0.495f))
    drawCircle(charcoal, w * 0.026f, Offset(w * 0.655f, h * 0.495f))
    // Cheeks, nose & smile
    drawOval(Color(0xFFFB7185).copy(alpha = 0.45f), Offset(w * 0.20f, h * 0.61f), Size(w * 0.13f, h * 0.07f))
    drawOval(Color(0xFFFB7185).copy(alpha = 0.45f), Offset(w * 0.67f, h * 0.61f), Size(w * 0.13f, h * 0.07f))
    drawOval(charcoal, Offset(cx - w * 0.06f, h * 0.60f), Size(w * 0.12f, h * 0.08f))
    drawArc(
        color = charcoal,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.09f, h * 0.65f),
        size = Size(w * 0.18f, h * 0.11f),
        style = Stroke(width = w * 0.036f, cap = StrokeCap.Round),
    )
}

// 3. Cheerful Golden Lion Cub (شیر کوچولو)
private fun DrawScope.drawLionAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.54f
    val mane = Color(0xFFD97706)
    val face = Color(0xFFFCD34D)
    val snout = Color(0xFFFEF3C7)

    // Scalloped fluffy mane ring
    for (i in 0 until 10) {
        val ang = i * (2.0 * PI / 10.0)
        val mx = cx + (w * 0.31f) * cos(ang).toFloat()
        val my = cy + (h * 0.31f) * sin(ang).toFloat()
        drawCircle(mane, radius = w * 0.145f, center = Offset(mx, my))
    }
    // Round ears
    drawCircle(face, w * 0.10f, Offset(w * 0.26f, h * 0.29f))
    drawCircle(face, w * 0.10f, Offset(w * 0.74f, h * 0.29f))
    // Golden face
    drawCircle(face, w * 0.29f, Offset(cx, cy))
    // Cream snout
    drawOval(snout, Offset(cx - w * 0.14f, cy + h * 0.02f), Size(w * 0.28f, h * 0.18f))

    drawCuteEyesAndSmile(cx, cy - h * 0.04f, w * 0.12f, w * 0.048f, cy + h * 0.07f, noseColor = Color(0xFF92400E))
}

// 4. Sweet Pink Kitty (پیشی)
private fun DrawScope.drawKittyAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val fur = Color(0xFFFDA4AF)
    val lightFur = Color(0xFFFFE4E6)
    val earDeep = Color(0xFFF43F5E)

    // Pointed cat ears
    val lEar = Path().apply {
        moveTo(w * 0.17f, h * 0.44f); lineTo(w * 0.22f, h * 0.12f); lineTo(w * 0.44f, h * 0.29f); close()
    }
    val rEar = Path().apply {
        moveTo(w * 0.83f, h * 0.44f); lineTo(w * 0.78f, h * 0.12f); lineTo(w * 0.56f, h * 0.29f); close()
    }
    drawPath(lEar, fur)
    drawPath(rEar, fur)

    val lIn = Path().apply {
        moveTo(w * 0.23f, h * 0.40f); lineTo(w * 0.26f, h * 0.21f); lineTo(w * 0.39f, h * 0.31f); close()
    }
    val rIn = Path().apply {
        moveTo(w * 0.77f, h * 0.40f); lineTo(w * 0.74f, h * 0.21f); lineTo(w * 0.61f, h * 0.31f); close()
    }
    drawPath(lIn, earDeep.copy(alpha = 0.45f))
    drawPath(rIn, earDeep.copy(alpha = 0.45f))

    // Round kitten head
    drawOval(fur, Offset(w * 0.15f, h * 0.25f), Size(w * 0.70f, h * 0.62f))
    drawOval(lightFur, Offset(w * 0.27f, h * 0.54f), Size(w * 0.46f, h * 0.28f))

    // Cute whiskers
    val whiskerColor = Color(0xFF9F1239).copy(alpha = 0.55f)
    val strokeW = w * 0.025f
    drawLine(whiskerColor, Offset(w * 0.09f, h * 0.58f), Offset(w * 0.25f, h * 0.60f), strokeW, StrokeCap.Round)
    drawLine(whiskerColor, Offset(w * 0.10f, h * 0.67f), Offset(w * 0.25f, h * 0.65f), strokeW, StrokeCap.Round)
    drawLine(whiskerColor, Offset(w * 0.91f, h * 0.58f), Offset(w * 0.75f, h * 0.60f), strokeW, StrokeCap.Round)
    drawLine(whiskerColor, Offset(w * 0.90f, h * 0.67f), Offset(w * 0.75f, h * 0.65f), strokeW, StrokeCap.Round)

    drawCuteEyesAndSmile(cx, h * 0.50f, w * 0.14f, w * 0.052f, h * 0.62f, noseColor = Color(0xFFE11D48))
}

// 5. Cozy Honey Bear Cub (خرس کوچولو)
private fun DrawScope.drawBearAvatar() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val brown = Color(0xFFB45309)
    val warmTan = Color(0xFFD97706)
    val snout = Color(0xFFFDE68A)

    // Round bear ears
    drawCircle(brown, w * 0.14f, Offset(w * 0.24f, h * 0.27f))
    drawCircle(snout, w * 0.075f, Offset(w * 0.24f, h * 0.27f))
    drawCircle(brown, w * 0.14f, Offset(w * 0.76f, h * 0.27f))
    drawCircle(snout, w * 0.075f, Offset(w * 0.76f, h * 0.27f))

    // Cozy bear head
    drawOval(brown, Offset(w * 0.15f, h * 0.23f), Size(w * 0.70f, h * 0.64f))
    drawOval(warmTan, Offset(w * 0.18f, h * 0.25f), Size(w * 0.64f, h * 0.58f))
    // Soft golden muzzle
    drawOval(snout, Offset(cx - w * 0.17f, h * 0.54f), Size(w * 0.34f, h * 0.24f))

    drawCuteEyesAndSmile(cx, h * 0.49f, w * 0.14f, w * 0.052f, h * 0.61f, noseColor = Color(0xFF451A03))
}
