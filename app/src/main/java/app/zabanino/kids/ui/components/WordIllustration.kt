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
        "hello", "goodbye", "friend", "teacher", "student",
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
        "milk", "orange", "pizza", "salad", "sandwich", "monday", "saturday",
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
            "banana" -> "fruit"
            "water", "drink_water" -> "drinking"
            "bread" -> "sandwich"
            "cheese" -> "pizza"
            "sing" -> "singing"
            "dance" -> "dancing"
            "clap" -> "clap_your_hands"
            "wake_up" -> "get_up"
            "feed_the_cat" -> "cat"
            "make_my_bed", "go_to_bed" -> "go_to_bed"
            "walk_the_dog" -> "dog"
            "learned" -> "book"
            else -> rawTag.ifBlank { rawWord }
        }
    }

    private val customIllustrationKeys = setOf(
        "desk", "table", "red", "blue", "yellow", "green", "orange_color", "purple", "pink", "brown", "black", "white",
        "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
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
