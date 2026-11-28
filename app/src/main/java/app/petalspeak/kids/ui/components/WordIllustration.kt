package app.petalspeak.kids.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.petalspeak.kids.core.localization.EnglishText
import app.petalspeak.kids.core.theme.PetalColors

/**
 * Custom original 2D vector illustrations for curriculum vocabulary cards, lessons, and games.
 * Draws cohesive flat kid-friendly shapes per visualTag / category with zero external copyrighted imagery.
 */
@Composable
fun WordIllustration(
    visualTag: String,
    wordEn: String,
    accentColor: Color = PetalColors.SkyBlue,
    size: Dp = 72.dp,
    modifier: Modifier = Modifier,
) {
    val tag = visualTag.lowercase()
    val w = wordEn.lowercase()

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            // Colors (Welcome unit)
            tag.contains("color") || w in setOf("red", "blue", "yellow", "green", "orange", "purple", "pink", "brown", "black", "white") -> {
                val swatch = when (w) {
                    "red" -> Color(0xFFEF4444)
                    "blue" -> Color(0xFF3B82F6)
                    "yellow" -> Color(0xFFEAB308)
                    "green" -> Color(0xFF22C55E)
                    "orange" -> Color(0xFFF97316)
                    "purple" -> Color(0xFF9333EA)
                    "pink" -> Color(0xFFEC4899)
                    "brown" -> Color(0xFF92400E)
                    "black" -> Color(0xFF1E293B)
                    "white" -> Color(0xFFF8FAFC)
                    else -> accentColor
                }
                Canvas(modifier = Modifier.size(size * 0.72f)) {
                    drawCircle(swatch, radius = this.size.minDimension * 0.42f)
                    drawCircle(Color.White.copy(alpha = 0.35f), radius = this.size.minDimension * 0.12f, center = Offset(this.size.width * 0.36f, this.size.height * 0.34f))
                    drawCircle(Color(0xFF334155).copy(alpha = 0.2f), radius = this.size.minDimension * 0.42f, style = Stroke(3f))
                }
            }

            // Numbers
            tag.contains("number") || w in setOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten") -> {
                val num = when (w) {
                    "one" -> "1"; "two" -> "2"; "three" -> "3"; "four" -> "4"; "five" -> "5"
                    "six" -> "6"; "seven" -> "7"; "eight" -> "8"; "nine" -> "9"; "ten" -> "10"
                    else -> wordEn.take(2)
                }
                EnglishText(
                    text = num,
                    style = MaterialTheme.typography.displaySmall,
                    color = accentColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            // Classroom objects (Unit 1)
            tag.contains("classroom") || tag.contains("book") || tag.contains("pencil") || w in setOf("backpack", "book", "chair", "crayon", "desk", "eraser", "marker", "pen", "pencil", "ruler") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    when {
                        w.contains("pencil") || w.contains("crayon") || w.contains("pen") || w.contains("marker") -> {
                            drawRoundRect(PetalColors.SunnyGold, Offset(sw * 0.16f, sh * 0.36f), Size(sw * 0.56f, sh * 0.28f), CornerRadius(6f, 6f))
                            drawRoundRect(PetalColors.BerryPink, Offset(sw * 0.08f, sh * 0.36f), Size(sw * 0.12f, sh * 0.28f), CornerRadius(6f, 6f))
                            val tip = Path().apply {
                                moveTo(sw * 0.72f, sh * 0.36f)
                                lineTo(sw * 0.92f, sh * 0.50f)
                                lineTo(sw * 0.72f, sh * 0.64f)
                                close()
                            }
                            drawPath(tip, Color(0xFFFDE68A))
                        }
                        w.contains("backpack") -> {
                            drawRoundRect(accentColor, Offset(sw * 0.22f, sh * 0.20f), Size(sw * 0.56f, sh * 0.66f), CornerRadius(14f, 14f))
                            drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(sw * 0.30f, sh * 0.54f), Size(sw * 0.40f, sh * 0.22f), CornerRadius(8f, 8f))
                            drawArc(accentColor, 180f, 180f, false, Offset(sw * 0.36f, sh * 0.08f), Size(sw * 0.28f, sh * 0.22f), style = Stroke(5f))
                        }
                        else -> {
                            // Book / classroom board
                            drawRoundRect(accentColor, Offset(sw * 0.18f, sh * 0.18f), Size(sw * 0.64f, sh * 0.64f), CornerRadius(10f, 10f))
                            drawRoundRect(Color.White, Offset(sw * 0.28f, sh * 0.26f), Size(sw * 0.44f, sh * 0.48f), CornerRadius(6f, 6f))
                            drawLine(accentColor, Offset(sw * 0.34f, sh * 0.42f), Offset(sw * 0.66f, sh * 0.42f), 4f, StrokeCap.Round)
                            drawLine(accentColor, Offset(sw * 0.34f, sh * 0.56f), Offset(sw * 0.58f, sh * 0.56f), 4f, StrokeCap.Round)
                        }
                    }
                }
            }

            // Family & People (Unit 2)
            tag.contains("family") || tag.contains("person") || w in setOf("mom", "dad", "brother", "sister", "baby", "grandma", "grandpa", "parents", "family") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    drawCircle(Color(0xFFFED7AA), radius = sw * 0.22f, center = Offset(sw * 0.5f, sh * 0.32f))
                    drawArc(Color(0xFF7C2D12), 190f, 160f, true, Offset(sw * 0.28f, sh * 0.08f), Size(sw * 0.44f, sh * 0.28f))
                    drawRoundRect(accentColor, Offset(sw * 0.24f, sh * 0.56f), Size(sw * 0.52f, sh * 0.34f), CornerRadius(16f, 16f))
                    drawCircle(Color(0xFF1E293B), sw * 0.032f, Offset(sw * 0.42f, sh * 0.32f))
                    drawCircle(Color(0xFF1E293B), sw * 0.032f, Offset(sw * 0.58f, sh * 0.32f))
                    drawArc(Color(0xFF9A3412), 15f, 150f, false, Offset(sw * 0.40f, sh * 0.35f), Size(sw * 0.20f, sh * 0.11f), style = Stroke(3.5f, cap = StrokeCap.Round))
                }
            }

            // Body parts (Unit 3)
            tag.contains("body") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    drawCircle(Color(0xFFFDE68A), radius = sw * 0.36f, center = Offset(sw * 0.5f, sh * 0.5f))
                    drawCircle(Color.White, sw * 0.11f, Offset(sw * 0.36f, sh * 0.42f))
                    drawCircle(Color.White, sw * 0.11f, Offset(sw * 0.64f, sh * 0.42f))
                    drawCircle(accentColor, sw * 0.055f, Offset(sw * 0.36f, sh * 0.42f))
                    drawCircle(accentColor, sw * 0.055f, Offset(sw * 0.64f, sh * 0.42f))
                    drawArc(Color(0xFFB45309), 20f, 140f, false, Offset(sw * 0.35f, sh * 0.52f), Size(sw * 0.30f, sh * 0.18f), style = Stroke(4f, cap = StrokeCap.Round))
                }
            }

            // Clothes (Unit 4)
            tag.contains("clothes") || tag.contains("wear") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    val shirt = Path().apply {
                        moveTo(sw * 0.30f, sh * 0.20f)
                        lineTo(sw * 0.12f, sh * 0.36f)
                        lineTo(sw * 0.22f, sh * 0.50f)
                        lineTo(sw * 0.30f, sh * 0.44f)
                        lineTo(sw * 0.30f, sh * 0.84f)
                        lineTo(sw * 0.70f, sh * 0.84f)
                        lineTo(sw * 0.70f, sh * 0.44f)
                        lineTo(sw * 0.78f, sh * 0.50f)
                        lineTo(sw * 0.88f, sh * 0.36f)
                        lineTo(sw * 0.70f, sh * 0.20f)
                        close()
                    }
                    drawPath(shirt, accentColor)
                    drawCircle(Color.White, sw * 0.08f, Offset(sw * 0.50f, sh * 0.22f))
                }
            }

            // Home & Rooms (Unit 5)
            tag.contains("home") || tag.contains("room") || tag.contains("action") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    val roof = Path().apply {
                        moveTo(sw * 0.50f, sh * 0.14f)
                        lineTo(sw * 0.14f, sh * 0.46f)
                        lineTo(sw * 0.86f, sh * 0.46f)
                        close()
                    }
                    drawPath(roof, PetalColors.WarmOrange)
                    drawRoundRect(accentColor, Offset(sw * 0.22f, sh * 0.46f), Size(sw * 0.56f, sh * 0.40f), CornerRadius(6f, 6f))
                    drawRoundRect(Color.White, Offset(sw * 0.42f, sh * 0.60f), Size(sw * 0.16f, sh * 0.26f), CornerRadius(4f, 4f))
                }
            }

            // Farm Animals (Unit 6)
            tag.contains("animal") || tag.contains("farm") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    // Cute animal face + ears
                    drawCircle(accentColor, sw * 0.14f, Offset(sw * 0.24f, sh * 0.28f))
                    drawCircle(accentColor, sw * 0.14f, Offset(sw * 0.76f, sh * 0.28f))
                    drawCircle(accentColor.copy(alpha = 0.85f), sw * 0.34f, Offset(sw * 0.50f, sh * 0.54f))
                    drawOval(Color(0xFFFDE68A), Offset(sw * 0.32f, sh * 0.54f), Size(sw * 0.36f, sh * 0.24f))
                    drawCircle(Color(0xFF1E293B), sw * 0.045f, Offset(sw * 0.38f, sh * 0.44f))
                    drawCircle(Color(0xFF1E293B), sw * 0.045f, Offset(sw * 0.62f, sh * 0.44f))
                }
            }

            // Party Food (Unit 7)
            tag.contains("food") || tag.contains("party") || tag.contains("fruit") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    drawRoundRect(Color(0xFFFDE68A), Offset(sw * 0.18f, sh * 0.46f), Size(sw * 0.64f, sh * 0.36f), CornerRadius(10f, 10f))
                    drawRoundRect(PetalColors.BerryPink, Offset(sw * 0.16f, sh * 0.38f), Size(sw * 0.68f, sh * 0.14f), CornerRadius(8f, 8f))
                    drawRect(PetalColors.SkyBlue, Offset(sw * 0.46f, sh * 0.20f), Size(sw * 0.08f, sh * 0.20f))
                    drawCircle(PetalColors.SunnyGold, sw * 0.07f, Offset(sw * 0.50f, sh * 0.16f))
                }
            }

            // Toys & Games (Unit 8)
            tag.contains("toy") || tag.contains("game") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    drawCircle(accentColor, sw * 0.36f, Offset(sw * 0.50f, sh * 0.50f))
                    drawArc(Color.White.copy(alpha = 0.75f), -35f, 110f, false, Offset(sw * 0.18f, sh * 0.18f), Size(sw * 0.64f, sh * 0.64f), style = Stroke(5f, cap = StrokeCap.Round))
                    drawCircle(PetalColors.SunnyGold, sw * 0.12f, Offset(sw * 0.50f, sh * 0.50f))
                }
            }

            // Playground & Play Time (Unit 9)
            tag.contains("play") || tag.contains("park") || tag.contains("sport") -> {
                Canvas(modifier = Modifier.size(size * 0.74f)) {
                    val sw = this.size.width
                    val sh = this.size.height
                    drawCircle(PetalColors.SunnyGold, sw * 0.16f, Offset(sw * 0.76f, sh * 0.24f))
                    drawOval(PetalColors.MeadowGreen, Offset(sw * 0.10f, sh * 0.62f), Size(sw * 0.80f, sh * 0.26f))
                    drawLine(accentColor, Offset(sw * 0.26f, sh * 0.70f), Offset(sw * 0.56f, sh * 0.34f), 7f, StrokeCap.Round)
                    drawLine(accentColor, Offset(sw * 0.56f, sh * 0.34f), Offset(sw * 0.56f, sh * 0.70f), 6f, StrokeCap.Round)
                }
            }

            // Default friendly badge with stylized initial + star
            else -> {
                EnglishText(
                    text = wordEn.take(2).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
