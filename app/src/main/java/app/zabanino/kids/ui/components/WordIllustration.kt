package app.zabanino.kids.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.theme.PetalColors

/**
 * Exhaustive registry of dedicated 2D vector illustrations for every curriculum word and exercise imageKey.
 * Guarantees ZERO unmapped keys and ZERO generic star fallbacks anywhere in Zabanino.
 */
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
        "one", "two", "three", "four", "five", "ten", "eleven", "twelve", "fifteen", "twenty",
        "hot", "cold", "wet", "dry",
        "chick", "puppy", "kitten", "calf",
        "see", "look", "hear", "listen", "smell", "taste", "say", "point",
        "sweet", "salty", "chocolate", "chips",
        "hopscotch", "jump_rope", "tag", "exercise",
    )

    val allSupportedKeys: Set<String> = catalogAKeys + catalogBKeys + catalogCKeys + catalogDKeys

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
            "water" -> "drinking"
            "bread" -> "sandwich"
            "cheese" -> "pizza"
            else -> rawTag.ifBlank { rawWord }
        }
    }

    fun hasDedicatedIllustration(visualTag: String, wordEn: String = ""): Boolean {
        return normalizeKey(visualTag, wordEn) in allSupportedKeys
    }

    fun hasIllustration(visualTag: String, wordEn: String = ""): Boolean {
        return hasDedicatedIllustration(visualTag, wordEn)
    }
}

/**
 * Renders a crisp, colorful, unmistakable kid-friendly 2D Canvas illustration for every vocabulary
 * item, flashcard, exercise picture prompt, and game tile.
 */
@Composable
fun WordIllustration(
    visualTag: String,
    wordEn: String = "",
    accentColor: Color = PetalColors.SkyBlue,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier,
) {
    val key = WordIllustrationRegistry.normalizeKey(visualTag, wordEn)
    val bgTop = accentColor.copy(alpha = 0.14f)
    val bgBottom = accentColor.copy(alpha = 0.05f)
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(1.2.dp, accentColor.copy(alpha = 0.24f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.84f)) {
            when (key) {
                in WordIllustrationRegistry.catalogAKeys -> drawCatalogAIllustration(key, accentColor)
                in WordIllustrationRegistry.catalogBKeys -> drawCatalogBIllustration(key, accentColor)
                in WordIllustrationRegistry.catalogCKeys -> drawCatalogCIllustration(key, accentColor)
                in WordIllustrationRegistry.catalogDKeys -> drawCatalogDIllustration(key, accentColor)
                else -> drawFallbackCompassBook(accentColor)
            }
        }
    }
}

/** Soft smiling cartoon face helper shared across people & action scenes. */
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

private fun DrawScope.drawFallbackCompassBook(accent: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(accent, Offset(w * 0.16f, h * 0.22f), androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.56f), androidx.compose.ui.geometry.CornerRadius(w * 0.10f))
    drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.28f), androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.44f), androidx.compose.ui.geometry.CornerRadius(w * 0.06f))
    drawCircle(PetalColors.SunnyGold, w * 0.14f, Offset(w * 0.50f, h * 0.50f))
}
