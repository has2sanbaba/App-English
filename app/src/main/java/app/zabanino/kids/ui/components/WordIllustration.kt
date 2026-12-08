package app.zabanino.kids.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.zabanino.kids.core.theme.PetalColors

/** Curated OpenMoji color-vector mappings for curriculum and exercise image keys. */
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
        val key = normalizeKey(visualTag, wordEn)
        return key in allSupportedKeys && OpenMojiIllustrationResources.contains(key)
    }

    fun hasIllustration(visualTag: String, wordEn: String = ""): Boolean {
        return hasDedicatedIllustration(visualTag, wordEn)
    }
}

/** Renders the curriculum's curated OpenMoji color-vector illustration. */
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
            .border(1.2.dp, accentColor.copy(alpha = 0.24f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(OpenMojiIllustrationResources.forKey(key)),
            contentDescription = wordEn.takeIf { it.isNotBlank() },
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size * 0.86f),
        )
    }
}
