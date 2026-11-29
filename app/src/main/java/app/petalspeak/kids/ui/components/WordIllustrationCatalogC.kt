package app.petalspeak.kids.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Dedicated illustrations (Catalog C):
 * Distinct Farm/Pond Animals, Animal Actions, Food/Fruits/Drinks & Days,
 * Distinct Toys, and Playground Actions & Rock-Paper-Scissors.
 */
internal fun DrawScope.drawCatalogCIllustration(key: String, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f

    when (key) {
        // ---- ANIMALS (every animal has its own unmistakable silhouette & colors!) ----
        "cat" -> {
            // Orange tabby cat with pointy ears & whiskers
            val le = Path().apply { moveTo(w * 0.22f, h * 0.42f); lineTo(w * 0.24f, h * 0.16f); lineTo(w * 0.44f, h * 0.30f); close() }
            val re = Path().apply { moveTo(w * 0.78f, h * 0.42f); lineTo(w * 0.76f, h * 0.16f); lineTo(w * 0.56f, h * 0.30f); close() }
            drawPath(le, Color(0xFFF97316)); drawPath(re, Color(0xFFF97316))
            drawCircle(Color(0xFFFB923C), w * 0.31f, Offset(cx, h * 0.54f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.38f, h * 0.48f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.62f, h * 0.48f))
            drawCircle(Color(0xFFF43F5E), w * 0.04f, Offset(cx, h * 0.57f))
            // Whiskers
            drawLine(Color(0xFF7C2D12), Offset(w * 0.12f, h * 0.54f), Offset(w * 0.30f, h * 0.56f), w * 0.025f)
            drawLine(Color(0xFF7C2D12), Offset(w * 0.12f, h * 0.62f), Offset(w * 0.30f, h * 0.60f), w * 0.025f)
            drawLine(Color(0xFF7C2D12), Offset(w * 0.70f, h * 0.56f), Offset(w * 0.88f, h * 0.54f), w * 0.025f)
            drawLine(Color(0xFF7C2D12), Offset(w * 0.70f, h * 0.60f), Offset(w * 0.88f, h * 0.62f), w * 0.025f)
        }

        "dog" -> {
            // Cute puppy with floppy dark-brown ears & pink tongue!
            drawOval(Color(0xFF78350F), Offset(w * 0.10f, h * 0.30f), Size(w * 0.22f, h * 0.44f))
            drawOval(Color(0xFF78350F), Offset(w * 0.68f, h * 0.30f), Size(w * 0.22f, h * 0.44f))
            drawCircle(Color(0xFFD97706), w * 0.30f, Offset(cx, h * 0.52f))
            drawOval(Color(0xFFFEF3C7), Offset(w * 0.34f, h * 0.52f), Size(w * 0.32f, h * 0.24f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.38f, h * 0.44f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.62f, h * 0.44f))
            drawOval(Color(0xFF0F172A), Offset(w * 0.44f, h * 0.52f), Size(w * 0.12f, h * 0.08f))
            drawRoundRect(Color(0xFFF43F5E), Offset(w * 0.45f, h * 0.66f), Size(w * 0.10f, h * 0.13f), CornerRadius(w * 0.05f))
        }

        "cow" -> {
            // Black-and-white spotted cow with horns & wide pink snout
            drawLine(Color(0xFFD97706), Offset(w * 0.28f, h * 0.26f), Offset(w * 0.20f, h * 0.14f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFFD97706), Offset(w * 0.72f, h * 0.26f), Offset(w * 0.80f, h * 0.14f), w * 0.06f, StrokeCap.Round)
            drawOval(Color.White, Offset(w * 0.20f, h * 0.22f), Size(w * 0.60f, h * 0.60f))
            drawCircle(Color(0xFF1E293B), w * 0.11f, Offset(w * 0.34f, h * 0.36f))
            drawCircle(Color(0xFF1E293B), w * 0.08f, Offset(w * 0.68f, h * 0.34f))
            drawOval(Color(0xFFFBCFE8), Offset(w * 0.22f, h * 0.54f), Size(w * 0.56f, h * 0.28f))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.38f, h * 0.46f))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.62f, h * 0.46f))
            drawCircle(Color(0xFFBE185D), w * 0.035f, Offset(w * 0.40f, h * 0.66f))
            drawCircle(Color(0xFFBE185D), w * 0.035f, Offset(w * 0.60f, h * 0.66f))
        }

        "duck" -> {
            // Sunny yellow duck with wide orange bill!
            drawOval(Color(0xFFFACC15), Offset(w * 0.24f, h * 0.50f), Size(w * 0.58f, h * 0.34f))
            drawCircle(Color(0xFFFACC15), w * 0.21f, Offset(w * 0.38f, h * 0.36f))
            drawOval(Color(0xFFF97316), Offset(w * 0.10f, h * 0.34f), Size(w * 0.24f, h * 0.13f))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.35f, h * 0.31f))
            drawArc(Color(0xFF38BDF8), 0f, 180f, false, Offset(w * 0.16f, h * 0.72f), Size(w * 0.68f, h * 0.16f), style = Stroke(w * 0.045f))
        }

        "frog" -> {
            // Bright green frog with big pop-up eyes on top!
            drawCircle(Color(0xFF22C55E), w * 0.14f, Offset(w * 0.32f, h * 0.28f))
            drawCircle(Color(0xFF22C55E), w * 0.14f, Offset(w * 0.68f, h * 0.28f))
            drawCircle(Color.White, w * 0.09f, Offset(w * 0.32f, h * 0.28f))
            drawCircle(Color.White, w * 0.09f, Offset(w * 0.68f, h * 0.28f))
            drawCircle(Color(0xFF0F172A), w * 0.05f, Offset(w * 0.32f, h * 0.28f))
            drawCircle(Color(0xFF0F172A), w * 0.05f, Offset(w * 0.68f, h * 0.28f))
            drawOval(Color(0xFF22C55E), Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.48f))
            drawArc(Color(0xFF14532D), 10f, 160f, false, Offset(w * 0.26f, h * 0.46f), Size(w * 0.48f, h * 0.24f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
        }

        "goat" -> {
            // Tan goat with curved horns & goatee beard
            drawArc(Color(0xFF78350F), 180f, 110f, false, Offset(w * 0.20f, h * 0.10f), Size(w * 0.26f, h * 0.32f), style = Stroke(w * 0.06f, cap = StrokeCap.Round))
            drawArc(Color(0xFF78350F), 250f, 110f, false, Offset(w * 0.54f, h * 0.10f), Size(w * 0.26f, h * 0.32f), style = Stroke(w * 0.06f, cap = StrokeCap.Round))
            drawOval(Color(0xFFE7E5E4), Offset(w * 0.26f, h * 0.26f), Size(w * 0.48f, h * 0.50f))
            val beard = Path().apply { moveTo(w * 0.42f, h * 0.72f); lineTo(cx, h * 0.90f); lineTo(w * 0.58f, h * 0.72f); close() }
            drawPath(beard, Color(0xFFA8A29E))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.40f, h * 0.46f))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.60f, h * 0.46f))
        }

        "hen" -> {
            // Plump white/cream hen with bright red comb & wattle
            drawCircle(Color(0xFFEF4444), w * 0.07f, Offset(w * 0.44f, h * 0.20f))
            drawCircle(Color(0xFFEF4444), w * 0.08f, Offset(cx, h * 0.16f))
            drawCircle(Color(0xFFEF4444), w * 0.07f, Offset(w * 0.56f, h * 0.20f))
            drawOval(Color(0xFFFFFBEB), Offset(w * 0.20f, h * 0.24f), Size(w * 0.60f, h * 0.58f))
            drawOval(Color(0xFFCBD5E1), Offset(w * 0.20f, h * 0.24f), Size(w * 0.60f, h * 0.58f), style = Stroke(w * 0.03f))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.40f, h * 0.42f))
            drawCircle(Color(0xFF0F172A), w * 0.04f, Offset(w * 0.60f, h * 0.42f))
            val beak = Path().apply { moveTo(w * 0.44f, h * 0.48f); lineTo(w * 0.56f, h * 0.48f); lineTo(cx, h * 0.60f); close() }
            drawPath(beak, Color(0xFFF97316))
            drawCircle(Color(0xFFEF4444), w * 0.045f, Offset(cx, h * 0.64f))
        }

        "horse" -> {
            // Brown horse head in profile with dark mane
            drawRoundRect(Color(0xFF451A03), Offset(w * 0.46f, h * 0.18f), Size(w * 0.30f, h * 0.54f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFF92400E), Offset(w * 0.34f, h * 0.22f), Size(w * 0.34f, h * 0.60f), CornerRadius(w * 0.12f))
            drawRoundRect(Color(0xFFB45309), Offset(w * 0.14f, h * 0.38f), Size(w * 0.34f, h * 0.24f), CornerRadius(w * 0.10f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.44f, h * 0.38f))
            drawCircle(Color(0xFF451A03), w * 0.03f, Offset(w * 0.22f, h * 0.48f))
        }

        "sheep" -> {
            // Fluffy white cloud-wool sheep with dark cute face
            val pts = listOf(
                Offset(w * 0.30f, h * 0.34f), Offset(cx, h * 0.24f), Offset(w * 0.70f, h * 0.34f),
                Offset(w * 0.24f, h * 0.54f), Offset(w * 0.76f, h * 0.54f), Offset(w * 0.34f, h * 0.72f), Offset(w * 0.66f, h * 0.72f),
            )
            pts.forEach { drawCircle(Color.White, w * 0.17f, it) }
            drawOval(Color(0xFF334155), Offset(w * 0.34f, h * 0.38f), Size(w * 0.32f, h * 0.36f))
            drawCircle(Color.White, w * 0.04f, Offset(w * 0.43f, h * 0.50f))
            drawCircle(Color.White, w * 0.04f, Offset(w * 0.57f, h * 0.50f))
        }

        "turtle" -> {
            // Green turtle with patterned domed shell!
            drawCircle(Color(0xFF4ADE80), w * 0.12f, Offset(w * 0.80f, h * 0.54f))
            drawCircle(Color(0xFF0F172A), w * 0.03f, Offset(w * 0.83f, h * 0.51f))
            drawArc(Color(0xFF15803D), 180f, 180f, true, Offset(w * 0.14f, h * 0.28f), Size(w * 0.60f, h * 0.64f))
            drawCircle(Color(0xFF86EFAC), w * 0.10f, Offset(w * 0.44f, h * 0.48f))
            drawRoundRect(Color(0xFF4ADE80), Offset(w * 0.20f, h * 0.62f), Size(w * 0.14f, h * 0.16f), CornerRadius(w * 0.05f))
            drawRoundRect(Color(0xFF4ADE80), Offset(w * 0.56f, h * 0.62f), Size(w * 0.14f, h * 0.16f), CornerRadius(w * 0.05f))
        }

        "flying" -> {
            // Blue bird soaring with spread wings & sky clouds
            drawCircle(Color(0xFFBAE6FD), w * 0.10f, Offset(w * 0.22f, h * 0.74f))
            drawCircle(Color(0xFFBAE6FD), w * 0.12f, Offset(w * 0.34f, h * 0.74f))
            val wings = Path().apply {
                moveTo(w * 0.14f, h * 0.36f); quadraticTo(w * 0.36f, h * 0.14f, cx, h * 0.42f)
                quadraticTo(w * 0.64f, h * 0.14f, w * 0.86f, h * 0.36f)
                quadraticTo(w * 0.66f, h * 0.46f, cx, h * 0.54f)
                quadraticTo(w * 0.34f, h * 0.46f, w * 0.14f, h * 0.36f); close()
            }
            drawPath(wings, Color(0xFF0EA5E9))
        }

        "sleeping" -> {
            // Crescent moon + starry pillow + Zzz
            drawCircle(Color(0xFFFACC15), w * 0.28f, Offset(w * 0.44f, h * 0.46f))
            drawCircle(Color(0xFFE0F7FA), w * 0.24f, Offset(w * 0.56f, h * 0.40f))
            // Little Z lines
            drawLine(Color(0xFF6366F1), Offset(w * 0.62f, h * 0.26f), Offset(w * 0.80f, h * 0.26f), w * 0.045f, StrokeCap.Round)
            drawLine(Color(0xFF6366F1), Offset(w * 0.80f, h * 0.26f), Offset(w * 0.62f, h * 0.44f), w * 0.045f, StrokeCap.Round)
            drawLine(Color(0xFF6366F1), Offset(w * 0.62f, h * 0.44f), Offset(w * 0.80f, h * 0.44f), w * 0.045f, StrokeCap.Round)
        }

        "swimming" -> {
            // Swimmer head + wavy turquoise water waves
            drawCircle(Color(0xFFFED7AA), w * 0.15f, Offset(w * 0.56f, h * 0.34f))
            drawArc(Color(0xFF0EA5E9), 180f, 180f, true, Offset(w * 0.41f, h * 0.19f), Size(w * 0.30f, h * 0.18f))
            drawLine(Color(0xFFFED7AA), Offset(w * 0.20f, h * 0.48f), Offset(w * 0.46f, h * 0.42f), w * 0.09f, StrokeCap.Round)
            for (row in listOf(0.56f, 0.72f)) {
                drawArc(Color(0xFF0284C7), 0f, 180f, false, Offset(w * 0.10f, h * row), Size(w * 0.28f, h * 0.12f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
                drawArc(Color(0xFF0284C7), 0f, 180f, false, Offset(w * 0.38f, h * row), Size(w * 0.28f, h * 0.12f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
                drawArc(Color(0xFF0284C7), 0f, 180f, false, Offset(w * 0.66f, h * row), Size(w * 0.24f, h * 0.12f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
            }
        }

        // ---- FOOD, FRUITS, DRINKS & DAYS (each food unmistakably distinct!) ----
        "apple" -> {
            drawCircle(Color(0xFFEF4444), w * 0.25f, Offset(w * 0.40f, h * 0.56f))
            drawCircle(Color(0xFFEF4444), w * 0.25f, Offset(w * 0.60f, h * 0.56f))
            drawOval(Color(0xFFFCA5A5), Offset(w * 0.28f, h * 0.42f), Size(w * 0.12f, h * 0.18f))
            drawLine(Color(0xFF78350F), Offset(cx, h * 0.34f), Offset(w * 0.54f, h * 0.16f), w * 0.055f, StrokeCap.Round)
            drawOval(Color(0xFF22C55E), Offset(w * 0.54f, h * 0.16f), Size(w * 0.22f, h * 0.13f))
        }

        "orange" -> {
            drawCircle(Color(0xFFF97316), w * 0.33f, Offset(cx, h * 0.56f))
            drawCircle(Color(0xFFFDBA74), w * 0.05f, Offset(w * 0.36f, h * 0.44f))
            drawCircle(Color(0xFFEA580C), w * 0.025f, Offset(w * 0.64f, h * 0.64f))
            drawCircle(Color(0xFFEA580C), w * 0.025f, Offset(w * 0.58f, h * 0.72f))
            drawOval(Color(0xFF16A34A), Offset(w * 0.52f, h * 0.14f), Size(w * 0.24f, h * 0.13f))
        }

        "grapes" -> {
            // Purple cluster of grapes + green leaf
            val spots = listOf(
                Offset(w * 0.34f, h * 0.38f), Offset(cx, h * 0.38f), Offset(w * 0.66f, h * 0.38f),
                Offset(w * 0.40f, h * 0.54f), Offset(w * 0.60f, h * 0.54f), Offset(cx, h * 0.70f),
            )
            spots.forEach { drawCircle(Color(0xFF9333EA), w * 0.12f, it) }
            drawOval(Color(0xFF22C55E), Offset(w * 0.48f, h * 0.14f), Size(w * 0.24f, h * 0.13f))
        }

        "fruit" -> {
            // Mini fruit basket: apple + banana + grape!
            drawArc(Color(0xFFD97706), 0f, 180f, true, Offset(w * 0.14f, h * 0.44f), Size(w * 0.72f, h * 0.44f))
            drawCircle(Color(0xFFEF4444), w * 0.15f, Offset(w * 0.34f, h * 0.46f))
            drawCircle(Color(0xFF9333EA), w * 0.13f, Offset(w * 0.64f, h * 0.48f))
            drawArc(Color(0xFFFACC15), 200f, 150f, false, Offset(w * 0.36f, h * 0.20f), Size(w * 0.34f, h * 0.34f), style = Stroke(w * 0.10f, cap = StrokeCap.Round))
        }

        "cake" -> {
            drawRoundRect(Color(0xFFFDE68A), Offset(w * 0.16f, h * 0.48f), Size(w * 0.68f, h * 0.36f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFFF43F5E), Offset(w * 0.14f, h * 0.38f), Size(w * 0.72f, h * 0.16f), CornerRadius(w * 0.08f))
            drawRect(Color(0xFF0EA5E9), Offset(w * 0.45f, h * 0.18f), Size(w * 0.10f, h * 0.20f))
            drawCircle(Color(0xFFFACC15), w * 0.07f, Offset(cx, h * 0.14f))
        }

        "hamburger" -> {
            // Layered sesame burger!
            drawArc(Color(0xFFD97706), 180f, 180f, true, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.48f))
            drawRoundRect(Color(0xFF22C55E), Offset(w * 0.12f, h * 0.44f), Size(w * 0.76f, h * 0.10f), CornerRadius(w * 0.05f))
            drawRoundRect(Color(0xFF78350F), Offset(w * 0.14f, h * 0.54f), Size(w * 0.72f, h * 0.14f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.16f, h * 0.68f), Size(w * 0.68f, h * 0.14f), CornerRadius(w * 0.06f))
            drawCircle(Color(0xFFFEF3C7), w * 0.025f, Offset(w * 0.36f, h * 0.28f))
            drawCircle(Color(0xFFFEF3C7), w * 0.025f, Offset(cx, h * 0.25f))
            drawCircle(Color(0xFFFEF3C7), w * 0.025f, Offset(w * 0.64f, h * 0.28f))
        }

        "hot_dog" -> {
            drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.40f), CornerRadius(w * 0.18f))
            drawRoundRect(Color(0xFFDC2626), Offset(w * 0.08f, h * 0.40f), Size(w * 0.84f, h * 0.20f), CornerRadius(w * 0.10f))
            drawLine(Color(0xFFFDE047), Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), w * 0.05f, StrokeCap.Round)
        }

        "ice_cream" -> {
            val cone = Path().apply { moveTo(w * 0.32f, h * 0.48f); lineTo(w * 0.68f, h * 0.48f); lineTo(cx, h * 0.90f); close() }
            drawPath(cone, Color(0xFFD97706))
            drawCircle(Color(0xFFF472B6), w * 0.18f, Offset(w * 0.38f, h * 0.38f))
            drawCircle(Color(0xFF67E8F9), w * 0.18f, Offset(w * 0.62f, h * 0.38f))
            drawCircle(Color(0xFFFEF08A), w * 0.17f, Offset(cx, h * 0.24f))
            drawCircle(Color(0xFFEF4444), w * 0.055f, Offset(cx, h * 0.10f))
        }

        "juice" -> {
            val glass = Path().apply { moveTo(w * 0.26f, h * 0.30f); lineTo(w * 0.74f, h * 0.30f); lineTo(w * 0.66f, h * 0.86f); lineTo(w * 0.34f, h * 0.86f); close() }
            drawPath(glass, Color(0xFFF97316))
            drawCircle(Color(0xFFFACC15), w * 0.12f, Offset(w * 0.72f, h * 0.30f))
            drawLine(Color(0xFF16A34A), Offset(w * 0.46f, h * 0.44f), Offset(w * 0.34f, h * 0.12f), w * 0.05f, StrokeCap.Round)
        }

        "milk" -> {
            // Classic white & sky-blue milk carton
            val top = Path().apply { moveTo(w * 0.26f, h * 0.30f); lineTo(cx, h * 0.12f); lineTo(w * 0.74f, h * 0.30f); close() }
            drawPath(top, Color(0xFF38BDF8))
            drawRoundRect(Color.White, Offset(w * 0.26f, h * 0.30f), Size(w * 0.48f, h * 0.56f), CornerRadius(w * 0.04f))
            drawRect(Color(0xFF0284C7), Offset(w * 0.26f, h * 0.48f), Size(w * 0.48f, h * 0.20f))
            drawRoundRect(Color(0xFF0284C7), Offset(w * 0.26f, h * 0.30f), Size(w * 0.48f, h * 0.56f), CornerRadius(w * 0.04f), style = Stroke(w * 0.035f))
        }

        "pizza" -> {
            // Cheesy pizza slice with crust & red pepperoni!
            val slice = Path().apply { moveTo(w * 0.18f, h * 0.24f); lineTo(w * 0.82f, h * 0.24f); lineTo(cx, h * 0.88f); close() }
            drawPath(slice, Color(0xFFFACC15))
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.14f), CornerRadius(w * 0.07f))
            drawCircle(Color(0xFFDC2626), w * 0.07f, Offset(w * 0.40f, h * 0.42f))
            drawCircle(Color(0xFFDC2626), w * 0.07f, Offset(w * 0.60f, h * 0.44f))
            drawCircle(Color(0xFFDC2626), w * 0.07f, Offset(cx, h * 0.64f))
        }

        "salad" -> {
            // Bowl of crisp green leaves + red tomatoes
            drawCircle(Color(0xFF22C55E), w * 0.16f, Offset(w * 0.32f, h * 0.44f))
            drawCircle(Color(0xFF16A34A), w * 0.18f, Offset(cx, h * 0.38f))
            drawCircle(Color(0xFF4ADE80), w * 0.16f, Offset(w * 0.68f, h * 0.44f))
            drawCircle(Color(0xFFEF4444), w * 0.07f, Offset(w * 0.40f, h * 0.42f))
            drawCircle(Color(0xFFEF4444), w * 0.07f, Offset(w * 0.62f, h * 0.42f))
            drawArc(Color(0xFF0EA5E9), 0f, 180f, true, Offset(w * 0.14f, h * 0.38f), Size(w * 0.72f, h * 0.48f))
        }

        "sandwich" -> {
            // Triangular club sandwich
            val tri = Path().apply { moveTo(w * 0.14f, h * 0.72f); lineTo(w * 0.86f, h * 0.72f); lineTo(cx, h * 0.24f); close() }
            drawPath(tri, Color(0xFFFDE68A))
            drawPath(tri, Color(0xFFD97706), style = Stroke(w * 0.055f))
            drawLine(Color(0xFF22C55E), Offset(w * 0.20f, h * 0.76f), Offset(w * 0.80f, h * 0.76f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFFEF4444), Offset(w * 0.24f, h * 0.82f), Offset(w * 0.76f, h * 0.82f), w * 0.05f, StrokeCap.Round)
        }

        "monday", "saturday" -> {
            // Calendar page (blue for Monday, sunny weekend gold for Saturday!)
            val topCol = if (key == "monday") Color(0xFF2563EB) else Color(0xFFF59E0B)
            drawRoundRect(Color.White, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.68f), CornerRadius(w * 0.09f))
            drawRoundRect(topCol, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.22f), CornerRadius(w * 0.09f))
            drawRoundRect(topCol, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.68f), CornerRadius(w * 0.09f), style = Stroke(w * 0.035f))
            for (r in 0..1) for (c in 0..2) {
                val col = if (r == 0 && c == (if (key == "monday") 0 else 2)) topCol else Color(0xFFCBD5E1)
                drawRoundRect(col, Offset(w * (0.24f + c * 0.18f), h * (0.48f + r * 0.16f)), Size(w * 0.12f, h * 0.10f), CornerRadius(w * 0.03f))
            }
        }

        // ---- TOYS (every toy unmistakably unique!) ----
        "ball" -> {
            drawCircle(Color.White, w * 0.35f, Offset(cx, cy))
            drawCircle(Color(0xFF0F172A), w * 0.35f, Offset(cx, cy), style = Stroke(w * 0.045f))
            drawCircle(Color(0xFF0F172A), w * 0.11f, Offset(cx, cy))
            drawCircle(Color(0xFF0F172A), w * 0.07f, Offset(w * 0.30f, h * 0.30f))
            drawCircle(Color(0xFF0F172A), w * 0.07f, Offset(w * 0.70f, h * 0.30f))
            drawCircle(Color(0xFF0F172A), w * 0.07f, Offset(w * 0.30f, h * 0.70f))
            drawCircle(Color(0xFF0F172A), w * 0.07f, Offset(w * 0.70f, h * 0.70f))
        }

        "bike" -> {
            drawCircle(Color(0xFF0F172A), w * 0.16f, Offset(w * 0.24f, h * 0.66f), style = Stroke(w * 0.055f))
            drawCircle(Color(0xFF0F172A), w * 0.16f, Offset(w * 0.76f, h * 0.66f), style = Stroke(w * 0.055f))
            drawLine(Color(0xFFEF4444), Offset(w * 0.24f, h * 0.66f), Offset(w * 0.46f, h * 0.42f), w * 0.055f, StrokeCap.Round)
            drawLine(Color(0xFFEF4444), Offset(w * 0.46f, h * 0.42f), Offset(w * 0.76f, h * 0.66f), w * 0.055f, StrokeCap.Round)
            drawLine(Color(0xFFEF4444), Offset(w * 0.64f, h * 0.30f), Offset(w * 0.76f, h * 0.66f), w * 0.055f, StrokeCap.Round)
            drawLine(Color(0xFF0F172A), Offset(w * 0.58f, h * 0.30f), Offset(w * 0.74f, h * 0.30f), w * 0.055f, StrokeCap.Round)
        }

        "cars" -> {
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.10f, h * 0.46f), Size(w * 0.80f, h * 0.24f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFFDC2626), Offset(w * 0.24f, h * 0.28f), Size(w * 0.48f, h * 0.24f), CornerRadius(w * 0.09f))
            drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.30f, h * 0.32f), Size(w * 0.36f, h * 0.14f), CornerRadius(w * 0.05f))
            drawCircle(Color(0xFF1E293B), w * 0.10f, Offset(w * 0.28f, h * 0.72f))
            drawCircle(Color(0xFF1E293B), w * 0.10f, Offset(w * 0.72f, h * 0.72f))
            drawCircle(Color(0xFFCBD5E1), w * 0.045f, Offset(w * 0.28f, h * 0.72f))
            drawCircle(Color(0xFFCBD5E1), w * 0.045f, Offset(w * 0.72f, h * 0.72f))
        }

        "train" -> {
            drawRoundRect(Color(0xFF2563EB), Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.34f), CornerRadius(w * 0.07f))
            drawRoundRect(Color(0xFF1D4ED8), Offset(w * 0.50f, h * 0.20f), Size(w * 0.32f, h * 0.26f), CornerRadius(w * 0.05f))
            drawRect(Color(0xFFEF4444), Offset(w * 0.24f, h * 0.20f), Size(w * 0.12f, h * 0.18f))
            drawCircle(Color(0xFFCBD5E1), w * 0.06f, Offset(w * 0.28f, h * 0.12f))
            drawCircle(Color(0xFF0F172A), w * 0.09f, Offset(w * 0.28f, h * 0.74f))
            drawCircle(Color(0xFF0F172A), w * 0.09f, Offset(cx, h * 0.74f))
            drawCircle(Color(0xFF0F172A), w * 0.09f, Offset(w * 0.72f, h * 0.74f))
        }

        "plane" -> {
            val body = Path().apply {
                moveTo(w * 0.10f, h * 0.50f); lineTo(w * 0.88f, h * 0.42f); lineTo(w * 0.92f, h * 0.50f)
                lineTo(w * 0.88f, h * 0.58f); lineTo(w * 0.10f, h * 0.56f); close()
            }
            val wingTop = Path().apply { moveTo(w * 0.40f, h * 0.46f); lineTo(w * 0.56f, h * 0.14f); lineTo(w * 0.66f, h * 0.45f); close() }
            val wingBot = Path().apply { moveTo(w * 0.40f, h * 0.56f); lineTo(w * 0.56f, h * 0.86f); lineTo(w * 0.66f, h * 0.56f); close() }
            drawPath(wingTop, Color(0xFF0284C7))
            drawPath(wingBot, Color(0xFF0284C7))
            drawPath(body, Color(0xFF38BDF8))
        }

        "blocks" -> {
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.14f, h * 0.50f), Size(w * 0.32f, h * 0.32f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF22C55E), Offset(w * 0.52f, h * 0.50f), Size(w * 0.32f, h * 0.32f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFFFACC15), Offset(w * 0.33f, h * 0.16f), Size(w * 0.32f, h * 0.32f), CornerRadius(w * 0.06f))
        }

        "doll" -> {
            drawKidFace(cx, h * 0.30f, w * 0.18f, hair = Color(0xFFF59E0B), isGirl = true)
            val dress = Path().apply { moveTo(w * 0.38f, h * 0.48f); lineTo(w * 0.62f, h * 0.48f); lineTo(w * 0.78f, h * 0.86f); lineTo(w * 0.22f, h * 0.86f); close() }
            drawPath(dress, Color(0xFFEC4899))
        }

        "action_figure" -> {
            // Superhero toy with cape & lightning emblem!
            val cape = Path().apply { moveTo(w * 0.32f, h * 0.40f); lineTo(w * 0.14f, h * 0.84f); lineTo(w * 0.86f, h * 0.84f); lineTo(w * 0.68f, h * 0.40f); close() }
            drawPath(cape, Color(0xFFEF4444))
            drawCircle(Color(0xFFFED7AA), w * 0.14f, Offset(cx, h * 0.26f))
            drawRoundRect(Color(0xFF2563EB), Offset(w * 0.34f, h * 0.42f), Size(w * 0.32f, h * 0.34f), CornerRadius(w * 0.07f))
            drawCircle(Color(0xFFFACC15), w * 0.07f, Offset(cx, h * 0.56f))
        }

        "puppet" -> {
            // Sock/hand puppet with big googly eyes & red mouth
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.26f, h * 0.20f), Size(w * 0.48f, h * 0.68f), CornerRadius(w * 0.22f))
            drawCircle(Color.White, w * 0.10f, Offset(w * 0.40f, h * 0.34f))
            drawCircle(Color.White, w * 0.10f, Offset(w * 0.60f, h * 0.34f))
            drawCircle(Color(0xFF0F172A), w * 0.05f, Offset(w * 0.40f, h * 0.34f))
            drawCircle(Color(0xFF0F172A), w * 0.05f, Offset(w * 0.60f, h * 0.34f))
            drawOval(Color(0xFFEF4444), Offset(w * 0.36f, h * 0.50f), Size(w * 0.28f, h * 0.14f))
        }

        "skates" -> {
            // Roller skate with 4 colorful wheels!
            drawRoundRect(Color(0xFFEC4899), Offset(w * 0.22f, h * 0.20f), Size(w * 0.28f, h * 0.44f), CornerRadius(w * 0.07f))
            drawRoundRect(Color(0xFFEC4899), Offset(w * 0.22f, h * 0.46f), Size(w * 0.56f, h * 0.22f), CornerRadius(w * 0.10f))
            drawCircle(Color(0xFF0EA5E9), w * 0.08f, Offset(w * 0.30f, h * 0.76f))
            drawCircle(Color(0xFFFACC15), w * 0.08f, Offset(w * 0.68f, h * 0.76f))
        }

        "stuffed_animals" -> {
            // Cuddly teddy bear!
            drawCircle(Color(0xFFB45309), w * 0.12f, Offset(w * 0.28f, h * 0.24f))
            drawCircle(Color(0xFFB45309), w * 0.12f, Offset(w * 0.72f, h * 0.24f))
            drawCircle(Color(0xFFD97706), w * 0.24f, Offset(cx, h * 0.40f))
            drawOval(Color(0xFFD97706), Offset(w * 0.26f, h * 0.56f), Size(w * 0.48f, h * 0.32f))
            drawOval(Color(0xFFFEF3C7), Offset(w * 0.38f, h * 0.40f), Size(w * 0.24f, h * 0.16f))
            drawCircle(Color(0xFF0F172A), w * 0.035f, Offset(w * 0.42f, h * 0.35f))
            drawCircle(Color(0xFF0F172A), w * 0.035f, Offset(w * 0.58f, h * 0.35f))
            drawCircle(Color(0xFF451A03), w * 0.04f, Offset(cx, h * 0.45f))
        }

        "game" -> {
            // Gamepad / board game dice
            drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.42f), CornerRadius(w * 0.18f))
            drawLine(Color.White, Offset(w * 0.26f, h * 0.51f), Offset(w * 0.40f, h * 0.51f), w * 0.055f, StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.33f, h * 0.44f), Offset(w * 0.33f, h * 0.58f), w * 0.055f, StrokeCap.Round)
            drawCircle(Color(0xFFFACC15), w * 0.05f, Offset(w * 0.64f, h * 0.46f))
            drawCircle(Color(0xFF22C55E), w * 0.05f, Offset(w * 0.74f, h * 0.56f))
        }

        // ---- PLAYGROUND ACTIONS & ROCK-PAPER-SCISSORS ----
        "catching" -> {
            drawCircle(Color(0xFFEF4444), w * 0.14f, Offset(cx, h * 0.30f))
            drawArc(Color(0xFFFED7AA), 10f, 160f, false, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.34f), style = Stroke(w * 0.11f, cap = StrokeCap.Round))
        }

        "throwing" -> {
            drawCircle(Color(0xFF0EA5E9), w * 0.13f, Offset(w * 0.78f, h * 0.24f))
            drawArc(Color(0xFF0EA5E9), 200f, 90f, false, Offset(w * 0.26f, h * 0.22f), Size(w * 0.50f, h * 0.44f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFFED7AA), w * 0.12f, Offset(w * 0.28f, h * 0.54f))
        }

        "kicking" -> {
            drawLine(Color(0xFF2563EB), Offset(w * 0.28f, h * 0.24f), Offset(w * 0.48f, h * 0.68f), w * 0.12f, StrokeCap.Round)
            drawOval(Color(0xFFEF4444), Offset(w * 0.42f, h * 0.62f), Size(w * 0.22f, h * 0.13f))
            drawCircle(Color.White, w * 0.15f, Offset(w * 0.76f, h * 0.54f))
            drawCircle(Color(0xFF0F172A), w * 0.15f, Offset(w * 0.76f, h * 0.54f), style = Stroke(w * 0.04f))
        }

        "hitting" -> {
            // Baseball bat hitting ball!
            drawLine(Color(0xFFD97706), Offset(w * 0.18f, h * 0.78f), Offset(w * 0.62f, h * 0.34f), w * 0.11f, StrokeCap.Round)
            drawCircle(Color(0xFFFACC15), w * 0.13f, Offset(w * 0.76f, h * 0.26f))
            drawLine(Color(0xFFF97316), Offset(w * 0.66f, h * 0.16f), Offset(w * 0.72f, h * 0.12f), w * 0.04f, StrokeCap.Round)
        }

        "jumping" -> {
            drawCircle(Color(0xFFFED7AA), w * 0.12f, Offset(cx, h * 0.22f))
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.40f, h * 0.36f), Size(w * 0.20f, h * 0.24f), CornerRadius(w * 0.07f))
            drawLine(Color(0xFF10B981), Offset(w * 0.40f, h * 0.40f), Offset(w * 0.22f, h * 0.24f), w * 0.07f, StrokeCap.Round)
            drawLine(Color(0xFF10B981), Offset(w * 0.60f, h * 0.40f), Offset(w * 0.78f, h * 0.24f), w * 0.07f, StrokeCap.Round)
            drawArc(Color(0xFFF59E0B), 0f, 180f, false, Offset(w * 0.24f, h * 0.68f), Size(w * 0.52f, h * 0.16f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
        }

        "running" -> {
            drawCircle(Color(0xFFFED7AA), w * 0.12f, Offset(w * 0.60f, h * 0.24f))
            drawLine(Color(0xFFEF4444), Offset(w * 0.56f, h * 0.38f), Offset(w * 0.44f, h * 0.62f), w * 0.11f, StrokeCap.Round)
            drawLine(Color(0xFF1E3A8A), Offset(w * 0.44f, h * 0.62f), Offset(w * 0.74f, h * 0.78f), w * 0.08f, StrokeCap.Round)
            drawLine(Color(0xFF1E3A8A), Offset(w * 0.44f, h * 0.62f), Offset(w * 0.22f, h * 0.80f), w * 0.08f, StrokeCap.Round)
            // Speed lines
            drawLine(Color(0xFF38BDF8), Offset(w * 0.10f, h * 0.38f), Offset(w * 0.30f, h * 0.38f), w * 0.04f, StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), Offset(w * 0.14f, h * 0.52f), Offset(w * 0.30f, h * 0.52f), w * 0.04f, StrokeCap.Round)
        }

        "dancing" -> {
            // Musical notes + joyful twirling dancer
            drawCircle(Color(0xFFFED7AA), w * 0.12f, Offset(cx, h * 0.24f))
            drawRoundRect(Color(0xFFEC4899), Offset(w * 0.38f, h * 0.38f), Size(w * 0.24f, h * 0.28f), CornerRadius(w * 0.08f))
            drawLine(Color(0xFFEC4899), Offset(w * 0.38f, h * 0.42f), Offset(w * 0.18f, h * 0.28f), w * 0.07f, StrokeCap.Round)
            drawLine(Color(0xFFEC4899), Offset(w * 0.62f, h * 0.42f), Offset(w * 0.82f, h * 0.32f), w * 0.07f, StrokeCap.Round)
            drawCircle(Color(0xFF7C3AED), w * 0.06f, Offset(w * 0.80f, h * 0.18f))
            drawCircle(Color(0xFFF59E0B), w * 0.05f, Offset(w * 0.20f, h * 0.16f))
        }

        "singing" -> {
            // Microphone + colorful music notes!
            drawCircle(Color(0xFF64748B), w * 0.14f, Offset(w * 0.36f, h * 0.34f))
            drawLine(Color(0xFF1E293B), Offset(w * 0.36f, h * 0.48f), Offset(w * 0.36f, h * 0.82f), w * 0.08f, StrokeCap.Round)
            drawCircle(Color(0xFFEC4899), w * 0.08f, Offset(w * 0.66f, h * 0.44f))
            drawLine(Color(0xFFEC4899), Offset(w * 0.72f, h * 0.42f), Offset(w * 0.72f, h * 0.18f), w * 0.05f, StrokeCap.Round)
            drawLine(Color(0xFFEC4899), Offset(w * 0.72f, h * 0.18f), Offset(w * 0.86f, h * 0.24f), w * 0.05f, StrokeCap.Round)
        }

        "riding" -> {
            // Kid riding a bicycle!
            drawCircle(Color(0xFF0F172A), w * 0.14f, Offset(w * 0.26f, h * 0.72f), style = Stroke(w * 0.05f))
            drawCircle(Color(0xFF0F172A), w * 0.14f, Offset(w * 0.74f, h * 0.72f), style = Stroke(w * 0.05f))
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.26f, h * 0.72f), Offset(w * 0.74f, h * 0.72f), w * 0.05f)
            drawCircle(Color(0xFFFED7AA), w * 0.11f, Offset(w * 0.54f, h * 0.28f))
            drawLine(Color(0xFFF59E0B), Offset(w * 0.52f, h * 0.40f), Offset(w * 0.44f, h * 0.60f), w * 0.10f, StrokeCap.Round)
        }

        "skating" -> {
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.24f, h * 0.22f), Size(w * 0.26f, h * 0.38f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.24f, h * 0.44f), Size(w * 0.50f, h * 0.20f), CornerRadius(w * 0.09f))
            drawLine(Color(0xFF64748B), Offset(w * 0.18f, h * 0.74f), Offset(w * 0.82f, h * 0.74f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), Offset(w * 0.12f, h * 0.84f), Offset(w * 0.64f, h * 0.84f), w * 0.04f, StrokeCap.Round)
        }

        "rock" -> {
            val rock = Path().apply {
                moveTo(w * 0.16f, h * 0.74f); lineTo(w * 0.22f, h * 0.36f); lineTo(w * 0.54f, h * 0.22f)
                lineTo(w * 0.82f, h * 0.40f); lineTo(w * 0.86f, h * 0.74f); close()
            }
            drawPath(rock, Color(0xFF64748B))
            drawOval(Color(0xFF94A3B8), Offset(w * 0.34f, h * 0.36f), Size(w * 0.24f, h * 0.14f))
        }

        "paper" -> {
            drawRoundRect(Color.White, Offset(w * 0.20f, h * 0.12f), Size(w * 0.60f, h * 0.76f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.20f, h * 0.12f), Size(w * 0.60f, h * 0.76f), CornerRadius(w * 0.06f), style = Stroke(w * 0.04f))
            for (y in listOf(0.32f, 0.48f, 0.64f)) {
                drawLine(Color(0xFF94A3B8), Offset(w * 0.30f, h * y), Offset(w * 0.70f, h * y), w * 0.04f, StrokeCap.Round)
            }
        }

        "scissors" -> {
            // Open shiny silver blades + red finger loops
            drawLine(Color(0xFF94A3B8), Offset(w * 0.36f, h * 0.62f), Offset(w * 0.78f, h * 0.16f), w * 0.08f, StrokeCap.Round)
            drawLine(Color(0xFF64748B), Offset(w * 0.64f, h * 0.62f), Offset(w * 0.22f, h * 0.16f), w * 0.08f, StrokeCap.Round)
            drawCircle(Color(0xFFEF4444), w * 0.13f, Offset(w * 0.30f, h * 0.74f), style = Stroke(w * 0.065f))
            drawCircle(Color(0xFFEF4444), w * 0.13f, Offset(w * 0.70f, h * 0.74f), style = Stroke(w * 0.065f))
            drawCircle(Color(0xFF1E293B), w * 0.04f, Offset(cx, h * 0.45f))
        }
    }
}
