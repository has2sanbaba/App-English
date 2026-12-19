package app.zabanino.kids.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.zabanino.kids.core.theme.PetalColors

/** Curated key normalization and illustration coverage for curriculum and exercise visuals. */
object WordIllustrationRegistry {

    val catalogAKeys: Set<String> = setOf(
        // Colors
        "red", "blue", "yellow", "green", "orange_color", "purple", "pink", "brown", "black", "white",
        // Classroom objects & places
        "backpack", "book", "chair", "crayon", "desk", "door", "eraser", "marker", "pen", "pencil", "ruler", "window",
        // Welcome greetings & actions
        "hello", "goodbye", "friend", "teacher", "student", "classroom", "learned", "feed_the_cat",
        "clap_your_hands", "raise_your_hand", "sit_down", "stand_up", "turn_around",
        // Family & people
        "mother", "father", "brother", "sister", "grandfather", "grandmother", "me",
        "boy", "girl", "man", "woman", "photo_album",
    )

    val catalogBKeys: Set<String> = setOf(
        // Body parts & size adjectives
        "head", "eye", "ear", "nose", "mouth", "hair", "arm", "hand", "fingers", "leg", "shin", "foot", "toes",
        "big", "small", "long", "short",
        // Clothes & adjectives
        "blouse", "boots", "dress", "gloves", "hat", "jacket", "pants", "shirt", "shoes", "shorts", "skirt", "sock", "t_shirt",
        "new", "old",
        // Rooms & furniture
        "bathroom", "bedroom", "dining_room", "kitchen", "living_room",
        "couch", "shelf", "table", "toy_box",
        // Home activities
        "brushing_my_teeth", "combing_my_hair", "drawing", "drinking", "eating",
        "making_lunch", "playing", "reading", "taking_a_bath", "talking_on_the_phone", "washing",
    )

    val catalogCKeys: Set<String> = setOf(
        // Animals & animal actions
        "cat", "cow", "dog", "duck", "frog", "goat", "hen", "horse", "sheep", "turtle",
        "flying", "sleeping", "swimming",
        // Food, drinks & days
        "apple", "cake", "fruit", "grapes", "hamburger", "hot_dog", "ice_cream", "juice",
        "milk", "orange", "pizza", "salad", "sandwich", "banana", "water", "bread", "cheese", "monday", "saturday",
        // Toys
        "action_figure", "ball", "bike", "blocks", "cars", "doll", "game", "plane", "puppet",
        "skates", "stuffed_animals", "train",
        // Playground actions & games
        "catching", "dancing", "hitting", "jumping", "kicking", "riding", "running",
        "singing", "skating", "throwing", "rock", "paper", "scissors",
    )

    val catalogDKeys: Set<String> = setOf(
        // CLIL Shapes, Numbers, Weather, Baby Animals, Senses, Actions, Snacks, Playground Games
        "circle", "square", "triangle", "rectangle",
        "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "fifteen", "twenty",
        "hot", "cold", "wet", "dry",
        "chick", "puppy", "kitten", "calf",
        "see", "look", "hear", "listen", "smell", "taste", "say", "point",
        "sweet", "salty", "chocolate", "chips",
        "hopscotch", "jump_rope", "tag", "exercise",
    )

    val allSupportedKeys: Set<String> = catalogAKeys + catalogBKeys + catalogCKeys + catalogDKeys + OpenMojiIllustrationResources.allKeys

    fun normalizeKey(visualTag: String, wordEn: String = ""): String {
        val rawTag = visualTag.trim().lowercase()
            .removePrefix("img_")
            .replace("-", "_")
            .replace(" ", "_")
        if (rawTag in allSupportedKeys) return rawTag

        val rawWord = wordEn.trim().lowercase()
            .replace("-", "_")
            .replace(" ", "_")
        if (rawWord in allSupportedKeys) return rawWord

        // Friendly aliases (plural / synonyms)
        return when (rawTag.ifBlank { rawWord }) {
            "mom" -> "mother"
            "dad" -> "father"
            "grandpa" -> "grandfather"
            "grandma" -> "grandmother"
            "chicken" -> "hen"
            "sofa" -> "couch"
            "tshirt" -> "t_shirt"
            "car" -> "cars"
            "block" -> "blocks"
            "boot" -> "boots"
            "shoe" -> "shoes"
            "finger" -> "fingers"
            "toe" -> "toes"
            "grape" -> "grapes"
            "skate" -> "skates"
            "teddy", "teddy_bear" -> "stuffed_animals"
            "eyes" -> "eye"
            "ears" -> "ear"
            "hands" -> "hand"
            "feet" -> "foot"
            "legs" -> "leg"
            "arms" -> "arm"
            "socks" -> "sock"
            "coat", "sweater" -> "jacket"
            "cap" -> "hat"
            "bicycle" -> "bike"
            "airplane" -> "plane"
            "drink_water" -> "water"
            "sing" -> "singing"
            "dance" -> "dancing"
            "clap" -> "clap_your_hands"
            "wake_up" -> "get_up"
            "make_my_bed", "go_to_bed" -> "go_to_bed"
            "walk_the_dog" -> "dog"
            else -> rawTag.ifBlank { rawWord }
        }
    }

