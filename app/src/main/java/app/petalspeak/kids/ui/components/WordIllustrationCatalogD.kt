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
 * Dedicated illustrations (Catalog D):
 * CLIL matching pairs — Numbers, Geometric Shapes, Weather, Senses, Baby Animals,
 * Classroom Actions, Tastes/Snacks, and Playground Games (100% of all 179 JSON keys covered!).
 */
internal fun DrawScope.drawCatalogDIllustration(key: String, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f

    when (key) {
        // ---- GEOMETRIC SHAPES ----
        "circle" -> {
            drawCircle(Color(0xFF0EA5E9), w * 0.34f, Offset(cx, cy))
            drawCircle(Color(0xFF0369A1), w * 0.34f, Offset(cx, cy), style = Stroke(w * 0.05f))
        }
        "square" -> {
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF047857), Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), CornerRadius(w * 0.06f), style = Stroke(w * 0.05f))
        }
        "triangle" -> {
            val t = Path().apply { moveTo(cx, h * 0.14f); lineTo(w * 0.86f, h * 0.84f); lineTo(w * 0.14f, h * 0.84f); close() }
            drawPath(t, Color(0xFFF59E0B))
            drawPath(t, Color(0xFFB45309), style = Stroke(w * 0.05f))
        }
        "rectangle" -> {
            drawRoundRect(Color(0xFF8B5CF6), Offset(w * 0.10f, h * 0.26f), Size(w * 0.80f, h * 0.48f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF6D28D9), Offset(w * 0.10f, h * 0.26f), Size(w * 0.80f, h * 0.48f), CornerRadius(w * 0.06f), style = Stroke(w * 0.05f))
        }

        // ---- NUMBERS (visual colorful counting dots + tile!) ----
        "one", "two", "three", "four", "five", "ten", "eleven", "twelve", "fifteen", "twenty" -> {
            val bg = when (key) {
                "one", "eleven" -> Color(0xFF0891B2)
                "two", "twelve" -> Color(0xFF7C3AED)
                "three", "fifteen" -> Color(0xFF10B981)
                "five" -> Color(0xFFEC4899)
                "ten" -> Color(0xFF2563EB)
                else -> Color(0xFFF59E0B)
            }
            drawRoundRect(bg, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), CornerRadius(w * 0.18f))
            val dots = when (key) {
                "one" -> listOf(Offset(cx, cy))
                "two" -> listOf(Offset(w * 0.34f, cy), Offset(w * 0.66f, cy))
                "three" -> listOf(Offset(cx, h * 0.30f), Offset(w * 0.32f, h * 0.66f), Offset(w * 0.68f, h * 0.66f))
                "four" -> listOf(Offset(w * 0.34f, h * 0.34f), Offset(w * 0.66f, h * 0.34f), Offset(w * 0.34f, h * 0.66f), Offset(w * 0.66f, h * 0.66f))
                "five" -> listOf(
                    Offset(w * 0.32f, h * 0.32f), Offset(w * 0.68f, h * 0.32f),
                    Offset(cx, cy),
                    Offset(w * 0.32f, h * 0.68f), Offset(w * 0.68f, h * 0.68f),
                )
                "ten" -> listOf(
                    Offset(w * 0.24f, h * 0.38f), Offset(w * 0.37f, h * 0.38f), Offset(cx, h * 0.38f), Offset(w * 0.63f, h * 0.38f), Offset(w * 0.76f, h * 0.38f),
                    Offset(w * 0.24f, h * 0.62f), Offset(w * 0.37f, h * 0.62f), Offset(cx, h * 0.62f), Offset(w * 0.63f, h * 0.62f), Offset(w * 0.76f, h * 0.62f),
                )
                else -> listOf(
                    Offset(w * 0.30f, h * 0.32f), Offset(cx, h * 0.32f), Offset(w * 0.70f, h * 0.32f),
                    Offset(w * 0.30f, h * 0.56f), Offset(cx, h * 0.56f), Offset(w * 0.70f, h * 0.56f),
                )
            }
            val r = when {
                dots.size <= 4 -> w * 0.095f
                dots.size == 5 -> w * 0.080f
                dots.size == 10 -> w * 0.048f
                else -> w * 0.065f
            }
            dots.forEach { drawCircle(Color.White, r, it) }
            if (key in listOf("eleven", "twelve", "fifteen", "twenty")) {
                // Extra golden 10+ bar underneath!
                drawRoundRect(Color(0xFFFDE047), Offset(w * 0.24f, h * 0.70f), Size(w * 0.52f, h * 0.10f), CornerRadius(w * 0.05f))
            }
        }

        // ---- WEATHER ----
        "hot" -> {
            drawCircle(Color(0xFFFACC15), w * 0.24f, Offset(cx, cy))
            for (deg in 0 until 360 step 45) {
                val rad = Math.toRadians(deg.toDouble())
                val x1 = cx + (w * 0.30f * kotlin.math.cos(rad)).toFloat()
                val y1 = cy + (h * 0.30f * kotlin.math.sin(rad)).toFloat()
                val x2 = cx + (w * 0.42f * kotlin.math.cos(rad)).toFloat()
                val y2 = cy + (h * 0.42f * kotlin.math.sin(rad)).toFloat()
                drawLine(Color(0xFFF97316), Offset(x1, y1), Offset(x2, y2), w * 0.055f, StrokeCap.Round)
            }
        }
        "cold" -> {
            // Crisp cyan snowflake
            for (deg in listOf(0, 60, 120)) {
                val rad = Math.toRadians(deg.toDouble())
                val dx = (w * 0.36f * kotlin.math.cos(rad)).toFloat()
                val dy = (h * 0.36f * kotlin.math.sin(rad)).toFloat()
                drawLine(Color(0xFF0284C7), Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), w * 0.06f, StrokeCap.Round)
            }
            drawCircle(Color(0xFFBAE6FD), w * 0.11f, Offset(cx, cy))
        }
        "wet" -> {
            // Rain cloud + blue rain drops
            drawCircle(Color(0xFF94A3B8), w * 0.17f, Offset(w * 0.34f, h * 0.36f))
            drawCircle(Color(0xFF94A3B8), w * 0.21f, Offset(cx, h * 0.30f))
            drawCircle(Color(0xFF94A3B8), w * 0.17f, Offset(w * 0.68f, h * 0.36f))
            for (rx in listOf(0.30f, 0.50f, 0.70f)) {
                drawLine(Color(0xFF0EA5E9), Offset(w * rx, h * 0.56f), Offset(w * (rx - 0.05f), h * 0.78f), w * 0.065f, StrokeCap.Round)
            }
        }
        "dry" -> {
            // Warm desert dune + bright sun
            drawCircle(Color(0xFFF59E0B), w * 0.14f, Offset(w * 0.72f, h * 0.28f))
            val dune = Path().apply {
                moveTo(w * 0.08f, h * 0.84f); quadraticTo(w * 0.36f, h * 0.44f, w * 0.64f, h * 0.72f)
                quadraticTo(w * 0.80f, h * 0.54f, w * 0.92f, h * 0.84f); close()
            }
            drawPath(dune, Color(0xFFD97706))
        }

        // ---- BABY ANIMALS ----
        "chick" -> {
            drawCircle(Color(0xFFFACC15), w * 0.28f, Offset(cx, h * 0.52f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.40f, h * 0.46f))
            drawCircle(Color(0xFF0F172A), w * 0.045f, Offset(w * 0.60f, h * 0.46f))
            val beak = Path().apply { moveTo(w * 0.45f, h * 0.54f); lineTo(w * 0.55f, h * 0.54f); lineTo(cx, h * 0.64f); close() }
            drawPath(beak, Color(0xFFEA580C))
            // Cracked eggshell bottom!
            drawArc(Color.White, 0f, 180f, true, Offset(w * 0.18f, h * 0.56f), Size(w * 0.64f, h * 0.32f))
        }
        "puppy" -> drawCatalogCIllustration("dog", accent)
        "kitten" -> drawCatalogCIllustration("cat", accent)
        "calf" -> drawCatalogCIllustration("cow", accent)

        // ---- FIVE SENSES & CLASSROOM VERBS ----
        "see", "look" -> drawCatalogBIllustration("eye", accent)
        "hear", "listen" -> {
            drawCatalogBIllustration("ear", accent)
            drawArc(Color(0xFF0891B2), -40f, 80f, false, Offset(w * 0.64f, h * 0.28f), Size(w * 0.26f, h * 0.44f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
        }
        "smell" -> drawCatalogBIllustration("nose", accent)
        "taste" -> drawCatalogBIllustration("mouth", accent)
        "say" -> {
            // Friendly speech bubble
            drawOval(Color(0xFF0891B2), Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.56f))
            val tail = Path().apply { moveTo(w * 0.32f, h * 0.66f); lineTo(w * 0.20f, h * 0.86f); lineTo(w * 0.48f, h * 0.70f); close() }
            drawPath(tail, Color(0xFF0891B2))
            drawCircle(Color.White, w * 0.055f, Offset(w * 0.34f, h * 0.44f))
            drawCircle(Color.White, w * 0.055f, Offset(cx, h * 0.44f))
            drawCircle(Color.White, w * 0.055f, Offset(w * 0.66f, h * 0.44f))
        }
        "point" -> {
            // Pointing index finger
            drawRoundRect(Color(0xFFFED7AA), Offset(w * 0.18f, h * 0.42f), Size(w * 0.40f, h * 0.32f), CornerRadius(w * 0.10f))
            drawLine(Color(0xFFFED7AA), Offset(w * 0.46f, h * 0.48f), Offset(w * 0.86f, h * 0.48f), w * 0.12f, StrokeCap.Round)
            drawCircle(Color(0xFFF59E0B), w * 0.07f, Offset(w * 0.88f, h * 0.32f))
        }

        // ---- TASTES & SNACKS ----
        "sweet" -> {
            // Colorful swirl lollipop
            drawLine(Color(0xFFCBD5E1), Offset(cx, h * 0.52f), Offset(cx, h * 0.88f), w * 0.06f, StrokeCap.Round)
            drawCircle(Color(0xFFEC4899), w * 0.26f, Offset(cx, h * 0.36f))
            drawCircle(Color.White, w * 0.17f, Offset(cx, h * 0.36f), style = Stroke(w * 0.05f))
            drawCircle(Color(0xFFFACC15), w * 0.08f, Offset(cx, h * 0.36f))
        }
        "salty" -> {
            // Salt shaker with sparkles
            drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.34f, h * 0.16f), Size(w * 0.32f, h * 0.14f), CornerRadius(w * 0.06f))
            drawRoundRect(Color.White, Offset(w * 0.28f, h * 0.30f), Size(w * 0.44f, h * 0.54f), CornerRadius(w * 0.09f))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.28f, h * 0.30f), Size(w * 0.44f, h * 0.54f), CornerRadius(w * 0.09f), style = Stroke(w * 0.04f))
        }
        "chocolate" -> {
            drawRoundRect(Color(0xFF78350F), Offset(w * 0.22f, h * 0.14f), Size(w * 0.56f, h * 0.72f), CornerRadius(w * 0.07f))
            drawLine(Color(0xFF451A03), Offset(cx, h * 0.14f), Offset(cx, h * 0.86f), w * 0.035f)
            drawLine(Color(0xFF451A03), Offset(w * 0.22f, h * 0.38f), Offset(w * 0.78f, h * 0.38f), w * 0.035f)
            drawLine(Color(0xFF451A03), Offset(w * 0.22f, h * 0.62f), Offset(w * 0.78f, h * 0.62f), w * 0.035f)
        }
        "chips" -> {
            drawRoundRect(Color(0xFFEF4444), Offset(w * 0.22f, h * 0.28f), Size(w * 0.56f, h * 0.58f), CornerRadius(w * 0.08f))
            for (dx in listOf(0.32f, 0.46f, 0.60f)) {
                drawOval(Color(0xFFFACC15), Offset(w * dx, h * 0.14f), Size(w * 0.16f, h * 0.22f))
            }
        }

        // ---- PLAYGROUND GAMES ----
        "hopscotch" -> {
            val cols = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF0EA5E9))
            drawRoundRect(cols[0], Offset(w * 0.36f, h * 0.12f), Size(w * 0.28f, h * 0.22f), CornerRadius(w * 0.04f))
            drawRoundRect(cols[1], Offset(w * 0.20f, h * 0.38f), Size(w * 0.28f, h * 0.22f), CornerRadius(w * 0.04f))
            drawRoundRect(cols[2], Offset(w * 0.52f, h * 0.38f), Size(w * 0.28f, h * 0.22f), CornerRadius(w * 0.04f))
            drawRoundRect(cols[3], Offset(w * 0.36f, h * 0.64f), Size(w * 0.28f, h * 0.22f), CornerRadius(w * 0.04f))
        }
        "jump_rope" -> {
            drawArc(Color(0xFFEC4899), 180f, 180f, false, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.64f), style = Stroke(w * 0.06f, cap = StrokeCap.Round))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.10f, h * 0.48f), Size(w * 0.12f, h * 0.30f), CornerRadius(w * 0.05f))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.78f, h * 0.48f), Size(w * 0.12f, h * 0.30f), CornerRadius(w * 0.05f))
        }
        "tag" -> {
            drawCatalogCIllustration("running", accent)
            drawCircle(Color(0xFFFACC15), w * 0.08f, Offset(w * 0.80f, h * 0.22f))
        }
        "exercise" -> {
            // Colorful kid dumbbell!
            drawLine(Color(0xFF64748B), Offset(w * 0.22f, cy), Offset(w * 0.78f, cy), w * 0.09f, StrokeCap.Round)
            drawRoundRect(Color(0xFF0891B2), Offset(w * 0.12f, h * 0.28f), Size(w * 0.16f, h * 0.44f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF0891B2), Offset(w * 0.72f, h * 0.28f), Size(w * 0.16f, h * 0.44f), CornerRadius(w * 0.06f))
        }
    }
}
