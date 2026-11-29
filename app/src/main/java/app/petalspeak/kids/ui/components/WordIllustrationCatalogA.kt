package app.petalspeak.kids.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import app.petalspeak.kids.core.theme.PetalColors

/**
 * Dedicated illustrations (Catalog A):
 * Colors, Classroom Items, Welcome Greetings & Actions, Family & People.
 */
internal fun DrawScope.drawCatalogAIllustration(key: String, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f

    when (key) {
        // ---- COLORS (paint splash / crayon palette blob) ----
        "red", "blue", "yellow", "green", "orange_color", "purple", "pink", "brown", "black", "white" -> {
            val swatch = when (key) {
                "red" -> Color(0xFFEF4444)
                "blue" -> Color(0xFF2563EB)
                "yellow" -> Color(0xFFFACC15)
                "green" -> Color(0xFF16A34A)
                "orange_color" -> Color(0xFFF97316)
                "purple" -> Color(0xFF9333EA)
                "pink" -> Color(0xFFEC4899)
                "brown" -> Color(0xFF92400E)
                "black" -> Color(0xFF1E293B)
                else -> Color(0xFFFFFFFF)
            }
            // Paint splash drops around central blob
            drawCircle(swatch, w * 0.34f, Offset(cx, cy + h * 0.04f))
            drawCircle(swatch, w * 0.11f, Offset(w * 0.20f, h * 0.28f))
            drawCircle(swatch, w * 0.08f, Offset(w * 0.82f, h * 0.25f))
            drawCircle(swatch, w * 0.09f, Offset(w * 0.80f, h * 0.78f))
            drawCircle(Color(0xFF334155).copy(alpha = 0.22f), w * 0.34f, Offset(cx, cy + h * 0.04f), style = Stroke(w * 0.03f))
            drawOval(Color.White.copy(alpha = 0.45f), Offset(w * 0.30f, h * 0.30f), Size(w * 0.18f, h * 0.11f))
        }

        // ---- CLASSROOM OBJECTS ----
        "backpack" -> {
            drawArc(Color(0xFF0369A1), 180f, 180f, false, Offset(w * 0.34f, h * 0.08f), Size(w * 0.32f, h * 0.24f), style = Stroke(w * 0.07f, cap = StrokeCap.Round))
            drawRoundRect(Color(0xFF0284C7), Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.68f), CornerRadius(w * 0.16f))
            drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.26f, h * 0.24f), Size(w * 0.48f, h * 0.24f), CornerRadius(w * 0.12f))
            drawRoundRect(Color(0xFFFEF08A), Offset(w * 0.28f, h * 0.54f), Size(w * 0.44f, h * 0.24f), CornerRadius(w * 0.09f))
            drawLine(Color(0xFF0369A1), Offset(w * 0.32f, h * 0.61f), Offset(w * 0.68f, h * 0.61f), w * 0.035f, StrokeCap.Round)
        }

        "book" -> {
            drawRoundRect(Color(0xFF16A34A), Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.70f), CornerRadius(w * 0.09f))
            drawRoundRect(Color(0xFF15803D), Offset(w * 0.16f, h * 0.16f), Size(w * 0.14f, h * 0.70f), CornerRadius(w * 0.06f))
            drawRoundRect(Color.White, Offset(w * 0.32f, h * 0.24f), Size(w * 0.44f, h * 0.52f), CornerRadius(w * 0.05f))
            drawLine(Color(0xFF16A34A), Offset(w * 0.38f, h * 0.38f), Offset(w * 0.70f, h * 0.38f), w * 0.04f, StrokeCap.Round)
            drawLine(Color(0xFF86EFAC), Offset(w * 0.38f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), w * 0.04f, StrokeCap.Round)
            drawLine(Color(0xFF86EFAC), Offset(w * 0.38f, h * 0.62f), Offset(w * 0.60f, h * 0.62f), w * 0.04f, StrokeCap.Round)
        }

        "chair" -> {
            val wood = Color(0xFFB45309)
            val woodLight = Color(0xFFD97706)
            // Backrest
            drawRoundRect(woodLight, Offset(w * 0.24f, h * 0.14f), Size(w * 0.52f, h * 0.18f), CornerRadius(w * 0.06f))
            drawLine(wood, Offset(w * 0.28f, h * 0.18f), Offset(w * 0.28f, h * 0.88f), w * 0.08f, StrokeCap.Round)
            drawLine(wood, Offset(w * 0.72f, h * 0.18f), Offset(w * 0.72f, h * 0.55f), w * 0.08f, StrokeCap.Round)
            // Seat
            drawRoundRect(woodLight, Offset(w * 0.22f, h * 0.50f), Size(w * 0.58f, h * 0.12f), CornerRadius(w * 0.05f))
            // Front legs
            drawLine(wood, Offset(w * 0.74f, h * 0.58f), Offset(w * 0.74f, h * 0.88f), w * 0.08f, StrokeCap.Round)
            drawLine(wood, Offset(w * 0.42f, h * 0.60f), Offset(w * 0.42f, h * 0.82f), w * 0.06f, StrokeCap.Round)
        }

        "crayon" -> {
            rotate(-35f, Offset(cx, cy)) {
                drawRoundRect(Color(0xFFEF4444), Offset(w * 0.16f, h * 0.36f), Size(w * 0.54f, h * 0.28f), CornerRadius(w * 0.05f))
                drawRect(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.36f), Size(w * 0.06f, h * 0.28f))
                drawRect(Color(0xFF1E293B), Offset(w * 0.56f, h * 0.36f), Size(w * 0.06f, h * 0.28f))
                drawOval(Color(0xFFFCA5A5), Offset(w * 0.34f, h * 0.42f), Size(w * 0.18f, h * 0.16f))
                val tip = Path().apply {
                    moveTo(w * 0.70f, h * 0.36f)
                    lineTo(w * 0.90f, h * 0.46f)
                    lineTo(w * 0.90f, h * 0.54f)
                    lineTo(w * 0.70f, h * 0.64f)
                    close()
                }
                drawPath(tip, Color(0xFFDC2626))
            }
        }

        "desk" -> {
            // Tabletop
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.10f, h * 0.30f), Size(w * 0.80f, h * 0.14f), CornerRadius(w * 0.05f))
            // Drawer compartment
            drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.16f, h * 0.44f), Size(w * 0.68f, h * 0.16f), CornerRadius(w * 0.04f))
            drawCircle(Color.White, w * 0.035f, Offset(cx, h * 0.52f))
            // Legs
            drawLine(Color(0xFF78350F), Offset(w * 0.18f, h * 0.44f), Offset(w * 0.18f, h * 0.86f), w * 0.075f, StrokeCap.Round)
            drawLine(Color(0xFF78350F), Offset(w * 0.82f, h * 0.44f), Offset(w * 0.82f, h * 0.86f), w * 0.075f, StrokeCap.Round)
        }

        "door" -> {
            drawRoundRect(Color(0xFF92400E), Offset(w * 0.22f, h * 0.10f), Size(w * 0.56f, h * 0.82f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFFB45309), Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.28f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFFB45309), Offset(w * 0.28f, h * 0.52f), Size(w * 0.44f, h * 0.32f), CornerRadius(w * 0.04f))
            drawCircle(Color(0xFFFACC15), w * 0.055f, Offset(w * 0.67f, h * 0.54f))
        }

        "eraser" -> {
            rotate(-24f, Offset(cx, cy)) {
                drawRoundRect(Color(0xFFF472B6), Offset(w * 0.14f, h * 0.32f), Size(w * 0.46f, h * 0.36f), CornerRadius(w * 0.08f))
                drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.52f, h * 0.32f), Size(w * 0.34f, h * 0.36f), CornerRadius(w * 0.08f))
                drawRect(Color.White, Offset(w * 0.50f, h * 0.32f), Size(w * 0.06f, h * 0.36f))
            }
        }

        "marker" -> {
            rotate(-35f, Offset(cx, cy)) {
                drawRoundRect(Color.White, Offset(w * 0.14f, h * 0.34f), Size(w * 0.50f, h * 0.32f), CornerRadius(w * 0.06f))
                drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.14f, h * 0.34f), Size(w * 0.14f, h * 0.32f), CornerRadius(w * 0.06f))
                drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.62f, h * 0.38f), Size(w * 0.14f, h * 0.24f), CornerRadius(w * 0.04f))
                val nib = Path().apply {
                    moveTo(w * 0.76f, h * 0.42f)
                    lineTo(w * 0.89f, h * 0.46f)
                    lineTo(w * 0.89f, h * 0.54f)
                    lineTo(w * 0.76f, h * 0.58f)
                    close()
                }
                drawPath(nib, Color(0xFF6D28D9))
            }
        }

        "pen" -> {
            rotate(-40f, Offset(cx, cy)) {
                drawRoundRect(Color(0xFF1D4ED8), Offset(w * 0.14f, h * 0.40f), Size(w * 0.60f, h * 0.20f), CornerRadius(w * 0.08f))
                drawLine(Color(0xFFFACC15), Offset(w * 0.24f, h * 0.36f), Offset(w * 0.52f, h * 0.36f), w * 0.04f, StrokeCap.Round)
                val tip = Path().apply {
                    moveTo(w * 0.74f, h * 0.40f)
                    lineTo(w * 0.90f, h * 0.50f)
                    lineTo(w * 0.74f, h * 0.60f)
                    close()
                }
                drawPath(tip, Color(0xFFCBD5E1))
                drawCircle(Color(0xFF1E3A8A), w * 0.025f, Offset(w * 0.89f, h * 0.50f))
            }
        }

        "pencil" -> {
            rotate(-38f, Offset(cx, cy)) {
                drawRoundRect(Color(0xFFF472B6), Offset(w * 0.10f, h * 0.38f), Size(w * 0.12f, h * 0.24f), CornerRadius(w * 0.05f))
                drawRect(Color(0xFFCBD5E1), Offset(w * 0.20f, h * 0.38f), Size(w * 0.07f, h * 0.24f))
                drawRect(Color(0xFFFBBF24), Offset(w * 0.27f, h * 0.38f), Size(w * 0.45f, h * 0.24f))
                val wood = Path().apply {
                    moveTo(w * 0.72f, h * 0.38f)
                    lineTo(w * 0.91f, h * 0.50f)
                    lineTo(w * 0.72f, h * 0.62f)
                    close()
                }
                drawPath(wood, Color(0xFFFDE68A))
                val lead = Path().apply {
                    moveTo(w * 0.84f, h * 0.46f)
                    lineTo(w * 0.91f, h * 0.50f)
                    lineTo(w * 0.84f, h * 0.54f)
                    close()
                }
                drawPath(lead, Color(0xFF1E293B))
            }
        }

        "ruler" -> {
            rotate(-28f, Offset(cx, cy)) {
                drawRoundRect(Color(0xFFFACC15), Offset(w * 0.10f, h * 0.35f), Size(w * 0.80f, h * 0.30f), CornerRadius(w * 0.05f))
                for (i in 0..7) {
                    val tx = w * (0.18f + i * 0.09f)
                    val len = if (i % 2 == 0) h * 0.12f else h * 0.07f
                    drawLine(Color(0xFF78350F), Offset(tx, h * 0.35f), Offset(tx, h * 0.35f + len), w * 0.025f)
                }
            }
        }

        "window" -> {
            drawRoundRect(Color(0xFF0284C7), Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.21f, h * 0.21f), Size(w * 0.58f, h * 0.58f), CornerRadius(w * 0.04f))
            // Sun shining outside window
            drawCircle(Color(0xFFFACC15), w * 0.09f, Offset(w * 0.64f, h * 0.34f))
            // Window panes crossbars
            drawLine(Color.White, Offset(cx, h * 0.18f), Offset(cx, h * 0.82f), w * 0.055f)
            drawLine(Color.White, Offset(w * 0.18f, cy), Offset(w * 0.82f, cy), w * 0.055f)
        }

        // ---- WELCOME GREETINGS & CLASSROOM ACTIONS ----
        "hello" -> {
            drawKidFace(cx - w * 0.06f, h * 0.48f, w * 0.24f)
            // Waving hand on right
            drawCircle(Color(0xFFFED7AA), w * 0.11f, Offset(w * 0.78f, h * 0.42f))
            drawArc(PetalColors.SkyBlue, -70f, 80f, false, Offset(w * 0.68f, h * 0.22f), Size(w * 0.24f, h * 0.24f), style = Stroke(w * 0.04f, cap = StrokeCap.Round))
            drawArc(PetalColors.SunnyGold, -65f, 70f, false, Offset(w * 0.74f, h * 0.16f), Size(w * 0.24f, h * 0.24f), style = Stroke(w * 0.035f, cap = StrokeCap.Round))
        }

        "goodbye" -> {
            // Open palm waving with sunset/bye arc
            drawCircle(Color(0xFFFDE68A), w * 0.28f, Offset(w * 0.30f, h * 0.32f))
            drawRoundRect(Color(0xFFFED7AA), Offset(w * 0.40f, h * 0.42f), Size(w * 0.28f, h * 0.36f), CornerRadius(w * 0.10f))
            for (i in 0..3) {
                drawLine(Color(0xFFFED7AA), Offset(w * (0.44f + i * 0.07f), h * 0.44f), Offset(w * (0.44f + i * 0.07f), h * 0.24f), w * 0.06f, StrokeCap.Round)
            }
            drawArc(Color(0xFFF97316), -40f, 90f, false, Offset(w * 0.62f, h * 0.18f), Size(w * 0.26f, h * 0.28f), style = Stroke(w * 0.04f, cap = StrokeCap.Round))
        }

        "friend" -> {
            drawKidFace(w * 0.34f, h * 0.42f, w * 0.18f, hair = Color(0xFF7C2D12))
            drawKidFace(w * 0.66f, h * 0.42f, w * 0.18f, hair = Color(0xFF1E293B), isGirl = true)
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.18f, h * 0.62f), Size(w * 0.30f, h * 0.26f), CornerRadius(w * 0.10f))
            drawRoundRect(Color(0xFFF43F5E), Offset(w * 0.52f, h * 0.62f), Size(w * 0.30f, h * 0.26f), CornerRadius(w * 0.10f))
            // Little heart above friends
            drawCircle(Color(0xFFF43F5E), w * 0.055f, Offset(w * 0.47f, h * 0.18f))
            drawCircle(Color(0xFFF43F5E), w * 0.055f, Offset(w * 0.53f, h * 0.18f))
        }

        "teacher" -> {
            // Green chalkboard behind teacher
            drawRoundRect(Color(0xFF15803D), Offset(w * 0.08f, h * 0.12f), Size(w * 0.56f, h * 0.44f), CornerRadius(w * 0.06f))
            drawLine(Color.White, Offset(w * 0.16f, h * 0.26f), Offset(w * 0.48f, h * 0.26f), w * 0.03f, StrokeCap.Round)
            drawLine(Color(0xFFFDE047), Offset(w * 0.16f, h * 0.38f), Offset(w * 0.40f, h * 0.38f), w * 0.03f, StrokeCap.Round)
            drawKidFace(w * 0.68f, h * 0.40f, w * 0.19f, isGirl = true, hasGlasses = true)
            drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.48f, h * 0.60f), Size(w * 0.40f, h * 0.30f), CornerRadius(w * 0.12f))
        }

        "student" -> {
            drawKidFace(cx, h * 0.36f, w * 0.20f)
            // Backpack straps + open notebook
            drawRoundRect(Color(0xFF0284C7), Offset(w * 0.24f, h * 0.58f), Size(w * 0.52f, h * 0.30f), CornerRadius(w * 0.12f))
            drawRoundRect(Color(0xFFFEF08A), Offset(w * 0.34f, h * 0.66f), Size(w * 0.32f, h * 0.22f), CornerRadius(w * 0.04f))
        }

        "clap_your_hands" -> {
            rotate(-22f, Offset(w * 0.36f, h * 0.56f)) {
                drawRoundRect(Color(0xFFFED7AA), Offset(w * 0.22f, h * 0.38f), Size(w * 0.22f, h * 0.38f), CornerRadius(w * 0.09f))
            }
            rotate(22f, Offset(w * 0.64f, h * 0.56f)) {
                drawRoundRect(Color(0xFFFDBA74), Offset(w * 0.56f, h * 0.38f), Size(w * 0.22f, h * 0.38f), CornerRadius(w * 0.09f))
            }
            // Sound burst lines at top
            drawLine(Color(0xFFF59E0B), Offset(cx, h * 0.12f), Offset(cx, h * 0.26f), w * 0.045f, StrokeCap.Round)
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.32f, h * 0.18f), Offset(w * 0.40f, h * 0.28f), w * 0.045f, StrokeCap.Round)
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.68f, h * 0.18f), Offset(w * 0.60f, h * 0.28f), w * 0.045f, StrokeCap.Round)
        }

        "raise_your_hand" -> {
            drawKidFace(w * 0.42f, h * 0.52f, w * 0.18f)
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.24f, h * 0.72f), Size(w * 0.36f, h * 0.20f), CornerRadius(w * 0.08f))
            // Raised arm straight up!
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.60f, h * 0.72f), Offset(w * 0.74f, h * 0.28f), w * 0.09f, StrokeCap.Round)
            drawCircle(Color(0xFFFED7AA), w * 0.09f, Offset(w * 0.75f, h * 0.22f))
        }

        "sit_down" -> {
            // Chair + seated stick/cartoon kid + down arrow
            drawLine(Color(0xFFB45309), Offset(w * 0.24f, h * 0.44f), Offset(w * 0.24f, h * 0.86f), w * 0.07f, StrokeCap.Round)
            drawLine(Color(0xFFB45309), Offset(w * 0.24f, h * 0.66f), Offset(w * 0.58f, h * 0.66f), w * 0.07f, StrokeCap.Round)
            drawLine(Color(0xFFB45309), Offset(w * 0.56f, h * 0.66f), Offset(w * 0.56f, h * 0.86f), w * 0.07f, StrokeCap.Round)
            drawCircle(Color(0xFFFED7AA), w * 0.12f, Offset(w * 0.38f, h * 0.34f))
            drawLine(Color(0xFF0284C7), Offset(w * 0.38f, h * 0.46f), Offset(w * 0.38f, h * 0.64f), w * 0.09f, StrokeCap.Round)
            drawLine(Color(0xFF0284C7), Offset(w * 0.38f, h * 0.64f), Offset(w * 0.64f, h * 0.64f), w * 0.08f, StrokeCap.Round)
            // Downward arrow
            drawLine(Color(0xFF16A34A), Offset(w * 0.78f, h * 0.24f), Offset(w * 0.78f, h * 0.56f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFF16A34A), Offset(w * 0.68f, h * 0.46f), Offset(w * 0.78f, h * 0.58f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFF16A34A), Offset(w * 0.88f, h * 0.46f), Offset(w * 0.78f, h * 0.58f), w * 0.06f, StrokeCap.Round)
        }

        "stand_up" -> {
            drawCircle(Color(0xFFFED7AA), w * 0.12f, Offset(w * 0.40f, h * 0.24f))
            drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.30f, h * 0.38f), Size(w * 0.20f, h * 0.28f), CornerRadius(w * 0.07f))
            drawLine(Color(0xFF1E3A8A), Offset(w * 0.35f, h * 0.66f), Offset(w * 0.35f, h * 0.88f), w * 0.07f, StrokeCap.Round)
            drawLine(Color(0xFF1E3A8A), Offset(w * 0.45f, h * 0.66f), Offset(w * 0.45f, h * 0.88f), w * 0.07f, StrokeCap.Round)
            // Upward arrow
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.76f, h * 0.64f), Offset(w * 0.76f, h * 0.28f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.66f, h * 0.38f), Offset(w * 0.76f, h * 0.26f), w * 0.06f, StrokeCap.Round)
            drawLine(Color(0xFF0EA5E9), Offset(w * 0.86f, h * 0.38f), Offset(w * 0.76f, h * 0.26f), w * 0.06f, StrokeCap.Round)
        }

        "turn_around" -> {
            drawArc(Color(0xFF0EA5E9), -30f, 290f, false, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), style = Stroke(w * 0.08f, cap = StrokeCap.Round))
            // Arrowhead
            val arrow = Path().apply {
                moveTo(w * 0.74f, h * 0.18f)
                lineTo(w * 0.88f, h * 0.34f)
                lineTo(w * 0.68f, h * 0.36f)
                close()
            }
            drawPath(arrow, Color(0xFF0EA5E9))
            drawKidFace(cx, cy, w * 0.17f)
        }

        // ---- FAMILY & PEOPLE (each member uniquely recognizable!) ----
        "mother" -> {
            drawKidFace(cx, h * 0.38f, w * 0.22f, hair = Color(0xFF78350F), isGirl = true)
            drawRoundRect(Color(0xFFEC4899), Offset(w * 0.22f, h * 0.60f), Size(w * 0.56f, h * 0.30f), CornerRadius(w * 0.14f))
            // Pearl necklace dots
            for (i in -2..2) drawCircle(Color.White, w * 0.025f, Offset(cx + i * w * 0.07f, h * 0.66f))
        }

        "father" -> {
            drawKidFace(cx, h * 0.38f, w * 0.22f, hair = Color(0xFF334155), hasBeard = true)
            drawRoundRect(Color(0xFF1D4ED8), Offset(w * 0.22f, h * 0.60f), Size(w * 0.56f, h * 0.30f), CornerRadius(w * 0.14f))
            // Tie
            val tie = Path().apply {
                moveTo(cx, h * 0.62f); lineTo(cx + w * 0.06f, h * 0.82f); lineTo(cx, h * 0.88f); lineTo(cx - w * 0.06f, h * 0.82f); close()
            }
            drawPath(tie, Color(0xFFFACC15))
        }

        "brother" -> {
            drawKidFace(cx, h * 0.42f, w * 0.20f, hair = Color(0xFF92400E))
            // Baseball cap visor
            drawArc(Color(0xFF16A34A), 180f, 180f, true, Offset(w * 0.30f, h * 0.14f), Size(w * 0.40f, h * 0.24f))
            drawLine(Color(0xFF15803D), Offset(w * 0.30f, h * 0.26f), Offset(w * 0.78f, h * 0.26f), w * 0.05f, StrokeCap.Round)
            drawRoundRect(Color(0xFF22C55E), Offset(w * 0.26f, h * 0.64f), Size(w * 0.48f, h * 0.26f), CornerRadius(w * 0.12f))
        }

        "sister" -> {
            // Twin pigtails with ribbons!
            drawCircle(Color(0xFF7C2D12), w * 0.11f, Offset(w * 0.22f, h * 0.38f))
            drawCircle(Color(0xFF7C2D12), w * 0.11f, Offset(w * 0.78f, h * 0.38f))
            drawCircle(Color(0xFFF43F5E), w * 0.045f, Offset(w * 0.28f, h * 0.30f))
            drawCircle(Color(0xFFF43F5E), w * 0.045f, Offset(w * 0.72f, h * 0.30f))
            drawKidFace(cx, h * 0.42f, w * 0.20f, hair = Color(0xFF7C2D12))
            drawRoundRect(Color(0xFFA855F7), Offset(w * 0.26f, h * 0.64f), Size(w * 0.48f, h * 0.26f), CornerRadius(w * 0.12f))
        }

        "grandfather" -> {
            drawKidFace(cx, h * 0.40f, w * 0.22f, isElder = true, hasGlasses = true, hasBeard = true)
            drawRoundRect(Color(0xFF0D9488), Offset(w * 0.22f, h * 0.62f), Size(w * 0.56f, h * 0.28f), CornerRadius(w * 0.14f))
        }

        "grandmother" -> {
            drawKidFace(cx, h * 0.42f, w * 0.21f, isGirl = true, isElder = true, hasGlasses = true)
            drawRoundRect(Color(0xFF9333EA), Offset(w * 0.22f, h * 0.64f), Size(w * 0.56f, h * 0.26f), CornerRadius(w * 0.14f))
        }

        "me" -> {
            // Joyful kid pointing to self with star badge on shirt!
            drawKidFace(cx, h * 0.36f, w * 0.21f, hair = Color(0xFF1E293B))
            drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.24f, h * 0.58f), Size(w * 0.52f, h * 0.30f), CornerRadius(w * 0.12f))
            drawCircle(Color.White, w * 0.09f, Offset(cx, h * 0.73f))
            drawCircle(Color(0xFF0891B2), w * 0.045f, Offset(cx, h * 0.73f))
        }

        "boy" -> {
            drawKidFace(cx, h * 0.38f, w * 0.21f, hair = Color(0xFF451A03))
            drawRoundRect(Color(0xFF0284C7), Offset(w * 0.26f, h * 0.60f), Size(w * 0.48f, h * 0.28f), CornerRadius(w * 0.12f))
        }

        "girl" -> {
            drawKidFace(cx, h * 0.38f, w * 0.21f, hair = Color(0xFF78350F), isGirl = true)
            drawRoundRect(Color(0xFFF43F5E), Offset(w * 0.26f, h * 0.60f), Size(w * 0.48f, h * 0.28f), CornerRadius(w * 0.12f))
        }

        "man" -> {
            drawKidFace(cx, h * 0.36f, w * 0.21f, hair = Color(0xFF1E293B), hasBeard = true)
            drawRoundRect(Color(0xFF334155), Offset(w * 0.20f, h * 0.58f), Size(w * 0.60f, h * 0.32f), CornerRadius(w * 0.12f))
            drawLine(Color.White, Offset(cx, h * 0.58f), Offset(cx, h * 0.88f), w * 0.04f)
        }

        "woman" -> {
            drawKidFace(cx, h * 0.36f, w * 0.21f, hair = Color(0xFF581C87), isGirl = true)
            drawRoundRect(Color(0xFF0D9488), Offset(w * 0.22f, h * 0.58f), Size(w * 0.56f, h * 0.32f), CornerRadius(w * 0.14f))
        }

        "photo_album" -> {
            drawRoundRect(Color(0xFF7C3AED), Offset(w * 0.12f, h * 0.18f), Size(w * 0.76f, h * 0.64f), CornerRadius(w * 0.09f))
            drawRoundRect(Color.White, Offset(w * 0.20f, h * 0.26f), Size(w * 0.28f, h * 0.48f), CornerRadius(w * 0.04f))
            drawRoundRect(Color.White, Offset(w * 0.52f, h * 0.26f), Size(w * 0.28f, h * 0.48f), CornerRadius(w * 0.04f))
            drawCircle(Color(0xFFF59E0B), w * 0.07f, Offset(w * 0.34f, h * 0.42f))
            drawCircle(Color(0xFFEC4899), w * 0.07f, Offset(w * 0.66f, h * 0.42f))
            drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.26f, h * 0.52f), Size(w * 0.16f, h * 0.16f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF10B981), Offset(w * 0.58f, h * 0.52f), Size(w * 0.16f, h * 0.16f), CornerRadius(w * 0.04f))
        }
    }
}