    private val customIllustrationKeys = setOf(
        "desk", "table", "red", "blue", "yellow", "green", "orange_color", "purple", "pink", "brown", "black", "white",
        "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        // Purpose-drawn assets replace upstream blank placeholders and misleading emoji stand-ins.
        "pencil", "crayon", "eraser", "eye", "look", "see", "circle", "square", "triangle", "rectangle",
        "dry", "hopscotch", "juice", "lemonade", "classroom", "brother", "sister",
        "banana", "water", "bread", "cheese", "learned", "feed_the_cat", "blocks", "calf",
        "jumping", "kicking", "hitting", "flying", "marker", "puppet", "toy_box", "throwing", "wet",
    )

    fun hasDedicatedIllustration(visualTag: String, wordEn: String = ""): Boolean {
        val key = normalizeKey(visualTag, wordEn)
        return key in allSupportedKeys && (key in customIllustrationKeys || OpenMojiIllustrationResources.contains(key))
    }

    fun hasIllustration(visualTag: String, wordEn: String = ""): Boolean {
        return hasDedicatedIllustration(visualTag, wordEn)
    }
}

/** Renders literal color swatches, counting dots, custom furniture, or a curated OpenMoji vector. */
@Composable
fun WordIllustration(
    visualTag: String,
    wordEn: String = "",
    accentColor: Color = PetalColors.SkyBlue,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier,
) {
    val key = WordIllustrationRegistry.normalizeKey(visualTag, wordEn)
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.14f), accentColor.copy(alpha = 0.05f))))
            .border(1.2.dp, accentColor.copy(alpha = 0.24f), shape)
            .semantics { contentDescription = wordEn.ifBlank { key } },
        contentAlignment = Alignment.Center,
    ) {
        val numberValue = when (key) {
            "one" -> 1; "two" -> 2; "three" -> 3; "four" -> 4; "five" -> 5
            "six" -> 6; "seven" -> 7; "eight" -> 8; "nine" -> 9; "ten" -> 10
            else -> null
        }
        val swatchColor = when (key) {
            "red" -> Color(0xFFE53935)
            "blue" -> Color(0xFF1E88E5)
            "yellow" -> Color(0xFFFFD600)
            "green" -> Color(0xFF43A047)
            "orange_color" -> Color(0xFFFB8C00)
            "purple" -> Color(0xFF8E24AA)
            "pink" -> Color(0xFFEC407A)
            "brown" -> Color(0xFF795548)
            "black" -> Color(0xFF212121)
            "white" -> Color.White
            else -> null
        }
        when {
            numberValue != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(numberValue.toString(), fontSize = (size.value * 0.30f).sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
                Canvas(Modifier.size(width = size * 0.62f, height = size * 0.28f)) {
                    val gap = 9.dp.toPx()
                    val radius = 2.8.dp.toPx()
                    for (dot in 0 until numberValue) {
                        val row = dot / 5
                        val col = dot % 5
                        val rowCount = if (row == 0) minOf(numberValue, 5) else numberValue - 5
                        val startX = (this.size.width - (rowCount - 1) * gap) / 2f
                        drawCircle(accentColor, radius, Offset(startX + col * gap, 5.dp.toPx() + row * gap))
                    }
                }
            }
            swatchColor != null -> Canvas(Modifier.size(size * 0.62f)) {
                val corner = CornerRadius(minOf(this.size.width, this.size.height) * 0.10f)
                drawRoundRect(swatchColor, cornerRadius = corner)
                drawRoundRect(
                    color = Color(0xFF455A64),
                    cornerRadius = corner,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            key in setOf("pencil", "crayon", "eraser", "eye", "look", "see", "circle", "square", "triangle", "rectangle", "dry", "hopscotch", "juice", "lemonade", "classroom", "brother", "sister", "banana", "water", "bread", "cheese", "learned", "feed_the_cat", "blocks", "calf", "jumping", "kicking", "hitting", "flying", "marker", "puppet", "toy_box", "throwing", "wet") -> Canvas(Modifier.size(size * 0.82f)) {
                val w = this.size.width
                val h = this.size.height
                val outline = Color(0xFF243746)
                when (key) {
                    "pencil", "crayon" -> {
                        val body = if (key == "pencil") Color(0xFFFFC83D) else Color(0xFF8B5CF6)
                        val start = Offset(w * 0.20f, h * 0.78f)
                        val end = Offset(w * 0.78f, h * 0.20f)
                        drawLine(outline, start, end, strokeWidth = h * 0.22f)
                        drawLine(body, start, end, strokeWidth = h * 0.15f)
                        if (key == "pencil") {
                            drawLine(Color(0xFFE7B47A), Offset(w * 0.13f, h * 0.85f), start, strokeWidth = h * 0.15f)
                            drawLine(outline, Offset(w * 0.12f, h * 0.86f), Offset(w * 0.20f, h * 0.78f), strokeWidth = h * 0.08f)
                            drawLine(Color(0xFF374151), Offset(w * 0.09f, h * 0.89f), Offset(w * 0.13f, h * 0.85f), strokeWidth = h * 0.06f)
                        } else {
                            drawLine(Color(0xFFFDE68A), Offset(w * 0.48f, h * 0.51f), Offset(w * 0.57f, h * 0.42f), strokeWidth = h * 0.055f)
                            drawLine(Color(0xFFEC4899), Offset(w * 0.69f, h * 0.29f), end, strokeWidth = h * 0.13f)
                        }
                    }
                    "eraser" -> {
                        drawRoundRect(Color(0xFFF7A8B8), Offset(w * 0.18f, h * 0.28f), Size(w * 0.64f, h * 0.44f), CornerRadius(h * 0.12f))
                        drawRoundRect(outline, Offset(w * 0.18f, h * 0.28f), Size(w * 0.64f, h * 0.44f), CornerRadius(h * 0.12f), style = Stroke(width = h * 0.035f))
                        drawRoundRect(Color(0xFFFFE7EC), Offset(w * 0.18f, h * 0.28f), Size(w * 0.32f, h * 0.44f), CornerRadius(h * 0.12f))
                        drawLine(outline, Offset(w * 0.50f, h * 0.31f), Offset(w * 0.50f, h * 0.69f), strokeWidth = h * 0.025f)
                    }
                    "eye", "look", "see" -> {
                        drawOval(Color.White, Offset(w * 0.10f, h * 0.32f), Size(w * 0.80f, h * 0.40f))
                        drawOval(outline, Offset(w * 0.10f, h * 0.32f), Size(w * 0.80f, h * 0.40f), style = Stroke(width = h * 0.035f))
                        drawCircle(Color(0xFF36A6B5), radius = h * 0.16f, center = Offset(w * 0.50f, h * 0.52f))
                        drawCircle(outline, radius = h * 0.075f, center = Offset(w * 0.50f, h * 0.52f))
                        drawCircle(Color.White, radius = h * 0.035f, center = Offset(w * 0.46f, h * 0.47f))
                        if (key != "eye") {
                            drawLine(Color(0xFF36A6B5), Offset(w * 0.17f, h * 0.22f), Offset(w * 0.32f, h * 0.28f), strokeWidth = h * 0.035f)
                            drawLine(Color(0xFF36A6B5), Offset(w * 0.83f, h * 0.22f), Offset(w * 0.68f, h * 0.28f), strokeWidth = h * 0.035f)
                        }
                    }
                    "circle", "square", "triangle", "rectangle" -> {
                        val fill = Color(0xFF35AFC1)
                        when (key) {
                            "circle" -> {
                                drawCircle(fill, radius = minOf(w, h) * 0.34f)
                                drawCircle(outline, radius = minOf(w, h) * 0.34f, style = Stroke(width = h * 0.035f))
                            }
                            "square" -> {
                                val pos = Offset(w * 0.18f, h * 0.18f); val dims = Size(w * 0.64f, h * 0.64f)
                                drawRoundRect(fill, pos, dims, CornerRadius(h * 0.04f))
                                drawRoundRect(outline, pos, dims, CornerRadius(h * 0.04f), style = Stroke(width = h * 0.035f))
                            }
                            "rectangle" -> {
                                val pos = Offset(w * 0.12f, h * 0.30f); val dims = Size(w * 0.76f, h * 0.40f)
                                drawRoundRect(fill, pos, dims, CornerRadius(h * 0.04f))
                                drawRoundRect(outline, pos, dims, CornerRadius(h * 0.04f), style = Stroke(width = h * 0.035f))
                            }
                            else -> {
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(w * 0.50f, h * 0.12f)
                                    lineTo(w * 0.88f, h * 0.82f)
                                    lineTo(w * 0.12f, h * 0.82f)
                                    close()
                                }
                                drawPath(path, fill)
                                drawPath(path, outline, style = Stroke(width = h * 0.035f))
                            }
                        }
                    }
                    "dry" -> {
                        val center = Offset(w * 0.50f, h * 0.50f)
                        for (ray in 0 until 8) {
                            val angle = ray * (Math.PI / 4.0)
                            val inner = h * 0.29f
                            val outer = h * 0.41f
                            drawLine(
                                Color(0xFFE6A700),
                                Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                                Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                                strokeWidth = h * 0.045f,
                            )
                        }
                        drawCircle(Color(0xFFFFC83D), radius = h * 0.23f, center = center)
                        drawCircle(outline.copy(alpha = 0.55f), radius = h * 0.23f, center = center, style = Stroke(width = h * 0.025f))
                    }
                    "hopscotch" -> {
                        val cell = h * 0.25f
                        val cells = listOf(
                            Offset(w * 0.38f, h * 0.08f), Offset(w * 0.22f, h * 0.34f), Offset(w * 0.54f, h * 0.34f),
                            Offset(w * 0.38f, h * 0.60f),
                        )
                        cells.forEachIndexed { index, topLeft ->
                            val color = if (index % 2 == 0) Color(0xFFFFD166) else Color(0xFF75D8C3)
                            drawRoundRect(color, topLeft, Size(cell, cell), CornerRadius(h * 0.025f))
                            drawRoundRect(outline, topLeft, Size(cell, cell), CornerRadius(h * 0.025f), style = Stroke(width = h * 0.025f))
                            drawCircle(outline, radius = h * 0.035f, center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f))
                        }
                    }
                    "juice", "lemonade" -> {
                        val glassTop = h * 0.22f
                        val glassLeft = w * 0.26f
                        val glassWidth = w * 0.48f
                        val glassHeight = h * 0.65f
                        drawRoundRect(Color(0xFFB9E8EF), Offset(glassLeft, glassTop), Size(glassWidth, glassHeight), CornerRadius(h * 0.08f))
                        drawRoundRect(if (key == "juice") Color(0xFFFFB52E) else Color(0xFFFFE16B), Offset(glassLeft + w * 0.04f, h * 0.48f), Size(glassWidth - w * 0.08f, h * 0.34f), CornerRadius(h * 0.04f))
                        drawRoundRect(outline, Offset(glassLeft, glassTop), Size(glassWidth, glassHeight), CornerRadius(h * 0.08f), style = Stroke(width = h * 0.035f))
                        drawLine(Color(0xFFEC4899), Offset(w * 0.58f, h * 0.42f), Offset(w * 0.70f, h * 0.08f), strokeWidth = h * 0.045f)
                        drawCircle(Color.White.copy(alpha = 0.7f), radius = h * 0.025f, center = Offset(w * 0.40f, h * 0.38f))
                    }
                    "classroom" -> {
                        // An indoor lesson scene (board, writing, desks, and pupils), not a school building.
                        drawRoundRect(Color(0xFF2E7657), Offset(w * 0.08f, h * 0.10f), Size(w * 0.84f, h * 0.40f), CornerRadius(h * 0.035f))
                        drawRoundRect(Color(0xFF6B452D), Offset(w * 0.06f, h * 0.08f), Size(w * 0.88f, h * 0.045f), CornerRadius(h * 0.02f))
                        drawRoundRect(Color(0xFF6B452D), Offset(w * 0.06f, h * 0.49f), Size(w * 0.88f, h * 0.045f), CornerRadius(h * 0.02f))
                        drawLine(Color.White, Offset(w * 0.20f, h * 0.23f), Offset(w * 0.48f, h * 0.23f), strokeWidth = h * 0.025f)
                        drawLine(Color(0xFFFFD166), Offset(w * 0.20f, h * 0.34f), Offset(w * 0.62f, h * 0.34f), strokeWidth = h * 0.025f)
                        for (i in 0..2) {
                            val x = w * (0.19f + i * 0.31f)
                            drawCircle(Color(0xFFFFD4A3), h * 0.065f, Offset(x, h * 0.64f))
                            drawRoundRect(if (i == 1) Color(0xFFEF6A5B) else Color(0xFF63B7E6), Offset(x - w * 0.10f, h * 0.71f), Size(w * 0.20f, h * 0.16f), CornerRadius(h * 0.05f))
                            drawRoundRect(Color(0xFFB9814F), Offset(x - w * 0.16f, h * 0.88f), Size(w * 0.32f, h * 0.055f), CornerRadius(h * 0.02f))
                        }
                    }
                    "brother", "sister" -> {
                        // Two children together signals a sibling relationship rather than a lone boy/girl.
                        val olderClothes = if (key == "brother") Color(0xFF3986C8) else Color(0xFF9A62C7)
                        val youngerClothes = if (key == "brother") Color(0xFF54B8A2) else Color(0xFFF08A9D)
                        listOf(0.34f to 1.0f, 0.68f to 0.78f).forEachIndexed { index, (x, scale) ->
                            val headRadius = h * 0.105f * scale
                            val headY = h * (0.34f + (1f - scale) * 0.13f)
                            val headCenter = Offset(w * x, headY)
                            val hairColor = Color(0xFF5C3B2E)
                            drawCircle(hairColor, headRadius * 1.24f, headCenter)
                            drawCircle(Color(0xFFFFD4A3), headRadius, headCenter)
                            if (key == "sister") {
                                // Longer side locks make both figures read as girls, not pink-clothed boys.
                                drawRoundRect(hairColor, Offset(w * (x - 0.12f * scale), headY), Size(w * 0.045f * scale, h * 0.20f * scale), CornerRadius(h * 0.025f))
                                drawRoundRect(hairColor, Offset(w * (x + 0.075f * scale), headY), Size(w * 0.045f * scale, h * 0.20f * scale), CornerRadius(h * 0.025f))
                            } else {
                                // Short hair and a visible upper hairline distinguish the brothers.
                                drawRoundRect(hairColor, Offset(w * (x - 0.085f * scale), headY - headRadius * 0.75f), Size(w * 0.17f * scale, headRadius * 0.72f), CornerRadius(headRadius * 0.35f))
                            }
                            drawRoundRect(if (index == 0) olderClothes else youngerClothes, Offset(w * (x - 0.13f * scale), headY + headRadius * 0.85f), Size(w * 0.26f * scale, h * 0.34f * scale), CornerRadius(h * 0.07f))
                            drawLine(outline, Offset(w * x, headY + headRadius), Offset(w * x, headY + headRadius * 1.45f), strokeWidth = h * 0.025f)
                        }
                        drawLine(Color(0xFFFFC83D), Offset(w * 0.44f, h * 0.65f), Offset(w * 0.55f, h * 0.65f), strokeWidth = h * 0.04f)
                    }
                    "banana" -> {
                        val fruit = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.18f, h * 0.28f)
                            cubicTo(w * 0.32f, h * 0.78f, w * 0.68f, h * 0.84f, w * 0.84f, h * 0.32f)
                            cubicTo(w * 0.69f, h * 0.60f, w * 0.40f, h * 0.58f, w * 0.23f, h * 0.20f)
                            close()
                        }
                        drawPath(fruit, Color(0xFFFFD43B))
                        drawPath(fruit, outline, style = Stroke(width = h * 0.035f))
                        drawLine(Color(0xFF795548), Offset(w * 0.18f, h * 0.27f), Offset(w * 0.13f, h * 0.21f), strokeWidth = h * 0.07f)
                        drawLine(Color(0xFF795548), Offset(w * 0.84f, h * 0.32f), Offset(w * 0.89f, h * 0.25f), strokeWidth = h * 0.07f)
                    }
                    "water" -> {
                        val drop = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.50f, h * 0.12f)
                            cubicTo(w * 0.37f, h * 0.34f, w * 0.23f, h * 0.48f, w * 0.25f, h * 0.64f)
                            cubicTo(w * 0.27f, h * 0.90f, w * 0.73f, h * 0.90f, w * 0.75f, h * 0.64f)
                            cubicTo(w * 0.77f, h * 0.48f, w * 0.63f, h * 0.34f, w * 0.50f, h * 0.12f)
                            close()
                        }
                        drawPath(drop, Color(0xFF45BDE8))
                        drawPath(drop, outline, style = Stroke(width = h * 0.035f))
                        drawCircle(Color.White.copy(alpha = 0.8f), h * 0.045f, Offset(w * 0.42f, h * 0.61f))
                    }
                    "bread" -> {
                        val loaf = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.15f, h * 0.78f)
                            lineTo(w * 0.15f, h * 0.48f)
                            cubicTo(w * 0.15f, h * 0.18f, w * 0.85f, h * 0.18f, w * 0.85f, h * 0.48f)
                            lineTo(w * 0.85f, h * 0.78f)
                            close()
                        }
                        drawPath(loaf, Color(0xFFD99A52))
                        drawPath(loaf, outline, style = Stroke(width = h * 0.035f))
                        drawLine(Color(0xFFFFE3A3), Offset(w * 0.37f, h * 0.30f), Offset(w * 0.32f, h * 0.47f), strokeWidth = h * 0.04f)
                        drawLine(Color(0xFFFFE3A3), Offset(w * 0.52f, h * 0.27f), Offset(w * 0.50f, h * 0.43f), strokeWidth = h * 0.04f)
                        drawLine(Color(0xFFFFE3A3), Offset(w * 0.66f, h * 0.30f), Offset(w * 0.68f, h * 0.46f), strokeWidth = h * 0.04f)
                    }
                    "cheese" -> {
                        val wedge = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.14f, h * 0.72f)
                            lineTo(w * 0.82f, h * 0.78f)
                            lineTo(w * 0.65f, h * 0.24f)
                            close()
                        }
                        drawPath(wedge, Color(0xFFFFC928))
                        drawPath(wedge, outline, style = Stroke(width = h * 0.035f))
                        listOf(Offset(w * 0.43f, h * 0.58f), Offset(w * 0.64f, h * 0.63f), Offset(w * 0.59f, h * 0.43f)).forEach {
                            drawCircle(Color(0xFFE79D16), h * 0.045f, it)
                        }
                    }
                    "learned" -> {
                        // A learner, open book, and idea spark convey the action; a book alone does not.
                        drawRoundRect(Color(0xFFF4D6A5), Offset(w * 0.12f, h * 0.54f), Size(w * 0.76f, h * 0.32f), CornerRadius(h * 0.04f))
                        drawLine(outline, Offset(w * 0.50f, h * 0.54f), Offset(w * 0.50f, h * 0.83f), strokeWidth = h * 0.035f)
                        drawLine(Color(0xFF7D94A8), Offset(w * 0.20f, h * 0.64f), Offset(w * 0.42f, h * 0.64f), strokeWidth = h * 0.025f)
                        drawLine(Color(0xFF7D94A8), Offset(w * 0.58f, h * 0.64f), Offset(w * 0.80f, h * 0.64f), strokeWidth = h * 0.025f)
                        drawCircle(Color(0xFFFFD166), h * 0.14f, Offset(w * 0.50f, h * 0.28f))
                        drawCircle(Color(0xFFFFA726), h * 0.075f, Offset(w * 0.50f, h * 0.28f))
                        drawLine(Color(0xFFFFA726), Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.02f), strokeWidth = h * 0.035f)
                    }
                    "feed_the_cat" -> {
                        // A child gives food to a recognizable cat beside a bowl.
                        drawCircle(Color(0xFFFFD4A3), h * 0.12f, Offset(w * 0.27f, h * 0.29f))
                        drawRoundRect(Color(0xFF3986C8), Offset(w * 0.17f, h * 0.41f), Size(w * 0.21f, h * 0.34f), CornerRadius(h * 0.06f))
                        drawCircle(Color(0xFFFFD4A3), h * 0.045f, Offset(w * 0.51f, h * 0.49f))
                        drawLine(Color(0xFFFFD4A3), Offset(w * 0.38f, h * 0.48f), Offset(w * 0.55f, h * 0.49f), strokeWidth = h * 0.05f)
                        drawCircle(Color(0xFFFFD4A3), h * 0.14f, Offset(w * 0.73f, h * 0.57f))
                        drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.61f, h * 0.47f); lineTo(w * 0.64f, h * 0.34f); lineTo(w * 0.70f, h * 0.46f); close() }, Color(0xFFE9A45B))
                        drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.74f, h * 0.45f); lineTo(w * 0.82f, h * 0.35f); lineTo(w * 0.84f, h * 0.50f); close() }, Color(0xFFE9A45B))
                        drawCircle(outline, h * 0.018f, Offset(w * 0.69f, h * 0.56f))
                        drawCircle(outline, h * 0.018f, Offset(w * 0.78f, h * 0.56f))
                        drawRoundRect(Color(0xFFEF6A5B), Offset(w * 0.61f, h * 0.79f), Size(w * 0.25f, h * 0.08f), CornerRadius(h * 0.04f))
                        drawCircle(Color(0xFFF4C542), h * 0.035f, Offset(w * 0.72f, h * 0.76f))
                    }
                    "blocks" -> {
                        listOf(
                            Triple(Offset(w * 0.15f, h * 0.48f), Color(0xFFEF6A5B), Size(w * 0.34f, h * 0.34f)),
                            Triple(Offset(w * 0.49f, h * 0.48f), Color(0xFF4BA3D9), Size(w * 0.34f, h * 0.34f)),
                            Triple(Offset(w * 0.32f, h * 0.16f), Color(0xFFFFC83D), Size(w * 0.34f, h * 0.34f)),
                        ).forEach { (position, color, blockSize) ->
                            drawRoundRect(color, position, blockSize, CornerRadius(h * 0.045f))
                            drawRoundRect(outline, position, blockSize, CornerRadius(h * 0.045f), style = Stroke(width = h * 0.03f))
                            drawCircle(Color.White.copy(alpha = 0.55f), h * 0.035f, Offset(position.x + blockSize.width / 2f, position.y + blockSize.height / 2f))
                        }
                    }
                    "calf" -> {
                        // Small young cow with spots and short legs, rather than an adult cow icon.
                        drawOval(Color(0xFFF4F0E7), Offset(w * 0.16f, h * 0.40f), Size(w * 0.60f, h * 0.38f))
                        drawOval(outline, Offset(w * 0.16f, h * 0.40f), Size(w * 0.60f, h * 0.38f), style = Stroke(width = h * 0.03f))
                        drawCircle(Color(0xFFE3A65B), h * 0.16f, Offset(w * 0.76f, h * 0.48f))
                        drawCircle(outline, h * 0.16f, Offset(w * 0.76f, h * 0.48f), style = Stroke(width = h * 0.025f))
                        drawOval(Color(0xFF403A37), Offset(w * 0.31f, h * 0.48f), Size(w * 0.14f, h * 0.12f))
                        drawOval(Color(0xFF403A37), Offset(w * 0.52f, h * 0.60f), Size(w * 0.11f, h * 0.10f))
                        for (x in listOf(0.30f, 0.60f)) drawLine(outline, Offset(w * x, h * 0.73f), Offset(w * x, h * 0.91f), strokeWidth = h * 0.045f)
                        drawCircle(outline, h * 0.018f, Offset(w * 0.80f, h * 0.45f))
                    }
                    "jumping", "kicking", "hitting", "throwing" -> {
                        // A person is visibly performing the verb; motion lines and props clarify the action.
                        val person = Color(0xFF3986C8)
                        val head = Offset(w * 0.40f, h * 0.32f)
                        drawCircle(Color(0xFFFFD4A3), h * 0.095f, head)
                        drawLine(person, Offset(w * 0.40f, h * 0.42f), Offset(w * 0.48f, h * 0.66f), strokeWidth = h * 0.09f)
                        when (key) {
                            "jumping" -> {
                                drawLine(person, Offset(w * 0.43f, h * 0.52f), Offset(w * 0.22f, h * 0.39f), strokeWidth = h * 0.06f)
                                drawLine(person, Offset(w * 0.43f, h * 0.52f), Offset(w * 0.63f, h * 0.40f), strokeWidth = h * 0.06f)
                                drawLine(person, Offset(w * 0.47f, h * 0.65f), Offset(w * 0.25f, h * 0.84f), strokeWidth = h * 0.07f)
                                drawLine(person, Offset(w * 0.47f, h * 0.65f), Offset(w * 0.70f, h * 0.80f), strokeWidth = h * 0.07f)
                                drawLine(Color(0xFFFFC83D), Offset(w * 0.14f, h * 0.16f), Offset(w * 0.23f, h * 0.10f), strokeWidth = h * 0.035f)
                                drawLine(Color(0xFFFFC83D), Offset(w * 0.72f, h * 0.16f), Offset(w * 0.81f, h * 0.10f), strokeWidth = h * 0.035f)
                            }
                            "kicking" -> {
                                drawLine(person, Offset(w * 0.43f, h * 0.51f), Offset(w * 0.22f, h * 0.42f), strokeWidth = h * 0.06f)
                                drawLine(person, Offset(w * 0.44f, h * 0.51f), Offset(w * 0.65f, h * 0.40f), strokeWidth = h * 0.06f)
                                drawLine(person, Offset(w * 0.47f, h * 0.64f), Offset(w * 0.30f, h * 0.86f), strokeWidth = h * 0.07f)
                                drawLine(person, Offset(w * 0.48f, h * 0.64f), Offset(w * 0.74f, h * 0.58f), strokeWidth = h * 0.07f)
                                drawCircle(Color(0xFFEF6A5B), h * 0.11f, Offset(w * 0.83f, h * 0.68f))
                                drawCircle(outline, h * 0.11f, Offset(w * 0.83f, h * 0.68f), style = Stroke(width = h * 0.025f))
                                drawLine(outline, Offset(w * 0.88f, h * 0.55f), Offset(w * 0.95f, h * 0.48f), strokeWidth = h * 0.025f)
                            }
                            "hitting" -> {
                                drawLine(person, Offset(w * 0.43f, h * 0.51f), Offset(w * 0.22f, h * 0.42f), strokeWidth = h * 0.06f)
                                drawLine(person, Offset(w * 0.44f, h * 0.51f), Offset(w * 0.66f, h * 0.33f), strokeWidth = h * 0.06f)
                                drawLine(Color(0xFF9B6A3C), Offset(w * 0.63f, h * 0.34f), Offset(w * 0.87f, h * 0.18f), strokeWidth = h * 0.055f)
                                drawLine(person, Offset(w * 0.47f, h * 0.64f), Offset(w * 0.29f, h * 0.85f), strokeWidth = h * 0.07f)
                                drawLine(person, Offset(w * 0.48f, h * 0.64f), Offset(w * 0.68f, h * 0.81f), strokeWidth = h * 0.07f)
                            }
                            else -> {
                                drawLine(person, Offset(w * 0.43f, h * 0.51f), Offset(w * 0.22f, h * 0.42f), strokeWidth = h * 0.06f)
                                drawLine(person, Offset(w * 0.44f, h * 0.51f), Offset(w * 0.62f, h * 0.24f), strokeWidth = h * 0.06f)
                                drawCircle(Color(0xFFEF6A5B), h * 0.085f, Offset(w * 0.77f, h * 0.17f))
                                drawLine(outline, Offset(w * 0.77f, h * 0.10f), Offset(w * 0.88f, h * 0.08f), strokeWidth = h * 0.025f)
                                drawLine(person, Offset(w * 0.47f, h * 0.64f), Offset(w * 0.29f, h * 0.85f), strokeWidth = h * 0.07f)
                                drawLine(person, Offset(w * 0.48f, h * 0.64f), Offset(w * 0.68f, h * 0.81f), strokeWidth = h * 0.07f)
                            }
                        }
                    }
                    "flying" -> {
                        // Front-facing bird with extended wings and motion trails makes the action explicit.
                        drawOval(Color(0xFFFFC83D), Offset(w * 0.37f, h * 0.35f), Size(w * 0.28f, h * 0.34f))
                        val wing = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.43f, h * 0.43f); quadraticTo(w * 0.18f, h * 0.12f, w * 0.10f, h * 0.22f)
                            quadraticTo(w * 0.12f, h * 0.53f, w * 0.42f, h * 0.61f); close()
                        }
                        drawPath(wing, Color(0xFFFFA726))
                        val otherWing = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.59f, h * 0.43f); quadraticTo(w * 0.82f, h * 0.12f, w * 0.91f, h * 0.22f)
                            quadraticTo(w * 0.88f, h * 0.53f, w * 0.60f, h * 0.61f); close()
                        }
                        drawPath(otherWing, Color(0xFFFFA726))
                        drawCircle(outline, h * 0.018f, Offset(w * 0.49f, h * 0.46f))
                        drawCircle(outline, h * 0.018f, Offset(w * 0.58f, h * 0.46f))
                        drawLine(Color(0xFFEF6A5B), Offset(w * 0.50f, h * 0.55f), Offset(w * 0.58f, h * 0.55f), strokeWidth = h * 0.035f)
                        drawLine(Color(0xFF7D94A8), Offset(w * 0.08f, h * 0.78f), Offset(w * 0.25f, h * 0.78f), strokeWidth = h * 0.025f)
                        drawLine(Color(0xFF7D94A8), Offset(w * 0.72f, h * 0.78f), Offset(w * 0.90f, h * 0.78f), strokeWidth = h * 0.025f)
                    }
                    "marker" -> {
                        drawRoundRect(Color(0xFF4BA3D9), Offset(w * 0.27f, h * 0.17f), Size(w * 0.46f, h * 0.59f), CornerRadius(h * 0.12f))
                        drawRoundRect(outline, Offset(w * 0.27f, h * 0.17f), Size(w * 0.46f, h * 0.59f), CornerRadius(h * 0.12f), style = Stroke(width = h * 0.035f))
                        drawRoundRect(Color(0xFFEF6A5B), Offset(w * 0.27f, h * 0.17f), Size(w * 0.46f, h * 0.18f), CornerRadius(h * 0.10f))
                        drawLine(Color.White, Offset(w * 0.38f, h * 0.44f), Offset(w * 0.62f, h * 0.44f), strokeWidth = h * 0.05f)
                        drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.27f, h * 0.76f); lineTo(w * 0.73f, h * 0.76f); lineTo(w * 0.50f, h * 0.94f); close() }, Color(0xFFE5B985))
                    }
                    "puppet" -> {
                        drawLine(Color(0xFF9B6A3C), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.94f), strokeWidth = h * 0.055f)
                        drawCircle(Color(0xFFFFD4A3), h * 0.20f, Offset(w * 0.50f, h * 0.35f))
                        drawCircle(Color(0xFF4BA3D9), h * 0.085f, Offset(w * 0.50f, h * 0.33f))
                        drawLine(Color(0xFFEF6A5B), Offset(w * 0.38f, h * 0.43f), Offset(w * 0.62f, h * 0.43f), strokeWidth = h * 0.04f)
                        drawLine(outline, Offset(w * 0.40f, h * 0.27f), Offset(w * 0.60f, h * 0.27f), strokeWidth = h * 0.025f)
                    }
                    "toy_box" -> {
                        drawRoundRect(Color(0xFF4BA3D9), Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.40f), CornerRadius(h * 0.05f))
                        drawRoundRect(outline, Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.40f), CornerRadius(h * 0.05f), style = Stroke(width = h * 0.035f))
                        drawRoundRect(Color(0xFF63B7E6), Offset(w * 0.10f, h * 0.42f), Size(w * 0.80f, h * 0.11f), CornerRadius(h * 0.05f))
                        drawCircle(Color(0xFFFFC83D), h * 0.09f, Offset(w * 0.34f, h * 0.32f))
                        drawRoundRect(Color(0xFFEF6A5B), Offset(w * 0.55f, h * 0.24f), Size(w * 0.20f, h * 0.22f), CornerRadius(h * 0.025f))
                        drawCircle(Color(0xFF63B7E6), h * 0.035f, Offset(w * 0.34f, h * 0.32f))
                    }
                    "wet" -> {
                        val dropPath = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.50f, h * 0.12f); cubicTo(w * 0.35f, h * 0.36f, w * 0.27f, h * 0.49f, w * 0.28f, h * 0.63f)
                            cubicTo(w * 0.30f, h * 0.84f, w * 0.70f, h * 0.84f, w * 0.72f, h * 0.63f)
                            cubicTo(w * 0.73f, h * 0.49f, w * 0.65f, h * 0.36f, w * 0.50f, h * 0.12f); close()
                        }
                        drawPath(dropPath, Color(0xFF45BDE8))
                        drawPath(dropPath, outline, style = Stroke(width = h * 0.03f))
                        drawLine(Color(0xFF45BDE8), Offset(w * 0.14f, h * 0.89f), Offset(w * 0.86f, h * 0.89f), strokeWidth = h * 0.04f)
                    }
                }
            }
            key == "desk" || key == "table" -> Canvas(Modifier.size(size * 0.78f)) {
                val wood = Color(0xFF9B6A3C)
                val edge = Color(0xFF624126)
                val tabletop = if (key == "desk") Color(0xFFD5A66F) else Color(0xFFC58A50)
                val left = this.size.width * 0.12f
                val top = this.size.height * 0.24f
                val width = this.size.width * 0.76f
                val depth = this.size.height * 0.16f
                // A recognizable piece of furniture: broad tabletop and two sturdy legs.
                drawRoundRect(tabletop, Offset(left, top), Size(width, depth), CornerRadius(5.dp.toPx()))
                drawRoundRect(edge, Offset(left, top + depth - 2.dp.toPx()), Size(width, 3.dp.toPx()), CornerRadius(2.dp.toPx()))
                drawRoundRect(wood, Offset(this.size.width * 0.22f, top + depth), Size(this.size.width * 0.09f, this.size.height * 0.48f), CornerRadius(3.dp.toPx()))
                drawRoundRect(wood, Offset(this.size.width * 0.69f, top + depth), Size(this.size.width * 0.09f, this.size.height * 0.48f), CornerRadius(3.dp.toPx()))
                if (key == "desk") {
                    // Front modesty panel makes the classroom desk distinct from a place setting.
                    drawRoundRect(wood, Offset(this.size.width * 0.32f, top + depth + this.size.height * 0.06f), Size(this.size.width * 0.36f, this.size.height * 0.15f), CornerRadius(2.dp.toPx()))
                }
            }
            OpenMojiIllustrationResources.contains(key) -> Image(
                painter = painterResource(OpenMojiIllustrationResources.forKey(key)),
                contentDescription = wordEn.takeIf { it.isNotBlank() },
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size * 0.86f),
            )
            else -> Text("—", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}
