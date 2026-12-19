package app.zabanino.kids.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal fun DrawScope.drawKidFace(
    cx: Float,
    cy: Float,
    r: Float,
    skin: Color = Color(0xFFFED7AA),
    hair: Color = Color(0xFF5C3A21),
    isGirl: Boolean = false,
    isElder: Boolean = false,
    hasGlasses: Boolean = false,
    hasBeard: Boolean = false,
) {
    val hairCol = if (isElder) Color(0xFFCBD5E1) else hair
    // Back hair for girls/women
    if (isGirl) {
        drawOval(
            color = hairCol,
            topLeft = Offset(cx - r * 1.18f, cy - r * 0.95f),
            size = androidx.compose.ui.geometry.Size(r * 2.36f, r * 2.15f),
        )
    }
    // Face circle
    drawCircle(skin, radius = r, center = Offset(cx, cy))
    // Top hair cap
    drawArc(
        color = hairCol,
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = true,
        topLeft = Offset(cx - r * 1.04f, cy - r * 1.08f),
        size = androidx.compose.ui.geometry.Size(r * 2.08f, r * 1.18f),
    )
    if (isElder && isGirl) {
        // Grandmother top bun
        drawCircle(hairCol, radius = r * 0.44f, center = Offset(cx, cy - r * 1.16f))
    }
    // Eyes
    drawCircle(Color(0xFF0F172A), r * 0.13f, Offset(cx - r * 0.34f, cy - r * 0.06f))
    drawCircle(Color(0xFF0F172A), r * 0.13f, Offset(cx + r * 0.34f, cy - r * 0.06f))
    // Glasses
    if (hasGlasses) {
        val gs = androidx.compose.ui.graphics.drawscope.Stroke(width = r * 0.12f)
        drawCircle(Color(0xFF0891B2), r * 0.28f, Offset(cx - r * 0.34f, cy - r * 0.06f), style = gs)
        drawCircle(Color(0xFF0891B2), r * 0.28f, Offset(cx + r * 0.34f, cy - r * 0.06f), style = gs)
        drawLine(Color(0xFF0891B2), Offset(cx - r * 0.06f, cy - r * 0.06f), Offset(cx + r * 0.06f, cy - r * 0.06f), r * 0.12f)
    }
    // Beard / mustache for father/man/grandfather
    if (hasBeard) {
        drawArc(
            color = hairCol,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = true,
            topLeft = Offset(cx - r * 0.72f, cy + r * 0.14f),
            size = androidx.compose.ui.geometry.Size(r * 1.44f, r * 0.82f),
        )
    }
    // Rosy cheeks
    drawCircle(Color(0xFFFB7185).copy(alpha = 0.45f), r * 0.15f, Offset(cx - r * 0.56f, cy + r * 0.20f))
    drawCircle(Color(0xFFFB7185).copy(alpha = 0.45f), r * 0.15f, Offset(cx + r * 0.56f, cy + r * 0.20f))
    // Smile
    drawArc(
        color = Color(0xFF9A3412),
        startAngle = 18f,
        sweepAngle = 144f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.34f, cy + r * 0.16f),
        size = androidx.compose.ui.geometry.Size(r * 0.68f, r * 0.38f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = r * 0.13f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        ),
    )
}
