package app.zabanino.kids.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Dedicated illustrations (Catalog B):
 * Body Parts & Sizes, Clothes & Adjectives, Home Rooms & Furniture, Home Activities.
 */
internal fun DrawScope.drawCatalogBIllustration(key: String, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f
    val skin = Color(0xFFFED7AA)
    val skinShade = Color(0xFFFDBA74)

    when (key) {
        // ---- BODY PARTS (each body part unmistakably distinct!) ----
        "head" -> {
            drawKidFace(cx, h * 0.50f, w * 0.32f)
        }

        "eye" -> {
            val almond = Path().apply {
                moveTo(w * 0.10f, cy)
                quadraticTo(cx, h * 0.16f, w * 0.90f, cy)
                quadraticTo(cx, h * 0.84f, w * 0.10f, cy)
                close()
            }
            drawPath(almond, Color.White)
            drawPath(almond, Color(0xFF0F172A), style = Stroke(w * 0.045f))
            drawCircle(Color(0xFF0284C7), w * 0.19f, Offset(cx, cy))
            drawCircle(Color(0xFF0F172A), w * 0.10f, Offset(cx, cy))
            drawCircle(Color.White, w * 0.045f, Offset(cx - w * 0.05f, cy - h * 0.05f))
        }

        "ear" -> {
            drawArc(skin, -110f, 220f, true, Offset(w * 0.24f, h * 0.14f), Size(w * 0.50f, h * 0.72f))
            drawArc(Color(0xFFC2410C), -105f, 210f, false, Offset(w * 0.24f, h * 0.14f), Size(w * 0.50f, h * 0.72f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
            drawArc(Color(0xFFEA580C), -90f, 180f, false, Offset(w * 0.34f, h * 0.28f), Size(w * 0.28f, h * 0.42f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
        }

        "nose" -> {
            // Show the nose in context on a friendly face, with a clear highlighted bridge and nostrils.
            val faceRadius = w * 0.34f
            drawKidFace(cx, cy, faceRadius, skin = skin)
            val noseCenter = Offset(cx, cy + faceRadius * 0.055f)
            drawRoundRect(
                color = skinShade,
                topLeft = Offset(cx - faceRadius * 0.12f, cy - faceRadius * 0.015f),
                size = Size(faceRadius * 0.24f, faceRadius * 0.24f),
                cornerRadius = CornerRadius(faceRadius * 0.10f),
            )
            drawOval(
                color = Color(0xFFFFE4C7),
                topLeft = Offset(cx - faceRadius * 0.09f, cy + faceRadius * 0.08f),
                size = Size(faceRadius * 0.18f, faceRadius * 0.11f),
            )
            drawCircle(Color(0xFF9A3412), faceRadius * 0.025f, Offset(noseCenter.x - faceRadius * 0.055f, noseCenter.y + faceRadius * 0.06f))
            drawCircle(Color(0xFF9A3412), faceRadius * 0.025f, Offset(noseCenter.x + faceRadius * 0.055f, noseCenter.y + faceRadius * 0.06f))
        }

        "mouth" -> {
            val lips = Path().apply {
                moveTo(w * 0.14f, h * 0.44f)
                quadraticTo(cx, h * 0.28f, w * 0.86f, h * 0.44f)
                quadraticTo(cx, h * 0.88f, w * 0.14f, h * 0.44f)
                close()
            }
            drawPath(lips, Color(0xFFE11D48))
            drawRoundRect(Color.White, Offset(w * 0.26f, h * 0.44f), Size(w * 0.48f, h * 0.13f), CornerRadius(w * 0.05f))
            drawOval(Color(0xFFFB7185), Offset(w * 0.36f, h * 0.60f), Size(w * 0.28f, h * 0.14f))
        }

        "hair" -> {
            // Wavy flowing hair locks
            val locks = Path().apply {
                moveTo(w * 0.20f, h * 0.82f)
                quadraticTo(w * 0.12f, h * 0.24f, cx, h * 0.14f)
                quadraticTo(w * 0.88f, h * 0.24f, w * 0.80f, h * 0.82f)
                quadraticTo(w * 0.66f, h * 0.64f, cx, h * 0.82f)
                quadraticTo(w * 0.34f, h * 0.64f, w * 0.20f, h * 0.82f)
                close()
            }
            drawPath(locks, Color(0xFF78350F))
            drawArc(Color(0xFFF59E0B), 210f, 110f, false, Offset(w * 0.26f, h * 0.22f), Size(w * 0.48f, h * 0.34f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
        }

        "arm" -> {
            // Flexed strong cartoon arm
            drawLine(skin, Offset(w * 0.18f, h * 0.64f), Offset(w * 0.56f, h * 0.64f), w * 0.18f, StrokeCap.Round)
            drawLine(skin, Offset(w * 0.56f, h * 0.64f), Offset(w * 0.72f, h * 0.30f), w * 0.16f, StrokeCap.Round)
            drawCircle(skinShade, w * 0.12f, Offset(w * 0.40f, h * 0.52f))
            drawCircle(skin, w * 0.11f, Offset(w * 0.72f, h * 0.24f))
        }

        "hand" -> {
            // Open five-finger palm
            drawRoundRect(skin, Offset(w * 0.28f, h * 0.44f), Size(w * 0.42f, h * 0.40f), CornerRadius(w * 0.14f))
            drawLine(skin, Offset(w * 0.28f, h * 0.62f), Offset(w * 0.16f, h * 0.48f), w * 0.10f, StrokeCap.Round)
            for (i in 0..3) {
                val fx = w * (0.34f + i * 0.10f)
                val fy = if (i == 1 || i == 2) h * 0.16f else h * 0.24f
                drawLine(skin, Offset(fx, h * 0.48f), Offset(fx, fy), w * 0.085f, StrokeCap.Round)
            }
        }

        "fingers" -> {
            // Hand with colorful highlight dots on all 5 fingertips!
            drawRoundRect(skin, Offset(w * 0.28f, h * 0.48f), Size(w * 0.42f, h * 0.36f), CornerRadius(w * 0.14f))
            val tipColors = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF0EA5E9), Color(0xFF8B5CF6))
            drawLine(skin, Offset(w * 0.28f, h * 0.64f), Offset(w * 0.16f, h * 0.50f), w * 0.09f, StrokeCap.Round)
            drawCircle(tipColors[0], w * 0.055f, Offset(w * 0.16f, h * 0.50f))
            for (i in 0..3) {
                val fx = w * (0.34f + i * 0.10f)
                val fy = if (i == 1 || i == 2) h * 0.18f else h * 0.26f
                drawLine(skin, Offset(fx, h * 0.50f), Offset(fx, fy), w * 0.08f, StrokeCap.Round)
                drawCircle(tipColors[i + 1], w * 0.055f, Offset(fx, fy))
            }
        }

        "leg", "shin" -> {
            // A full, anatomically readable leg: shorts, knee, tapered shin, ankle, and foot.
            drawRoundRect(Color(0xFF2563EB), Offset(w * 0.30f, h * 0.08f), Size(w * 0.40f, h * 0.26f), CornerRadius(w * 0.07f))
            drawLine(skinShade, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.42f), w * 0.20f, StrokeCap.Round)
            drawLine(skin, Offset(w * 0.50f, h * 0.40f), Offset(w * 0.48f, h * 0.76f), w * 0.17f, StrokeCap.Round)
            drawCircle(skinShade, w * 0.075f, Offset(w * 0.50f, h * 0.43f))
            if (key == "shin") {
                drawLine(Color(0xFFF97316), Offset(w * 0.48f, h * 0.49f), Offset(w * 0.47f, h * 0.70f), w * 0.075f, StrokeCap.Round)
                drawCircle(Color(0xFFEA580C), w * 0.035f, Offset(w * 0.47f, h * 0.58f))
            } else {
                drawLine(Color(0xFFB45309), Offset(w * 0.48f, h * 0.48f), Offset(w * 0.47f, h * 0.71f), w * 0.025f, StrokeCap.Round)
            }
            drawLine(skinShade, Offset(w * 0.48f, h * 0.73f), Offset(w * 0.44f, h * 0.79f), w * 0.15f, StrokeCap.Round)
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.35f, h * 0.76f), Size(w * 0.39f, h * 0.15f), CornerRadius(w * 0.06f))
            drawRoundRect(Color.White, Offset(w * 0.34f, h * 0.85f), Size(w * 0.41f, h * 0.045f), CornerRadius(w * 0.02f))
        }

        "foot" -> {
            drawRoundRect(skin, Offset(w * 0.24f, h * 0.26f), Size(w * 0.22f, h * 0.44f), CornerRadius(w * 0.09f))
            drawOval(skin, Offset(w * 0.22f, h * 0.54f), Size(w * 0.58f, h * 0.26f))
            for (i in 0..4) {
                drawCircle(skinShade, w * (0.048f - i * 0.005f), Offset(w * (0.80f - i * 0.04f), h * (0.60f + i * 0.035f)))
            }
        }

        "toes" -> {
            drawOval(skin, Offset(w * 0.20f, h * 0.48f), Size(w * 0.56f, h * 0.38f))
            val dots = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF0EA5E9), Color(0xFFA855F7))
            for (i in 0..4) {
                val tx = w * (0.24f + i * 0.13f)
                val ty = h * (0.34f + i * 0.03f)
                val r = w * (0.085f - i * 0.009f)
                drawCircle(skin, r, Offset(tx, ty))
                drawCircle(dots[i], r * 0.52f, Offset(tx, ty))
            }
        }

        "big" -> {
            drawCircle(Color(0xFF0EA5E9), w * 0.34f, Offset(w * 0.42f, cy))
            drawCircle(Color(0xFF94A3B8), w * 0.10f, Offset(w * 0.84f, h * 0.70f))
        }

        "small" -> {
            drawCircle(Color(0xFFCBD5E1), w * 0.30f, Offset(w * 0.36f, cy))
            drawCircle(Color(0xFFEC4899), w * 0.13f, Offset(w * 0.78f, h * 0.64f))
        }

        "long" -> {
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.08f, h * 0.34f), Size(w * 0.84f, h * 0.14f), CornerRadius(w * 0.07f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.08f, h * 0.58f), Size(w * 0.34f, h * 0.14f), CornerRadius(w * 0.07f))
        }

        "short" -> {
            drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.08f, h * 0.34f), Size(w * 0.84f, h * 0.14f), CornerRadius(w * 0.07f))
            drawRoundRect(Color(0xFFF97316), Offset(w * 0.08f, h * 0.58f), Size(w * 0.34f, h * 0.14f), CornerRadius(w * 0.07f))
        }

        // ---- CLOTHES & ADJECTIVES (each garment uniquely designed!) ----
        "hat" -> {
            drawArc(Color(0xFFEF4444), 180f, 180f, true, Offset(w * 0.18f, h * 0.24f), Size(w * 0.54f, h * 0.56f))
            drawRoundRect(Color(0xFFB91C1C), Offset(w * 0.14f, h * 0.50f), Size(w * 0.74f, h * 0.12f), CornerRadius(w * 0.06f))
            drawCircle(Color(0xFFFACC15), w * 0.06f, Offset(w * 0.45f, h * 0.24f))
        }

        "blouse" -> {
            val path = Path().apply {
                moveTo(w * 0.30f, h * 0.18f); lineTo(w * 0.12f, h * 0.40f); lineTo(w * 0.24f, h * 0.50f)
                lineTo(w * 0.28f, h * 0.44f); lineTo(w * 0.26f, h * 0.84f); lineTo(w * 0.74f, h * 0.84f)
                lineTo(w * 0.72f, h * 0.44f); lineTo(w * 0.76f, h * 0.50f); lineTo(w * 0.88f, h * 0.40f)
                lineTo(w * 0.70f, h * 0.18f); close()
            }
            drawPath(path, Color(0xFFF472B6))
            // Collar & buttons
            drawLine(Color.White, Offset(cx, h * 0.24f), Offset(cx, h * 0.82f), w * 0.03f)
            for (y in listOf(0.38f, 0.52f, 0.66f)) drawCircle(Color.White, w * 0.03f, Offset(cx, h * y))
        }

        "shirt" -> {
            val path = Path().apply {
                moveTo(w * 0.28f, h * 0.18f); lineTo(w * 0.10f, h * 0.46f); lineTo(w * 0.22f, h * 0.54f)
                lineTo(w * 0.28f, h * 0.44f); lineTo(w * 0.28f, h * 0.84f); lineTo(w * 0.72f, h * 0.84f)
                lineTo(w * 0.72f, h * 0.44f); lineTo(w * 0.78f, h * 0.54f); lineTo(w * 0.90f, h * 0.46f)
                lineTo(w * 0.72f, h * 0.18f); close()
            }
            drawPath(path, Color(0xFF38BDF8))
            // Collar V
            val collar = Path().apply { moveTo(w * 0.36f, h * 0.18f); lineTo(cx, h * 0.32f); lineTo(w * 0.64f, h * 0.18f) }
            drawPath(collar, Color.White, style = Stroke(w * 0.045f))
            drawLine(Color(0xFF0284C7), Offset(cx, h * 0.32f), Offset(cx, h * 0.82f), w * 0.03f)
        }

        "t_shirt" -> {
            val path = Path().apply {
                moveTo(w * 0.32f, h * 0.18f); lineTo(w * 0.10f, h * 0.34f); lineTo(w * 0.20f, h * 0.48f)
                lineTo(w * 0.30f, h * 0.42f); lineTo(w * 0.30f, h * 0.84f); lineTo(w * 0.70f, h * 0.84f)
                lineTo(w * 0.70f, h * 0.42f); lineTo(w * 0.80f, h * 0.48f); lineTo(w * 0.90f, h * 0.34f)
                lineTo(w * 0.68f, h * 0.18f); close()
            }
            drawPath(path, Color(0xFFF59E0B))
            drawCircle(Color.White, w * 0.10f, Offset(cx, h * 0.18f))
            drawRect(Color(0xFF0891B2), Offset(w * 0.30f, h * 0.50f), Size(w * 0.40f, h * 0.10f))
        }

        "jacket" -> {
            val path = Path().apply {
                moveTo(w * 0.28f, h * 0.16f); lineTo(w * 0.10f, h * 0.58f); lineTo(w * 0.22f, h * 0.64f)
                lineTo(w * 0.28f, h * 0.44f); lineTo(w * 0.28f, h * 0.86f); lineTo(w * 0.72f, h * 0.86f)
                lineTo(w * 0.72f, h * 0.44f); lineTo(w * 0.78f, h * 0.64f); lineTo(w * 0.90f, h * 0.58f)
                lineTo(w * 0.72f, h * 0.16f); close()
            }
            drawPath(path, Color(0xFF16A34A))
            // Zipper line & side pockets
            drawLine(Color(0xFFFEF08A), Offset(cx, h * 0.18f), Offset(cx, h * 0.86f), w * 0.045f)
            drawRoundRect(Color(0xFF15803D), Offset(w * 0.32f, h * 0.64f), Size(w * 0.13f, h * 0.13f), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFF15803D), Offset(w * 0.55f, h * 0.64f), Size(w * 0.13f, h * 0.13f), CornerRadius(w * 0.03f))
        }

        "dress" -> {
            val dress = Path().apply {
                moveTo(w * 0.36f, h * 0.16f); lineTo(w * 0.64f, h * 0.16f)
                lineTo(w * 0.62f, h * 0.44f); lineTo(w * 0.82f, h * 0.86f)
                lineTo(w * 0.18f, h * 0.86f); lineTo(w * 0.38f, h * 0.44f); close()
            }
            drawPath(dress, Color(0xFFEC4899))
            drawRect(Color(0xFFFDE047), Offset(w * 0.37f, h * 0.42f), Size(w * 0.26f, h * 0.06f))
            drawCircle(Color.White, w * 0.035f, Offset(w * 0.42f, h * 0.66f))
            drawCircle(Color.White, w * 0.035f, Offset(w * 0.58f, h * 0.72f))
        }

        "skirt" -> {
            val sk = Path().apply {
                moveTo(w * 0.30f, h * 0.22f); lineTo(w * 0.70f, h * 0.22f)
                lineTo(w * 0.84f, h * 0.80f); lineTo(w * 0.16f, h * 0.80f); close()
            }
            drawPath(sk, Color(0xFFA855F7))
            drawRect(Color(0xFF7E22CE), Offset(w * 0.29f, h * 0.22f), Size(w * 0.42f, h * 0.09f))
            drawLine(Color(0xFF7E22CE), Offset(w * 0.42f, h * 0.31f), Offset(w * 0.36f, h * 0.78f), w * 0.03f)
            drawLine(Color(0xFF7E22CE), Offset(w * 0.58f, h * 0.31f), Offset(w * 0.64f, h * 0.78f), w * 0.03f)
        }

        "pants" -> {
            val pants = Path().apply {
                moveTo(w * 0.26f, h * 0.14f); lineTo(w * 0.74f, h * 0.14f)
                lineTo(w * 0.78f, h * 0.88f); lineTo(w * 0.56f, h * 0.88f)
                lineTo(cx, h * 0.46f); lineTo(w * 0.44f, h * 0.88f)
                lineTo(w * 0.22f, h * 0.88f); close()
            }
            drawPath(pants, Color(0xFF2563EB))
            drawRect(Color(0xFF92400E), Offset(w * 0.26f, h * 0.14f), Size(w * 0.48f, h * 0.08f))
        }

        "shorts" -> {
            val sh = Path().apply {
                moveTo(w * 0.22f, h * 0.24f); lineTo(w * 0.78f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.72f); lineTo(w * 0.56f, h * 0.72f)
                lineTo(cx, h * 0.52f); lineTo(w * 0.44f, h * 0.72f)
                lineTo(w * 0.16f, h * 0.72f); close()
            }
            drawPath(sh, Color(0xFF0D9488))
            drawRect(Color(0xFFCCFBF1), Offset(w * 0.22f, h * 0.24f), Size(w * 0.56f, h * 0.08f))
        }

        "sock" -> {
            // A pair of soft ankle socks with distinct cuffs, heels, and toes (not boots).
            for (dx in listOf(0f, w * 0.34f)) {
                drawRoundRect(Color(0xFF60A5FA), Offset(w * 0.16f + dx, h * 0.18f), Size(w * 0.25f, h * 0.47f), CornerRadius(w * 0.08f))
                drawRoundRect(Color(0xFF2563EB), Offset(w * 0.13f + dx, h * 0.18f), Size(w * 0.31f, h * 0.10f), CornerRadius(w * 0.035f))
                drawRoundRect(Color(0xFF60A5FA), Offset(w * 0.16f + dx, h * 0.54f), Size(w * 0.39f, h * 0.19f), CornerRadius(w * 0.075f))
                drawRoundRect(Color(0xFF1D4ED8), Offset(w * 0.16f + dx, h * 0.68f), Size(w * 0.39f, h * 0.06f), CornerRadius(w * 0.03f))
            }
        }

        "boots" -> {
            // Pair of sunny yellow rain boots
            for (dx in listOf(0f, w * 0.36f)) {
                drawRoundRect(Color(0xFFEAB308), Offset(w * 0.16f + dx, h * 0.20f), Size(w * 0.22f, h * 0.52f), CornerRadius(w * 0.05f))
                drawRoundRect(Color(0xFFEAB308), Offset(w * 0.16f + dx, h * 0.62f), Size(w * 0.34f, h * 0.18f), CornerRadius(w * 0.08f))
                drawRect(Color(0xFF1E293B), Offset(w * 0.16f + dx, h * 0.76f), Size(w * 0.34f, h * 0.06f))
            }
        }

        "shoes" -> {
            // Sporty red sneaker with white sole & laces
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.14f, h * 0.36f), Size(w * 0.34f, h * 0.32f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.14f, h * 0.52f), Size(w * 0.72f, h * 0.20f), CornerRadius(w * 0.10f))
            drawRoundRect(Color.White, Offset(w * 0.12f, h * 0.68f), Size(w * 0.76f, h * 0.10f), CornerRadius(w * 0.05f))
            drawLine(Color.White, Offset(w * 0.44f, h * 0.44f), Offset(w * 0.56f, h * 0.44f), w * 0.035f, StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.48f, h * 0.52f), Offset(w * 0.60f, h * 0.52f), w * 0.035f, StrokeCap.Round)
        }

        "gloves" -> {
            // Cozy winter mittens pair
            for (dx in listOf(0f, w * 0.38f)) {
                drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.14f + dx, h * 0.22f), Size(w * 0.28f, h * 0.46f), CornerRadius(w * 0.14f))
                drawRoundRect(Color(0xFF0284C7), Offset(w * 0.36f + dx, h * 0.44f), Size(w * 0.12f, h * 0.18f), CornerRadius(w * 0.06f))
                drawRoundRect(Color.White, Offset(w * 0.12f + dx, h * 0.64f), Size(w * 0.32f, h * 0.12f), CornerRadius(w * 0.04f))
            }
        }

        "new" -> {
            // Shiny sparkling gift/tag
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.20f, h * 0.28f), Size(w * 0.60f, h * 0.52f), CornerRadius(w * 0.12f))
            drawRect(Color(0xFFFACC15), Offset(w * 0.45f, h * 0.28f), Size(w * 0.10f, h * 0.52f))
            drawRect(Color(0xFFFACC15), Offset(w * 0.20f, h * 0.48f), Size(w * 0.60f, h * 0.10f))
            drawCircle(Color(0xFFFDE047), w * 0.08f, Offset(w * 0.80f, h * 0.20f))
            drawCircle(Color(0xFF38BDF8), w * 0.05f, Offset(w * 0.20f, h * 0.18f))
        }

        "old" -> {
            // Patched vintage sweater/book with stitch marks
            drawRoundRect(Color(0xFF92400E), Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.58f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFFD6D3D1), Offset(w * 0.46f, h * 0.44f), Size(w * 0.24f, h * 0.24f), CornerRadius(w * 0.04f))
            drawLine(Color(0xFF57534E), Offset(w * 0.44f, h * 0.50f), Offset(w * 0.50f, h * 0.50f), w * 0.03f)
            drawLine(Color(0xFF57534E), Offset(w * 0.66f, h * 0.60f), Offset(w * 0.72f, h * 0.60f), w * 0.03f)
        }

        // ---- ROOMS & FURNITURE (each room shows its iconic furniture!) ----
        "bedroom" -> {
            // Bed + pillow + crescent moon window
            drawCircle(Color(0xFFFACC15), w * 0.10f, Offset(w * 0.74f, h * 0.22f))
            drawRoundRect(Color(0xFF92400E), Offset(w * 0.12f, h * 0.42f), Size(w * 0.10f, h * 0.42f), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFF92400E), Offset(w * 0.78f, h * 0.54f), Size(w * 0.10f, h * 0.30f), CornerRadius(w * 0.03f))
            drawRoundRect(Color.White, Offset(w * 0.22f, h * 0.48f), Size(w * 0.20f, h * 0.12f), CornerRadius(w * 0.05f))
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.20f, h * 0.58f), Size(w * 0.62f, h * 0.18f), CornerRadius(w * 0.06f))
        }

        "bathroom" -> {
            // Bathtub + shower & bubbles
            drawRoundRect(Color.White, Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.32f), CornerRadius(w * 0.12f))
            drawRoundRect(Color(0xFF0284C7), Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.32f), CornerRadius(w * 0.12f), style = Stroke(w * 0.04f))
            drawCircle(Color(0xFFBAE6FD), w * 0.09f, Offset(w * 0.36f, h * 0.40f))
            drawCircle(Color(0xFF7DD3FC), w * 0.07f, Offset(w * 0.54f, h * 0.36f))
            drawCircle(Color(0xFFE0F2FE), w * 0.06f, Offset(w * 0.68f, h * 0.42f))
        }

        "kitchen" -> {
            // Stove + steaming cooking pot
            drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.44f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF334155), Offset(w * 0.28f, h * 0.58f), Size(w * 0.44f, h * 0.22f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.30f, h * 0.26f), Size(w * 0.40f, h * 0.18f), CornerRadius(w * 0.05f))
            drawLine(Color(0xFF94A3B8), Offset(w * 0.42f, h * 0.22f), Offset(w * 0.42f, h * 0.12f), w * 0.035f, StrokeCap.Round)
            drawLine(Color(0xFF94A3B8), Offset(w * 0.58f, h * 0.22f), Offset(w * 0.58f, h * 0.12f), w * 0.035f, StrokeCap.Round)
        }

        "living_room" -> {
            // TV + cozy sofa
            drawRoundRect(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.14f), Size(w * 0.52f, h * 0.28f), CornerRadius(w * 0.05f))
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.29f, h * 0.18f), Size(w * 0.42f, h * 0.20f), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFFF97316), Offset(w * 0.14f, h * 0.56f), Size(w * 0.72f, h * 0.26f), CornerRadius(w * 0.09f))
            drawRoundRect(Color(0xFFEA580C), Offset(w * 0.10f, h * 0.62f), Size(w * 0.14f, h * 0.22f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFFEA580C), Offset(w * 0.76f, h * 0.62f), Size(w * 0.14f, h * 0.22f), CornerRadius(w * 0.06f))
        }

        "dining_room" -> {
            // Dining table + plate + two side chairs
            drawRoundRect(Color(0xFFB45309), Offset(w * 0.22f, h * 0.46f), Size(w * 0.56f, h * 0.12f), CornerRadius(w * 0.04f))
            drawLine(Color(0xFF78350F), Offset(w * 0.30f, h * 0.58f), Offset(w * 0.30f, h * 0.84f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFF78350F), Offset(w * 0.70f, h * 0.58f), Offset(w * 0.70f, h * 0.84f), w * 0.06f, StrokeCap.Round)
            drawOval(Color.White, Offset(w * 0.36f, h * 0.36f), Size(w * 0.28f, h * 0.10f))
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.08f, h * 0.48f), Size(w * 0.12f, h * 0.36f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.80f, h * 0.48f), Size(w * 0.12f, h * 0.36f), CornerRadius(w * 0.04f))
        }

        "couch" -> {
            drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.16f, h * 0.30f), Size(w * 0.68f, h * 0.36f), CornerRadius(w * 0.12f))
            drawRoundRect(Color(0xFFA78BFA), Offset(w * 0.18f, h * 0.50f), Size(w * 0.64f, h * 0.26f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFF6D28D9), Offset(w * 0.08f, h * 0.44f), Size(w * 0.16f, h * 0.34f), CornerRadius(w * 0.07f))
            drawRoundRect(Color(0xFF6D28D9), Offset(w * 0.76f, h * 0.44f), Size(w * 0.16f, h * 0.34f), CornerRadius(w * 0.07f))
        }

        "shelf" -> {
            drawRoundRect(Color(0xFFB45309), Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.74f), CornerRadius(w * 0.06f))
            drawRect(Color(0xFFFEF3C7), Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.26f))
            drawRect(Color(0xFFFEF3C7), Offset(w * 0.20f, h * 0.54f), Size(w * 0.60f, h * 0.26f))
            drawRect(Color(0xFFEF4444), Offset(w * 0.24f, h * 0.26f), Size(w * 0.10f, h * 0.20f))
            drawRect(Color(0xFF0EA5E9), Offset(w * 0.36f, h * 0.24f), Size(w * 0.10f, h * 0.22f))
            drawCircle(Color(0xFF22C55E), w * 0.08f, Offset(w * 0.64f, h * 0.70f))
        }

        "table" -> {
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.10f, h * 0.34f), Size(w * 0.80f, h * 0.14f), CornerRadius(w * 0.06f))
            drawLine(Color(0xFF92400E), Offset(w * 0.20f, h * 0.46f), Offset(w * 0.20f, h * 0.84f), w * 0.08f, StrokeCap.Round)
            drawLine(Color(0xFF92400E), Offset(w * 0.80f, h * 0.46f), Offset(w * 0.80f, h * 0.84f), w * 0.08f, StrokeCap.Round)
        }

        "toy_box" -> {
            // Colorful toy chest with ball & block peeking out
            drawCircle(Color(0xFFEF4444), w * 0.12f, Offset(w * 0.34f, h * 0.34f))
            drawRoundRect(Color(0xFF22C55E), Offset(w * 0.52f, h * 0.24f), Size(w * 0.20f, h * 0.20f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.14f, h * 0.40f), Size(w * 0.72f, h * 0.44f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.12f, h * 0.38f), Size(w * 0.76f, h * 0.10f), CornerRadius(w * 0.04f))
        }

        // ---- HOME ACTIVITIES ----
        "brushing_my_teeth" -> {
            // Sparkling white tooth + blue toothbrush with foam!
            drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.16f), Size(w * 0.34f, h * 0.44f), CornerRadius(w * 0.12f))
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.24f, h * 0.16f), Size(w * 0.34f, h * 0.44f), CornerRadius(w * 0.12f), style = Stroke(w * 0.035f))
            drawLine(Color(0xFF0284C7), Offset(w * 0.22f, h * 0.72f), Offset(w * 0.86f, h * 0.56f), w * 0.08f, StrokeCap.Round)
            drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.22f, h * 0.58f), Size(w * 0.22f, h * 0.12f), CornerRadius(w * 0.05f))
            drawCircle(Color(0xFFFDE047), w * 0.05f, Offset(w * 0.72f, h * 0.24f))
        }

        "combing_my_hair" -> {
            drawKidFace(w * 0.36f, h * 0.52f, w * 0.22f, isGirl = true)
            // Pink comb with teeth
            drawRoundRect(Color(0xFFEC4899), Offset(w * 0.62f, h * 0.18f), Size(w * 0.14f, h * 0.56f), CornerRadius(w * 0.06f))
            for (i in 0..4) {
                val ty = h * (0.24f + i * 0.10f)
                drawLine(Color(0xFFEC4899), Offset(w * 0.62f, ty), Offset(w * 0.52f, ty), w * 0.035f, StrokeCap.Round)
            }
        }

        "drawing" -> {
            drawRoundRect(Color.White, Offset(w * 0.14f, h * 0.18f), Size(w * 0.56f, h * 0.66f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.14f, h * 0.18f), Size(w * 0.56f, h * 0.66f), CornerRadius(w * 0.06f), style = Stroke(w * 0.03f))
            // Rainbow doodle on paper + crayon
            drawArc(Color(0xFFEF4444), 180f, 180f, false, Offset(w * 0.22f, h * 0.34f), Size(w * 0.38f, h * 0.34f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
            drawArc(Color(0xFF38BDF8), 180f, 180f, false, Offset(w * 0.28f, h * 0.40f), Size(w * 0.26f, h * 0.24f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
            drawLine(Color(0xFFF59E0B), Offset(w * 0.64f, h * 0.66f), Offset(w * 0.88f, h * 0.26f), w * 0.09f, StrokeCap.Round)
        }

        "drinking" -> {
            // Glass of water with straw
            val glass = Path().apply {
                moveTo(w * 0.26f, h * 0.32f); lineTo(w * 0.74f, h * 0.32f)
                lineTo(w * 0.66f, h * 0.86f); lineTo(w * 0.34f, h * 0.86f); close()
            }
            drawPath(glass, Color(0xFF38BDF8))
            drawPath(glass, Color(0xFF0284C7), style = Stroke(w * 0.04f))
            drawLine(Color(0xFFEF4444), Offset(w * 0.56f, h * 0.44f), Offset(w * 0.72f, h * 0.12f), w * 0.055f, StrokeCap.Round)
        }

        "eating" -> {
            // Plate + fork & spoon
            drawCircle(Color.White, w * 0.28f, Offset(cx, h * 0.54f))
            drawCircle(Color(0xFF0EA5E9), w * 0.28f, Offset(cx, h * 0.54f), style = Stroke(w * 0.045f))
            drawCircle(Color(0xFFF59E0B), w * 0.14f, Offset(cx, h * 0.54f))
            drawLine(Color(0xFF64748B), Offset(w * 0.14f, h * 0.26f), Offset(w * 0.14f, h * 0.80f), w * 0.05f, StrokeCap.Round)
            drawLine(Color(0xFF64748B), Offset(w * 0.86f, h * 0.36f), Offset(w * 0.86f, h * 0.80f), w * 0.05f, StrokeCap.Round)
            drawOval(Color(0xFF64748B), Offset(w * 0.80f, h * 0.22f), Size(w * 0.12f, h * 0.18f))
        }

        "making_lunch" -> {
            // Chef hat + sandwich prep
            drawCircle(Color.White, w * 0.14f, Offset(w * 0.34f, h * 0.28f))
            drawCircle(Color.White, w * 0.16f, Offset(cx, h * 0.22f))
            drawCircle(Color.White, w * 0.14f, Offset(w * 0.66f, h * 0.28f))
            drawRoundRect(Color.White, Offset(w * 0.28f, h * 0.34f), Size(w * 0.44f, h * 0.12f), CornerRadius(w * 0.03f))
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.22f, h * 0.56f), Size(w * 0.56f, h * 0.26f), CornerRadius(w * 0.08f))
            drawRect(Color(0xFF22C55E), Offset(w * 0.20f, h * 0.66f), Size(w * 0.60f, h * 0.07f))
        }

        "playing" -> {
            // Colorful ball + stacked play blocks
            drawCircle(Color(0xFFEF4444), w * 0.20f, Offset(w * 0.30f, h * 0.62f))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.54f, h * 0.56f), Size(w * 0.28f, h * 0.26f), CornerRadius(w * 0.05f))
            drawRoundRect(Color(0xFFFACC15), Offset(w * 0.58f, h * 0.30f), Size(w * 0.22f, h * 0.22f), CornerRadius(w * 0.05f))
        }

        "reading" -> {
            // Open book pages with kid smiling above
            drawKidFace(cx, h * 0.30f, w * 0.17f)
            val leftP = Path().apply {
                moveTo(cx, h * 0.52f); lineTo(w * 0.14f, h * 0.46f); lineTo(w * 0.14f, h * 0.84f); lineTo(cx, h * 0.88f); close()
            }
            val rightP = Path().apply {
                moveTo(cx, h * 0.52f); lineTo(w * 0.86f, h * 0.46f); lineTo(w * 0.86f, h * 0.84f); lineTo(cx, h * 0.88f); close()
            }
            drawPath(leftP, Color(0xFF0EA5E9))
            drawPath(rightP, Color(0xFF38BDF8))
            drawLine(Color.White, Offset(cx, h * 0.52f), Offset(cx, h * 0.88f), w * 0.035f)
        }

        "taking_a_bath" -> {
            // Yellow rubber duck floating in bubbly tub
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.14f, h * 0.54f), Size(w * 0.72f, h * 0.30f), CornerRadius(w * 0.12f))
            drawCircle(Color(0xFFFACC15), w * 0.12f, Offset(w * 0.44f, h * 0.44f))
            drawOval(Color(0xFFFACC15), Offset(w * 0.38f, h * 0.48f), Size(w * 0.28f, h * 0.16f))
            drawCircle(Color(0xFFEA580C), w * 0.04f, Offset(w * 0.32f, h * 0.45f))
            drawCircle(Color.White.copy(alpha = 0.85f), w * 0.07f, Offset(w * 0.68f, h * 0.32f))
            drawCircle(Color.White.copy(alpha = 0.85f), w * 0.05f, Offset(w * 0.24f, h * 0.32f))
        }

        "talking_on_the_phone" -> {
            // Phone handset + speech waves
            drawRoundRect(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.16f), Size(w * 0.38f, h * 0.68f), CornerRadius(w * 0.09f))
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.29f, h * 0.24f), Size(w * 0.28f, h * 0.48f), CornerRadius(w * 0.04f))
            drawArc(Color(0xFF10B981), -45f, 90f, false, Offset(w * 0.62f, h * 0.28f), Size(w * 0.22f, h * 0.34f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
            drawArc(Color(0xFF10B981), -45f, 90f, false, Offset(w * 0.70f, h * 0.20f), Size(w * 0.24f, h * 0.50f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
        }

        "washing" -> {
            // Hands + blue water drops + pink soap bar & bubbles
            drawRoundRect(Color(0xFFF472B6), Offset(w * 0.28f, h * 0.56f), Size(w * 0.44f, h * 0.24f), CornerRadius(w * 0.10f))
            drawCircle(Color(0xFF38BDF8), w * 0.09f, Offset(w * 0.32f, h * 0.32f))
            drawCircle(Color(0xFF0EA5E9), w * 0.11f, Offset(cx, h * 0.26f))
            drawCircle(Color(0xFF7DD3FC), w * 0.08f, Offset(w * 0.68f, h * 0.34f))
            drawCircle(Color.White, w * 0.05f, Offset(w * 0.72f, h * 0.52f))
        }
    }
}
