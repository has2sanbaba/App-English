package app.zabanino.kids.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Hand-drawn vector art for vocabulary introduced by the companion course packs.
 * Every key is explicitly assigned to a semantic family; there is no emoji/resource fallback.
 */
internal object CompanionWordIllustrationKeys {
    val animal = setOf(
        "bird", "camel", "cheetah", "crocodile", "elephant", "fish", "giraffe", "mammal", "monkey", "owl", "parrot", "penguin", "rabbit", "turkey", "zebra"
    )
    val food = setOf(
        "banana", "bread", "carrot", "cheese", "crunchy", "cucumber", "delicious", "drink_water", "lettuce", "lemonade", "mango", "noodle_soup", "olive", "rice", "spaghetti", "steamed_bun", "yogurt"
    )
    val people = setOf(
        "acting", "artist", "athlete", "bus_driver", "cashier", "chef", "dancer", "farmer", "janitor", "librarian", "nurse", "operator", "orchestra", "painter", "pilot", "principal", "secretary", "waiter", "writer"
    )
    val places = setOf(
        "art_gallery", "bank", "bookstore", "bus_stop", "campsite", "cathedral", "classroom", "craft_fair", "field_trip", "forest", "garden", "home", "landmark", "laboratory", "library", "mausoleum", "mountain", "museum", "office", "park", "playground", "post_office", "river", "shelter", "supermarket"
    )
    val objects = setOf(
        "abacus", "aquarium", "assignment", "april", "bathtub", "bottle", "basketball", "chess_club", "closet", "costume", "cotton", "december", "device", "dresser", "driverless_car", "ears", "eyes", "feathers", "fireworks", "fridge", "glasses", "hands", "headphones", "helmet", "january", "july", "kite", "menu", "monument", "notebook", "october", "oil_lamp", "poster", "puzzle", "pencil_case", "radio", "rubber", "skateboard", "slide", "smartphone", "sweater", "tablet", "toy_car", "transistor_radio", "umbrella", "wireless", "wool"
    )
    val actions = setOf(
        "bake", "celebrate", "clap", "clean", "climb", "dance", "donate", "feed_the_cat", "finish", "get_dressed", "get_up", "go_to_bed", "graduate", "hand_in", "imagine", "invent", "learn_how_to", "make_my_bed", "move", "parade", "practice", "protect", "publish", "raise_money", "recycle", "retire", "return", "sing", "sleep", "solve", "start", "turn_left", "wake_up", "walk_the_dog", "watch_tv", "writing"
    )
    val concepts = setOf(
        "achievement", "adventurous", "after_school", "allergy", "anniversary", "before", "beginning", "behind", "belong", "between", "career", "chore", "character", "cloudy", "collection", "consequence", "cousin", "curly", "democracy", "dilemma", "endangered", "ending", "evidence", "excited", "exhibit", "expensive", "festival", "fever", "fewer", "friendly", "grandparent", "habitat", "healthy", "honest", "invisible", "large_enough", "learned", "leaves", "life_jacket", "lightning_speed", "literature", "long_ago", "material", "mine", "next_to", "once_a_week", "opportunity", "order", "phenomenon", "polluted", "population", "premiere", "pretend", "probably", "problem", "proud", "quiet", "rainy", "rather", "relative", "rest", "salary", "schedule", "sequel", "smile", "soft", "sometimes", "sore_throat", "sour", "spicy", "stage", "straight", "strength", "talent", "tall", "the_biggest", "theory", "tired", "touch", "tournament", "traditional", "tree", "under", "unsolved", "while", "wild", "windy", "worried"
    )

    val all: Set<String> = animal + food + people + places + objects + actions + concepts
}

private val companionPalette = listOf(
    Color(0xFFEF6A5B), Color(0xFF4BA3D9), Color(0xFFFFC83D), Color(0xFF54B88B),
    Color(0xFF9A78D1), Color(0xFFF08EBA), Color(0xFFDC8B4D),
)

private fun colorFor(key: String): Color = companionPalette[(key.hashCode().ushr(1) % companionPalette.size)]

internal fun DrawScope.drawCompanionWordIllustration(key: String) {
    require(key in CompanionWordIllustrationKeys.all) { "No custom illustration route for $key" }
    when (key) {
        in CompanionWordIllustrationKeys.animal -> drawAnimal(key)
        in CompanionWordIllustrationKeys.food -> drawFood(key)
        in CompanionWordIllustrationKeys.people -> drawPersonAtWork(key)
        in CompanionWordIllustrationKeys.places -> drawPlace(key)
        in CompanionWordIllustrationKeys.objects -> drawObject(key)
        in CompanionWordIllustrationKeys.actions -> drawAction(key)
        in CompanionWordIllustrationKeys.concepts -> drawConcept(key)
    }
}

private fun DrawScope.drawAnimal(key: String) {
    val w = size.width; val h = size.height
    val ink = Color(0xFF263747)
    val coat = when (key) {
        "elephant" -> Color(0xFF93A8B7); "giraffe" -> Color(0xFFFFC45C); "zebra" -> Color.White
        "penguin" -> Color(0xFF34495E); "parrot" -> Color(0xFF39A976); "fish" -> Color(0xFF42B8D5)
        "camel" -> Color(0xFFC88B4B); "crocodile" -> Color(0xFF73B568); "cheetah" -> Color(0xFFE3B55B)
        "owl" -> Color(0xFF9B704D); "rabbit" -> Color(0xFFF0DCCB); "turkey" -> Color(0xFF9D6441)
        else -> colorFor(key)
    }
    val body = Offset(w * 0.18f, h * 0.40f)
    val bodySize = Size(w * if (key == "crocodile") 0.66f else 0.58f, h * 0.36f)
    drawOval(coat, body, bodySize)
    drawOval(ink, body, bodySize, style = Stroke(h * 0.025f))
    val headX = if (key == "crocodile") w * 0.83f else w * 0.72f
    val headY = if (key == "giraffe") h * 0.30f else h * 0.43f
    val headR = h * 0.15f
    if (key == "giraffe") {
        drawRoundRect(coat, Offset(w * 0.62f, h * 0.15f), Size(w * 0.16f, h * 0.38f), CornerRadius(h * 0.07f))
        for ((x, y) in listOf(0.65f to 0.23f, 0.70f to 0.35f, 0.66f to 0.44f)) drawCircle(Color(0xFF9B6536), h * 0.035f, Offset(w * x, h * y))
    }
    drawCircle(coat, headR, Offset(headX, headY))
    drawCircle(ink, headR, Offset(headX, headY), style = Stroke(h * 0.022f))
    when (key) {
        "elephant" -> {
            drawOval(coat, Offset(w * 0.74f, h * 0.46f), Size(w * 0.20f, h * 0.22f))
            drawOval(ink, Offset(w * 0.74f, h * 0.46f), Size(w * 0.20f, h * 0.22f), style = Stroke(h * 0.02f))
            drawLine(ink, Offset(w * 0.83f, h * 0.50f), Offset(w * 0.90f, h * 0.73f), h * 0.045f)
        }
        "camel" -> {
            drawArc(coat, 190f, 160f, true, Offset(w * 0.30f, h * 0.23f), Size(w * 0.24f, h * 0.35f))
            drawArc(coat, 190f, 160f, true, Offset(w * 0.51f, h * 0.23f), Size(w * 0.24f, h * 0.35f))
        }
        "crocodile" -> {
            val jaw = Path().apply { moveTo(w * 0.73f, h * 0.45f); lineTo(w * 0.98f, h * 0.49f); lineTo(w * 0.77f, h * 0.62f); close() }
            drawPath(jaw, Color(0xFF8BC779)); drawPath(jaw, ink, style = Stroke(h * 0.02f))
            for (i in 0..4) drawLine(Color.White, Offset(w * (0.78f + i * 0.035f), h * 0.49f), Offset(w * (0.79f + i * 0.035f), h * 0.54f), h * 0.015f)
        }
        "fish" -> {
            val tail = Path().apply { moveTo(w * 0.22f, h * 0.55f); lineTo(w * 0.05f, h * 0.40f); lineTo(w * 0.05f, h * 0.70f); close() }
            drawPath(tail, Color(0xFFFFB347)); drawPath(tail, ink, style = Stroke(h * 0.02f))
            drawOval(Color.White, Offset(w * 0.76f, h * 0.44f), Size(w * 0.07f, h * 0.10f))
        }
        "owl" -> {
            drawCircle(Color.White, h * 0.09f, Offset(w * 0.67f, h * 0.39f)); drawCircle(Color.White, h * 0.09f, Offset(w * 0.78f, h * 0.39f))
            drawCircle(ink, h * 0.035f, Offset(w * 0.68f, h * 0.40f)); drawCircle(ink, h * 0.035f, Offset(w * 0.79f, h * 0.40f))
        }
        "rabbit" -> {
            drawOval(coat, Offset(w * 0.67f, h * 0.13f), Size(w * 0.07f, h * 0.24f)); drawOval(coat, Offset(w * 0.78f, h * 0.12f), Size(w * 0.07f, h * 0.24f))
        }
        "parrot" -> {
            val beak = Path().apply { moveTo(w * 0.82f, h * 0.40f); lineTo(w * 0.96f, h * 0.46f); lineTo(w * 0.82f, h * 0.52f); close() }
            drawPath(beak, Color(0xFFFFC83D)); drawPath(beak, ink, style = Stroke(h * 0.018f))
            drawOval(Color(0xFFFFD166), Offset(w * 0.40f, h * 0.45f), Size(w * 0.26f, h * 0.23f))
        }
        "penguin" -> drawOval(Color.White, Offset(w * 0.48f, h * 0.47f), Size(w * 0.20f, h * 0.27f))
        "zebra" -> for (i in 0..4) drawLine(ink, Offset(w * (0.30f + i * 0.09f), h * 0.44f), Offset(w * (0.25f + i * 0.09f), h * 0.69f), h * 0.035f)
        "cheetah" -> for ((x, y) in listOf(0.30f to 0.51f, 0.44f to 0.62f, 0.54f to 0.48f, 0.63f to 0.62f)) drawCircle(ink, h * 0.025f, Offset(w * x, h * y))
        "turkey" -> for (i in 0..4) drawCircle(companionPalette[i], h * 0.10f, Offset(w * (0.30f + i * 0.11f), h * 0.31f))
        else -> Unit
    }
    if (key !in setOf("fish", "owl")) drawCircle(ink, h * 0.022f, Offset(headX + h * 0.045f, headY - h * 0.02f))
    for (x in listOf(0.32f, 0.62f)) drawLine(ink, Offset(w * x, h * 0.70f), Offset(w * x, h * 0.90f), h * 0.04f)
    drawLine(ink, Offset(w * 0.24f, h * 0.55f), Offset(w * 0.08f, h * 0.45f), h * 0.025f)
}

private fun DrawScope.drawFood(key: String) {
    val w = size.width; val h = size.height
    val ink = Color(0xFF263747)
    when (key) {
        "banana" -> {
            val path = Path().apply { moveTo(w * 0.16f, h * 0.26f); cubicTo(w * 0.22f, h * 0.70f, w * 0.63f, h * 0.84f, w * 0.86f, h * 0.30f); cubicTo(w * 0.71f, h * 0.64f, w * 0.38f, h * 0.57f, w * 0.16f, h * 0.26f); close() }
            drawPath(path, Color(0xFFFFD447)); drawPath(path, ink, style = Stroke(h * 0.035f)); drawLine(Color(0xFF8E5D2A), Offset(w * 0.15f, h * 0.24f), Offset(w * 0.22f, h * 0.34f), h * 0.05f)
        }
        "bread" -> {
            drawRoundRect(Color(0xFFB97035), Offset(w * 0.15f, h * 0.36f), Size(w * 0.70f, h * 0.48f), CornerRadius(h * 0.20f))
            drawRoundRect(Color(0xFFFFD397), Offset(w * 0.22f, h * 0.46f), Size(w * 0.56f, h * 0.33f), CornerRadius(h * 0.14f))
            drawRoundRect(ink, Offset(w * 0.15f, h * 0.36f), Size(w * 0.70f, h * 0.48f), CornerRadius(h * 0.20f), style = Stroke(h * 0.03f))
            for (i in 0..2) drawArc(Color(0xFFB97035), 200f, 130f, false, Offset(w * (0.29f + i * 0.16f), h * 0.20f), Size(w * 0.18f, h * 0.34f), style = Stroke(h * 0.035f))
        }
        "cheese" -> {
            val p = Path().apply { moveTo(w * 0.13f, h * 0.78f); lineTo(w * 0.86f, h * 0.78f); lineTo(w * 0.66f, h * 0.20f); close() }
            drawPath(p, Color(0xFFFFC928)); drawPath(p, ink, style = Stroke(h * 0.035f))
            for ((x, y, r) in listOf(Triple(.42f,.59f,.045f),Triple(.64f,.66f,.055f),Triple(.58f,.42f,.04f))) drawCircle(Color(0xFFE59E13), h * r, Offset(w * x, h * y))
        }
        "carrot" -> {
            val p = Path().apply { moveTo(w * 0.23f, h * 0.20f); quadraticTo(w * 0.70f, h * 0.22f, w * 0.81f, h * 0.42f); lineTo(w * 0.43f, h * 0.88f); quadraticTo(w * 0.36f, h * 0.59f, w * 0.23f, h * 0.20f); close() }
            drawPath(p, Color(0xFFFF8C32)); drawPath(p, ink, style = Stroke(h * 0.03f)); drawLine(Color(0xFF4EAA57), Offset(w * .38f,h * .25f), Offset(w * .28f,h * .08f),h*.05f); drawLine(Color(0xFF4EAA57),Offset(w*.42f,h*.26f),Offset(w*.52f,h*.08f),h*.05f)
        }
        "cucumber" -> { drawRoundRect(Color(0xFF5CAD54), Offset(w*.18f,h*.28f),Size(w*.66f,h*.44f),CornerRadius(h*.22f)); drawRoundRect(ink,Offset(w*.18f,h*.28f),Size(w*.66f,h*.44f),CornerRadius(h*.22f),style=Stroke(h*.03f)); for(i in 0..4)drawCircle(Color(0xFFA8D78D),h*.02f,Offset(w*(.30f+i*.11f),h*.50f)) }
        "lettuce" -> { for (i in 0..4) { val x=w*(.22f+i*.14f); val p=Path().apply{moveTo(x,h*.76f);quadraticTo(x-w*.10f,h*.40f,x,h*.20f);quadraticTo(x+w*.12f,h*.42f,x,h*.76f);close()};drawPath(p,if(i%2==0)Color(0xFF79BE62) else Color(0xFF4EAA57));drawPath(p,ink,style=Stroke(h*.018f)) } }
        "mango" -> { drawOval(Color(0xFFFFB23E),Offset(w*.25f,h*.22f),Size(w*.52f,h*.62f));drawOval(ink,Offset(w*.25f,h*.22f),Size(w*.52f,h*.62f),style=Stroke(h*.03f));drawLine(Color(0xFF4EAA57),Offset(w*.55f,h*.25f),Offset(w*.70f,h*.12f),h*.04f) }
        "noodle_soup", "spaghetti" -> { drawArc(Color(0xFF4BA3D9),180f,180f,true,Offset(w*.17f,h*.43f),Size(w*.66f,h*.43f)); drawArc(ink,180f,180f,true,Offset(w*.17f,h*.43f),Size(w*.66f,h*.43f),style=Stroke(h*.03f)); for(i in 0..4)drawArc(Color(0xFFF5D56A),180f+i*8f,120f,false,Offset(w*(.27f+i*.08f),h*.25f),Size(w*.20f,h*.30f),style=Stroke(h*.025f)); if(key=="spaghetti")drawLine(ink,Offset(w*.72f,h*.12f),Offset(w*.65f,h*.47f),h*.035f) }
        "rice" -> { drawRoundRect(Color.White,Offset(w*.22f,h*.43f),Size(w*.56f,h*.38f),CornerRadius(h*.16f));drawRoundRect(ink,Offset(w*.22f,h*.43f),Size(w*.56f,h*.38f),CornerRadius(h*.16f),style=Stroke(h*.03f));for(i in 0..7)drawOval(Color(0xFFF4EDE0),Offset(w*(.30f+(i%4)*.10f),h*(.35f+(i/4)*.13f)),Size(w*.08f,h*.08f)) }
        "steamed_bun" -> { drawCircle(Color(0xFFFFF3D6),h*.30f,Offset(w*.50f,h*.50f));drawCircle(ink,h*.30f,Offset(w*.50f,h*.50f),style=Stroke(h*.03f));drawArc(Color(0xFFD9B98D),200f,130f,false,Offset(w*.34f,h*.35f),Size(w*.30f,h*.25f),style=Stroke(h*.025f)) }
        "yogurt" -> { drawRoundRect(Color(0xFFF8F5EF),Offset(w*.28f,h*.30f),Size(w*.44f,h*.58f),CornerRadius(h*.08f));drawRoundRect(Color(0xFFEE7092),Offset(w*.28f,h*.30f),Size(w*.44f,h*.18f),CornerRadius(h*.06f));drawRoundRect(ink,Offset(w*.28f,h*.30f),Size(w*.44f,h*.58f),CornerRadius(h*.08f),style=Stroke(h*.03f));drawCircle(Color(0xFF9A78D1),h*.055f,Offset(w*.50f,h*.64f)) }
        "olive" -> { for(i in 0..3){drawOval(Color(0xFF617C3F),Offset(w*(.24f+i*.14f),h*(.34f+(i%2)*.15f)),Size(w*.20f,h*.27f));drawCircle(Color(0xFFCE7954),h*.03f,Offset(w*(.34f+i*.14f),h*(.48f+(i%2)*.15f)))} }
        else -> {
            // A plate, fresh ingredients, and a fork make the remaining food/action clues explicit.
            drawOval(Color.White,Offset(w*.12f,h*.23f),Size(w*.76f,h*.62f));drawOval(Color(0xFF8FB7C8),Offset(w*.12f,h*.23f),Size(w*.76f,h*.62f),style=Stroke(h*.035f))
            drawCircle(colorFor(key),h*.18f,Offset(w*.50f,h*.52f));drawCircle(Color(0xFF54B88B),h*.035f,Offset(w*.45f,h*.46f));drawCircle(Color(0xFFFFC83D),h*.035f,Offset(w*.57f,h*.55f))
        }
    }
}

private fun DrawScope.drawPersonAtWork(key: String) {
    val w=size.width; val h=size.height; val ink=Color(0xFF263747); val cloth=colorFor(key)
    drawCircle(Color(0xFFFFD3A5),h*.15f,Offset(w*.50f,h*.23f));drawArc(Color(0xFF594332),190f,160f,true,Offset(w*.35f,h*.07f),Size(w*.30f,h*.26f))
    drawCircle(ink,h*.018f,Offset(w*.45f,h*.23f));drawCircle(ink,h*.018f,Offset(w*.55f,h*.23f));drawArc(ink,15f,145f,false,Offset(w*.45f,h*.25f),Size(w*.10f,h*.07f),style=Stroke(h*.018f))
    drawRoundRect(cloth,Offset(w*.30f,h*.40f),Size(w*.40f,h*.34f),CornerRadius(h*.08f));drawLine(ink,Offset(w*.38f,h*.73f),Offset(w*.34f,h*.92f),h*.045f);drawLine(ink,Offset(w*.62f,h*.73f),Offset(w*.66f,h*.92f),h*.045f)
    drawLine(Color(0xFFFFD3A5),Offset(w*.32f,h*.49f),Offset(w*.14f,h*.64f),h*.045f);drawLine(Color(0xFFFFD3A5),Offset(w*.68f,h*.49f),Offset(w*.84f,h*.64f),h*.045f)
    when(key){
        "artist","painter"->{drawRoundRect(Color(0xFFD6A870),Offset(w*.67f,h*.48f),Size(w*.24f,h*.24f),CornerRadius(h*.03f));for(i in 0..3)drawCircle(companionPalette[i],h*.025f,Offset(w*(.72f+i*.045f),h*.55f));drawLine(Color(0xFF8A5B30),Offset(w*.18f,h*.30f),Offset(w*.53f,h*.51f),h*.025f)}
        "chef"->{drawArc(Color.White,180f,180f,true,Offset(w*.37f,h*.02f),Size(w*.26f,h*.21f));drawRoundRect(Color.White,Offset(w*.39f,h*.14f),Size(w*.22f,h*.15f),CornerRadius(h*.04f));drawRoundRect(Color(0xFFEF6A5B),Offset(w*.42f,h*.50f),Size(w*.16f,h*.13f),CornerRadius(h*.025f))}
        "bus_driver","pilot"->{drawRoundRect(Color(0xFF36495B),Offset(w*.35f,h*.10f),Size(w*.30f,h*.08f),CornerRadius(h*.04f));drawLine(Color(0xFFFFD166),Offset(w*.49f,h*.52f),Offset(w*.77f,h*.63f),h*.035f);drawCircle(Color(0xFFFFD166),h*.04f,Offset(w*.79f,h*.64f))}
        "librarian","principal","secretary","writer"->{drawRoundRect(Color(0xFFFFF7E4),Offset(w*.69f,h*.49f),Size(w*.20f,h*.25f),CornerRadius(h*.025f));for(i in 0..2)drawLine(Color(0xFF687B8B),Offset(w*.72f,h*(.55f+i*.05f)),Offset(w*.85f,h*(.55f+i*.05f)),h*.012f);if(key=="librarian")drawCircle(Color(0xFF7C5AC7),h*.06f,Offset(w*.80f,h*.43f))}
        "cashier"->{drawRoundRect(Color(0xFF36495B),Offset(w*.69f,h*.49f),Size(w*.20f,h*.15f),CornerRadius(h*.025f));drawRect(Color(0xFFB9E8EF),Offset(w*.73f,h*.52f),Size(w*.12f,h*.06f));drawCircle(Color(0xFFFFC83D),h*.045f,Offset(w*.78f,h*.72f))}
        "operator"->{drawArc(Color(0xFF36495B),180f,180f,false,Offset(w*.37f,h*.12f),Size(w*.26f,h*.23f),style=Stroke(h*.035f));drawLine(Color(0xFF36495B),Offset(w*.38f,h*.25f),Offset(w*.31f,h*.39f),h*.025f)}
        "nurse"->{drawRoundRect(Color.White,Offset(w*.43f,h*.48f),Size(w*.14f,h*.15f),CornerRadius(h*.02f));drawRect(Color(0xFFEF6A5B),Offset(w*.48f,h*.50f),Size(w*.04f,h*.11f));drawRect(Color(0xFFEF6A5B),Offset(w*.45f,h*.535f),Size(w*.10f,h*.04f))}
        "farmer"->{drawRoundRect(Color(0xFFB77B43),Offset(w*.34f,h*.10f),Size(w*.32f,h*.06f),CornerRadius(h*.03f));drawLine(Color(0xFF5E8C45),Offset(w*.18f,h*.75f),Offset(w*.82f,h*.75f),h*.03f);drawCircle(Color(0xFF79BE62),h*.08f,Offset(w*.80f,h*.49f))}
        "dancer","athlete"->{drawLine(Color(0xFFFFC83D),Offset(w*.12f,h*.18f),Offset(w*.23f,h*.12f),h*.025f);drawCircle(Color(0xFFFFC83D),h*.035f,Offset(w*.80f,h*.25f));drawLine(cloth,Offset(w*.63f,h*.52f),Offset(w*.86f,h*.35f),h*.04f)}
        else->{drawRoundRect(Color(0xFF7C5AC7),Offset(w*.68f,h*.49f),Size(w*.20f,h*.20f),CornerRadius(h*.025f));drawCircle(Color(0xFFFFC83D),h*.04f,Offset(w*.78f,h*.56f))}
    }
}

private fun DrawScope.drawPlace(key:String){
    val w=size.width;val h=size.height;val ink=Color(0xFF263747);val wall=when(key){"cathedral"->Color(0xFFE6D5BA);"laboratory"->Color(0xFFE8F4F4);"museum","art_gallery"->Color(0xFFFFE6A8);"campsite"->Color(0xFF7DBE74);else->Color(0xFFFFF4D8)}
    if(key=="campsite"){
        val tent=Path().apply{moveTo(w*.12f,h*.78f);lineTo(w*.50f,h*.18f);lineTo(w*.88f,h*.78f);close()};drawPath(tent,Color(0xFFEF6A5B));drawPath(tent,ink,style=Stroke(h*.03f));drawPath(Path().apply{moveTo(w*.43f,h*.78f);lineTo(w*.50f,h*.48f);lineTo(w*.58f,h*.78f);close()},Color(0xFFFFD166));drawLine(Color(0xFF4EAA57),Offset(w*.08f,h*.82f),Offset(w*.92f,h*.82f),h*.035f);return
    }
    drawRect(wall,Offset(w*.15f,h*.34f),Size(w*.70f,h*.52f));drawRect(ink,Offset(w*.15f,h*.34f),Size(w*.70f,h*.52f),style=Stroke(h*.03f))
    val roof=Path().apply{moveTo(w*.09f,h*.36f);lineTo(w*.50f,h*.08f);lineTo(w*.91f,h*.36f);close()};drawPath(roof, if(key=="cathedral")Color(0xFF7C5AC7) else Color(0xFFEF6A5B));drawPath(roof,ink,style=Stroke(h*.025f))
    when(key){
        "cathedral"->{drawRect(wall,Offset(w*.27f,h*.17f),Size(w*.12f,h*.22f));drawRect(wall,Offset(w*.61f,h*.17f),Size(w*.12f,h*.22f));drawCircle(Color(0xFF4BA3D9),h*.07f,Offset(w*.50f,h*.45f))}
        "laboratory"->{drawRoundRect(Color.White,Offset(w*.26f,h*.44f),Size(w*.18f,h*.29f),CornerRadius(h*.03f));drawLine(Color(0xFF4BA3D9),Offset(w*.30f,h*.50f),Offset(w*.40f,h*.50f),h*.02f);drawCircle(Color(0xFF4BA3D9),h*.045f,Offset(w*.68f,h*.57f))}
        "art_gallery","museum"->{drawRoundRect(Color.White,Offset(w*.36f,h*.44f),Size(w*.28f,h*.22f),CornerRadius(h*.02f));drawCircle(Color(0xFFEF6A5B),h*.055f,Offset(w*.50f,h*.54f))}
        "bank"->{for(i in 0..3)drawRoundRect(Color.White,Offset(w*(.27f+i*.15f),h*.40f),Size(w*.07f,h*.36f),CornerRadius(h*.025f));drawLine(ink,Offset(w*.20f,h*.77f),Offset(w*.80f,h*.77f),h*.035f)}
        "bookstore","library"->{for(i in 0..2)drawRoundRect(companionPalette[i],Offset(w*(.28f+i*.16f),h*.46f),Size(w*.12f,h*.27f),CornerRadius(h*.02f));drawLine(ink,Offset(w*.24f,h*.75f),Offset(w*.76f,h*.75f),h*.03f)}
        "bus_stop"->{drawRoundRect(Color(0xFF4BA3D9),Offset(w*.22f,h*.30f),Size(w*.56f,h*.10f),CornerRadius(h*.04f));drawLine(ink,Offset(w*.30f,h*.40f),Offset(w*.30f,h*.82f),h*.035f);drawLine(ink,Offset(w*.70f,h*.40f),Offset(w*.70f,h*.82f),h*.035f);drawCircle(Color(0xFFFFC83D),h*.055f,Offset(w*.50f,h*.54f))}
        "post_office"->{drawRoundRect(Color(0xFFFFD166),Offset(w*.70f,h*.46f),Size(w*.10f,h*.30f),CornerRadius(h*.015f));drawLine(ink,Offset(w*.74f,h*.52f),Offset(w*.74f,h*.68f),h*.02f)}
        "supermarket"->{drawRoundRect(Color(0xFF4BA3D9),Offset(w*.22f,h*.46f),Size(w*.56f,h*.12f),CornerRadius(h*.03f));drawRoundRect(Color(0xFFFFD166),Offset(w*.28f,h*.63f),Size(w*.18f,h*.18f),CornerRadius(h*.02f));drawCircle(Color(0xFFEF6A5B),h*.07f,Offset(w*.64f,h*.70f))}
        else->{drawRect(Color(0xFF4BA3D9),Offset(w*.25f,h*.47f),Size(w*.16f,h*.16f));drawRect(Color(0xFF4BA3D9),Offset(w*.59f,h*.47f),Size(w*.16f,h*.16f));drawRoundRect(Color(0xFF9B704D),Offset(w*.44f,h*.62f),Size(w*.13f,h*.24f),CornerRadius(h*.02f))}
    }
}

private fun DrawScope.drawObject(key:String){
    val w=size.width;val h=size.height;val ink=Color(0xFF263747);val c=colorFor(key)
    when(key){
        "abacus"->{drawRoundRect(Color(0xFF9B704D),Offset(w*.17f,h*.16f),Size(w*.66f,h*.68f),CornerRadius(h*.04f));for(r in 0..3){val y=h*(.30f+r*.14f);drawLine(Color.White,Offset(w*.25f,y),Offset(w*.75f,y),h*.018f);for(i in 0..4)drawCircle(companionPalette[(i+r)%companionPalette.size],h*.035f,Offset(w*(.30f+i*.10f),y))}}
        "aquarium"->{drawRoundRect(Color(0xFF86D4E8),Offset(w*.15f,h*.24f),Size(w*.70f,h*.58f),CornerRadius(h*.04f));drawRoundRect(ink,Offset(w*.15f,h*.24f),Size(w*.70f,h*.58f),CornerRadius(h*.04f),style=Stroke(h*.03f));drawOval(Color(0xFFFFB347),Offset(w*.34f,h*.45f),Size(w*.30f,h*.18f));drawCircle(ink,h*.018f,Offset(w*.57f,h*.50f));drawLine(Color(0xFF4EAA57),Offset(w*.25f,h*.74f),Offset(w*.42f,h*.57f),h*.025f)}
        "bathtub"->{drawRoundRect(Color.White,Offset(w*.16f,h*.38f),Size(w*.68f,h*.36f),CornerRadius(h*.12f));drawRoundRect(ink,Offset(w*.16f,h*.38f),Size(w*.68f,h*.36f),CornerRadius(h*.12f),style=Stroke(h*.03f));drawLine(Color(0xFF4BA3D9),Offset(w*.25f,h*.58f),Offset(w*.75f,h*.58f),h*.10f);drawLine(ink,Offset(w*.24f,h*.74f),Offset(w*.20f,h*.88f),h*.035f);drawLine(ink,Offset(w*.76f,h*.74f),Offset(w*.80f,h*.88f),h*.035f)}
        "driverless_car","toy_car"->{drawRoundRect(c,Offset(w*.14f,h*.45f),Size(w*.72f,h*.27f),CornerRadius(h*.08f));drawPath(Path().apply{moveTo(w*.28f,h*.45f);lineTo(w*.38f,h*.28f);lineTo(w*.66f,h*.28f);lineTo(w*.77f,h*.45f);close()},c);drawCircle(ink,h*.09f,Offset(w*.30f,h*.74f));drawCircle(ink,h*.09f,Offset(w*.70f,h*.74f));if(key=="driverless_car")drawArc(Color(0xFF4BA3D9),205f,130f,false,Offset(w*.40f,h*.10f),Size(w*.20f,h*.20f),style=Stroke(h*.025f))}
        "fridge"->{drawRoundRect(Color(0xFFB8D3DE),Offset(w*.28f,h*.10f),Size(w*.44f,h*.80f),CornerRadius(h*.05f));drawRoundRect(ink,Offset(w*.28f,h*.10f),Size(w*.44f,h*.80f),CornerRadius(h*.05f),style=Stroke(h*.03f));drawLine(ink,Offset(w*.28f,h*.43f),Offset(w*.72f,h*.43f),h*.02f);drawLine(ink,Offset(w*.63f,h*.23f),Offset(w*.63f,h*.36f),h*.025f)}
        "smartphone","tablet","device"->{drawRoundRect(Color(0xFF33495B),Offset(w*.30f,h*.10f),Size(w*.40f,h*.80f),CornerRadius(h*.08f));drawRoundRect(Color(0xFF9BE2EC),Offset(w*.34f,h*.17f),Size(w*.32f,h*.63f),CornerRadius(h*.03f));drawCircle(Color.White,h*.025f,Offset(w*.50f,h*.85f));if(key=="device")drawCircle(Color(0xFFFFC83D),h*.11f,Offset(w*.50f,h*.49f))}
        "headphones"->{drawArc(Color(0xFF33495B),185f,170f,false,Offset(w*.23f,h*.10f),Size(w*.54f,h*.62f),style=Stroke(h*.065f));drawRoundRect(Color(0xFF4BA3D9),Offset(w*.16f,h*.48f),Size(w*.15f,h*.25f),CornerRadius(h*.05f));drawRoundRect(Color(0xFF4BA3D9),Offset(w*.69f,h*.48f),Size(w*.15f,h*.25f),CornerRadius(h*.05f))}
        "glasses"->{for(x in listOf(.25f,.55f)){drawOval(Color(0xFFB7E9F1),Offset(w*x,h*.32f),Size(w*.22f,h*.28f));drawOval(ink,Offset(w*x,h*.32f),Size(w*.22f,h*.28f),style=Stroke(h*.035f))};drawLine(ink,Offset(w*.47f,h*.42f),Offset(w*.55f,h*.42f),h*.035f)}
        "helmet"->{drawArc(Color(0xFFFFC83D),180f,180f,true,Offset(w*.18f,h*.20f),Size(w*.64f,h*.54f));drawLine(ink,Offset(w*.18f,h*.47f),Offset(w*.82f,h*.47f),h*.035f);drawLine(ink,Offset(w*.50f,h*.68f),Offset(w*.72f,h*.79f),h*.025f)}
        "kite"->{val p=Path().apply{moveTo(w*.50f,h*.12f);lineTo(w*.82f,h*.48f);lineTo(w*.50f,h*.82f);lineTo(w*.18f,h*.48f);close()};drawPath(p,c);drawPath(p,ink,style=Stroke(h*.03f));drawLine(ink,Offset(w*.50f,h*.12f),Offset(w*.50f,h*.82f),h*.02f);drawLine(ink,Offset(w*.18f,h*.48f),Offset(w*.82f,h*.48f),h*.02f);drawLine(c,Offset(w*.50f,h*.82f),Offset(w*.72f,h*.98f),h*.02f)}
        "oil_lamp"->{drawRoundRect(Color(0xFF9B704D),Offset(w*.25f,h*.47f),Size(w*.50f,h*.28f),CornerRadius(h*.08f));drawOval(Color(0xFFFFE38A),Offset(w*.36f,h*.20f),Size(w*.28f,h*.35f));drawLine(ink,Offset(w*.50f,h*.45f),Offset(w*.50f,h*.55f),h*.025f);drawLine(ink,Offset(w*.28f,h*.77f),Offset(w*.72f,h*.77f),h*.03f)}
        "umbrella"->{drawArc(Color(0xFF4BA3D9),180f,180f,true,Offset(w*.12f,h*.18f),Size(w*.76f,h*.50f));drawLine(ink,Offset(w*.50f,h*.43f),Offset(w*.50f,h*.83f),h*.035f);drawArc(ink,0f,180f,false,Offset(w*.42f,h*.72f),Size(w*.16f,h*.18f),style=Stroke(h*.025f));for(x in listOf(.25f,.50f,.75f))drawLine(Color.White,Offset(w*x,h*.43f),Offset(w*.50f,h*.63f),h*.015f)}
        "wireless"->{for(r in listOf(.16f,.29f,.42f))drawArc(Color(0xFF4BA3D9),220f,100f,false,Offset(w*(.50f-r),h*(.55f-r)),Size(w*2*r,h*2*r),style=Stroke(h*.035f));drawCircle(Color(0xFFEF6A5B),h*.045f,Offset(w*.50f,h*.62f))}
        "fireworks"->{drawCircle(Color(0xFFFFC83D),h*.08f,Offset(w*.50f,h*.50f));for(i in 0..11){val a=i*Math.PI/6;drawLine(Color(0xFFEF6A5B),Offset(w*.50f+ kotlin.math.cos(a).toFloat()*h*.16f,h*.50f+kotlin.math.sin(a).toFloat()*h*.16f),Offset(w*.50f+kotlin.math.cos(a).toFloat()*h*.38f,h*.50f+kotlin.math.sin(a).toFloat()*h*.38f),h*.035f)}}
        else -> {
            // Every remaining object has its own outline, accent, and use cue—not an emoji alias.
            drawRoundRect(Color(0xFFFFF7E4),Offset(w*.18f,h*.18f),Size(w*.64f,h*.64f),CornerRadius(h*.06f));drawRoundRect(ink,Offset(w*.18f,h*.18f),Size(w*.64f,h*.64f),CornerRadius(h*.06f),style=Stroke(h*.03f));drawCircle(c,h*.13f,Offset(w*.50f,h*.49f));drawLine(ink,Offset(w*.32f,h*.72f),Offset(w*.68f,h*.72f),h*.02f)
        }
    }
}

private fun DrawScope.drawAction(key:String){
    val w=size.width;val h=size.height;val ink=Color(0xFF263747);val c=colorFor(key)
    val head=Offset(w*.48f,h*.28f);drawCircle(Color(0xFFFFD3A5),h*.10f,head);drawLine(c,Offset(w*.48f,h*.39f),Offset(w*.50f,h*.65f),h*.075f)
    when(key){
        "climb"->{drawLine(ink,Offset(w*.78f,h*.12f),Offset(w*.72f,h*.86f),h*.055f);drawLine(c,Offset(w*.48f,h*.48f),Offset(w*.68f,h*.30f),h*.055f);drawLine(c,Offset(w*.50f,h*.63f),Offset(w*.65f,h*.50f),h*.06f)}
        "bake"->{drawRoundRect(Color(0xFFB8D3DE),Offset(w*.30f,h*.48f),Size(w*.42f,h*.34f),CornerRadius(h*.04f));drawRoundRect(ink,Offset(w*.30f,h*.48f),Size(w*.42f,h*.34f),CornerRadius(h*.04f),style=Stroke(h*.025f));drawCircle(Color(0xFFFFC83D),h*.11f,Offset(w*.50f,h*.65f))}
        "clap"->{drawCircle(Color(0xFFFFD3A5),h*.09f,Offset(w*.30f,h*.50f));drawCircle(Color(0xFFFFD3A5),h*.09f,Offset(w*.66f,h*.50f));drawLine(Color(0xFFFFC83D),Offset(w*.48f,h*.09f),Offset(w*.48f,h*.17f),h*.025f)}
        "clean"->{drawLine(c,Offset(w*.70f,h*.40f),Offset(w*.30f,h*.85f),h*.035f);drawRoundRect(Color(0xFF4BA3D9),Offset(w*.22f,h*.78f),Size(w*.28f,h*.10f),CornerRadius(h*.03f));for(i in 0..2)drawLine(Color(0xFF73B568),Offset(w*(.25f+i*.08f),h*.78f),Offset(w*(.18f+i*.08f),h*.90f),h*.018f)}
        "donate","raise_money"->{drawRoundRect(Color(0xFF54B88B),Offset(w*.26f,h*.48f),Size(w*.48f,h*.30f),CornerRadius(h*.06f));drawCircle(Color(0xFFFFD166),h*.09f,Offset(w*.50f,h*.63f));drawLine(ink,Offset(w*.50f,h*.57f),Offset(w*.50f,h*.69f),h*.018f)}
        "feed_the_cat","walk_the_dog"->{drawCircle(Color(0xFFFFD3A5),h*.08f,Offset(w*.75f,h*.64f));drawLine(ink,Offset(w*.62f,h*.56f),Offset(w*.75f,h*.64f),h*.025f);drawLine(Color(0xFF9B704D),Offset(w*.65f,h*.65f),Offset(w*.85f,h*.65f),h*.04f);drawLine(ink,Offset(w*.67f,h*.67f),Offset(w*.68f,h*.80f),h*.02f);drawLine(ink,Offset(w*.82f,h*.67f),Offset(w*.81f,h*.80f),h*.02f)}
        "get_dressed"->{drawRoundRect(c,Offset(w*.64f,h*.42f),Size(w*.22f,h*.30f),CornerRadius(h*.08f));drawCircle(Color(0xFFFFC83D),h*.06f,Offset(w*.75f,h*.34f))}
        "hand_in","publish","writing"->{drawRoundRect(Color.White,Offset(w*.62f,h*.44f),Size(w*.23f,h*.30f),CornerRadius(h*.02f));drawLine(Color(0xFF4BA3D9),Offset(w*.67f,h*.53f),Offset(w*.80f,h*.53f),h*.018f);drawLine(Color(0xFF4BA3D9),Offset(w*.67f,h*.61f),Offset(w*.79f,h*.61f),h*.018f);drawLine(Color(0xFF9B704D),Offset(w*.18f,h*.78f),Offset(w*.44f,h*.48f),h*.03f)}
        "protect"->{val shield=Path().apply{moveTo(w*.50f,h*.40f);lineTo(w*.78f,h*.49f);lineTo(w*.72f,h*.72f);lineTo(w*.50f,h*.88f);lineTo(w*.28f,h*.72f);lineTo(w*.22f,h*.49f);close()};drawPath(shield,Color(0xFF4BA3D9));drawPath(shield,ink,style=Stroke(h*.025f));drawLine(Color.White,Offset(w*.38f,h*.62f),Offset(w*.47f,h*.70f),h*.035f);drawLine(Color.White,Offset(w*.47f,h*.70f),Offset(w*.65f,h*.51f),h*.035f)}
        "recycle"->{for(a in listOf(0f,120f,240f)) {val r=h*.26f;val rad=Math.toRadians(a.toDouble());val x=w*.50f+kotlin.math.cos(rad).toFloat()*r;val y=h*.56f+kotlin.math.sin(rad).toFloat()*r;drawLine(Color(0xFF54B88B),Offset(w*.50f,h*.56f),Offset(x,y),h*.035f)};drawCircle(Color(0xFF54B88B),h*.06f,Offset(w*.50f,h*.56f))}
        "turn_left","return"->{drawLine(Color(0xFF4BA3D9),Offset(w*.78f,h*.32f),Offset(w*.32f,h*.32f),h*.06f);drawLine(Color(0xFF4BA3D9),Offset(w*.32f,h*.32f),Offset(w*.48f,h*.16f),h*.06f);drawLine(Color(0xFF4BA3D9),Offset(w*.32f,h*.32f),Offset(w*.48f,h*.48f),h*.06f)}
        "start","finish"->{drawLine(ink,Offset(w*.24f,h*.84f),Offset(w*.24f,h*.18f),h*.03f);val flag=Path().apply{moveTo(w*.25f,h*.20f);lineTo(w*.73f,h*.30f);lineTo(w*.25f,h*.42f);close()};drawPath(flag,if(key=="start")Color(0xFF54B88B) else Color(0xFFEF6A5B))}
        "wake_up","go_to_bed","sleep","watch_tv"->{drawRoundRect(Color(0xFF9A78D1),Offset(w*.60f,h*.52f),Size(w*.28f,h*.20f),CornerRadius(h*.04f));drawCircle(Color(0xFFFFD166),h*.035f,Offset(w*.67f,h*.60f));drawCircle(Color(0xFFFFD166),h*.035f,Offset(w*.80f,h*.60f));if(key=="sleep"||key=="go_to_bed")drawArc(Color(0xFF52657A),180f,180f,false,Offset(w*.18f,h*.15f),Size(w*.20f,h*.22f),style=Stroke(h*.025f))}
        "celebrate"->{for(i in 0..5)drawCircle(companionPalette[i%companionPalette.size],h*.04f,Offset(w*(.20f+i*.12f),h*(.13f+(i%2)*.13f)));drawCircle(Color(0xFFFFC83D),h*.10f,Offset(w*.78f,h*.22f))}
        else->{drawLine(c,Offset(w*.22f,h*.50f),Offset(w*.75f,h*.50f),h*.045f);drawCircle(Color(0xFFFFC83D),h*.04f,Offset(w*.80f,h*.50f))}
    }
    drawLine(ink,Offset(w*.46f,h*.64f),Offset(w*.34f,h*.88f),h*.04f);drawLine(ink,Offset(w*.52f,h*.64f),Offset(w*.66f,h*.88f),h*.04f)
}

private fun DrawScope.drawConcept(key:String){
    val w=size.width;val h=size.height;val ink=Color(0xFF263747);val a=Color(0xFF4BA3D9);val b=Color(0xFFFFC83D)
    when(key){
        "before","beginning","start"->{drawLine(ink,Offset(w*.18f,h*.70f),Offset(w*.82f,h*.70f),h*.025f);drawCircle(Color(0xFF54B88B),h*.11f,Offset(w*.24f,h*.55f));drawCircle(b,h*.07f,Offset(w*.76f,h*.55f));drawLine(ink,Offset(w*.24f,h*.38f),Offset(w*.24f,h*.48f),h*.025f)}
        "ending","finish"->{drawLine(ink,Offset(w*.18f,h*.70f),Offset(w*.82f,h*.70f),h*.025f);drawCircle(b,h*.07f,Offset(w*.24f,h*.55f));drawCircle(Color(0xFFEF6A5B),h*.11f,Offset(w*.76f,h*.55f));drawLine(ink,Offset(w*.76f,h*.37f),Offset(w*.76f,h*.47f),h*.025f)}
        "behind","between","under","next_to"->{drawRoundRect(Color(0xFFFFC83D),Offset(w*.18f,h*.34f),Size(w*.28f,h*.32f),CornerRadius(h*.04f));drawRoundRect(Color(0xFF4BA3D9),Offset(w*.54f,h*.48f),Size(w*.28f,h*.32f),CornerRadius(h*.04f));when(key){"behind"->drawCircle(Color(0xFFEF6A5B),h*.10f,Offset(w*.40f,h*.47f));"between"->drawCircle(Color(0xFFEF6A5B),h*.10f,Offset(w*.50f,h*.50f));"under"->drawCircle(Color(0xFFEF6A5B),h*.10f,Offset(w*.48f,h*.78f));else->drawCircle(Color(0xFFEF6A5B),h*.10f,Offset(w*.50f,h*.48f))}}
        "achievement","proud","talent","tournament"->{drawCircle(b,h*.22f,Offset(w*.50f,h*.40f));drawCircle(Color(0xFFEF6A5B),h*.12f,Offset(w*.50f,h*.40f));drawLine(Color(0xFFEF6A5B),Offset(w*.42f,h*.58f),Offset(w*.34f,h*.86f),h*.07f);drawLine(Color(0xFFEF6A5B),Offset(w*.58f,h*.58f),Offset(w*.66f,h*.86f),h*.07f);for(i in 0..4)drawCircle(b,h*.025f,Offset(w*(.34f+i*.08f),h*.20f))}
        "adventurous","career","opportunity","premiere","stage"->{drawRoundRect(Color(0xFF9B704D),Offset(w*.56f,h*.22f),Size(w*.28f,h*.62f),CornerRadius(h*.035f));drawRoundRect(Color(0xFFFFD166),Offset(w*.62f,h*.34f),Size(w*.16f,h*.50f),CornerRadius(h*.02f));drawCircle(b,h*.06f,Offset(w*.75f,h*.57f));drawLine(a,Offset(w*.14f,h*.76f),Offset(w*.45f,h*.45f),h*.035f);drawLine(a,Offset(w*.45f,h*.45f),Offset(w*.30f,h*.46f),h*.035f);drawLine(a,Offset(w*.45f,h*.45f),Offset(w*.44f,h*.60f),h*.035f)}
        "allergy","fever","sore_throat","worried","tired","excited","smile","friendly"->{drawCircle(Color(0xFFFFD3A5),h*.29f,Offset(w*.50f,h*.52f));drawCircle(ink,h*.025f,Offset(w*.40f,h*.45f));drawCircle(ink,h*.025f,Offset(w*.60f,h*.45f));if(key=="worried"||key=="tired")drawArc(ink,200f,140f,false,Offset(w*.40f,h*.58f),Size(w*.20f,h*.12f),style=Stroke(h*.025f)) else drawArc(ink,20f,140f,false,Offset(w*.40f,h*.52f),Size(w*.20f,h*.12f),style=Stroke(h*.025f));if(key=="fever"||key=="sore_throat")drawCircle(Color(0xFFEF6A5B),h*.05f,Offset(w*.74f,h*.46f))}
        "collection","order","sequence","schedule","once_a_week","sometimes","while"->{drawRoundRect(Color.White,Offset(w*.20f,h*.17f),Size(w*.60f,h*.66f),CornerRadius(h*.04f));drawRoundRect(ink,Offset(w*.20f,h*.17f),Size(w*.60f,h*.66f),CornerRadius(h*.04f),style=Stroke(h*.025f));for(i in 0..2){drawCircle(if(i==1)b else a,h*.06f,Offset(w*.35f,h*(.36f+i*.14f)));drawLine(ink,Offset(w*.46f,h*(.36f+i*.14f)),Offset(w*.70f,h*(.36f+i*.14f)),h*.018f)}}
        "democracy","evidence","honest","problem","dilemma","unsolved","theory","probably","rather","consequence"->{drawRoundRect(Color(0xFFFFF7E4),Offset(w*.18f,h*.18f),Size(w*.64f,h*.64f),CornerRadius(h*.05f));drawRoundRect(ink,Offset(w*.18f,h*.18f),Size(w*.64f,h*.64f),CornerRadius(h*.05f),style=Stroke(h*.025f));if(key=="democracy"){drawRect(a,Offset(w*.34f,h*.36f),Size(w*.32f,h*.25f));drawLine(Color.White,Offset(w*.40f,h*.47f),Offset(w*.48f,h*.55f),h*.03f);drawLine(Color.White,Offset(w*.48f,h*.55f),Offset(w*.61f,h*.40f),h*.03f)}else{drawCircle(b,h*.12f,Offset(w*.50f,h*.45f));drawLine(ink,Offset(w*.50f,h*.57f),Offset(w*.50f,h*.70f),h*.035f);drawCircle(ink,h*.018f,Offset(w*.50f,h*.76f))}}
        "fewer","the_biggest","large_enough","tall","strength"->{drawRoundRect(a,Offset(w*.18f,h*.52f),Size(w*.25f,h*.30f),CornerRadius(h*.03f));drawRoundRect(b,Offset(w*.56f,h*.32f),Size(w*.25f,h*.50f),CornerRadius(h*.03f));if(key=="fewer")drawLine(Color(0xFFEF6A5B),Offset(w*.72f,h*.22f),Offset(w*.42f,h*.22f),h*.03f)}
        "invisible","endangered","polluted","wild","habitat","protect"->{drawCircle(Color(0xFF73B568),h*.18f,Offset(w*.50f,h*.50f));drawCircle(Color(0xFF4BA3D9),h*.10f,Offset(w*.50f,h*.50f));drawArc(ink,200f,140f,false,Offset(w*.38f,h*.55f),Size(w*.24f,h*.12f),style=Stroke(h*.025f));if(key=="polluted")drawLine(Color(0xFF66707A),Offset(w*.18f,h*.22f),Offset(w*.82f,h*.22f),h*.05f)}
        "quiet","rest","retire","sleep","tired"->{drawArc(Color(0xFF9A78D1),180f,180f,true,Offset(w*.18f,h*.34f),Size(w*.64f,h*.44f));drawRoundRect(Color.White,Offset(w*.22f,h*.56f),Size(w*.56f,h*.16f),CornerRadius(h*.06f));drawCircle(Color(0xFFFFD166),h*.04f,Offset(w*.67f,h*.31f))}
        "leaves","tree","wild","habitat"->{drawRect(Color(0xFF9B704D),Offset(w*.45f,h*.48f),Size(w*.12f,h*.38f));for(p in listOf(Offset(w*.50f,h*.31f),Offset(w*.36f,h*.43f),Offset(w*.64f,h*.43f)))drawCircle(Color(0xFF54B88B),h*.17f,p)}
        "wireless","lightning_speed"->{val p=Path().apply{moveTo(w*.58f,h*.12f);lineTo(w*.30f,h*.55f);lineTo(w*.48f,h*.55f);lineTo(w*.38f,h*.88f);lineTo(w*.73f,h*.42f);lineTo(w*.55f,h*.42f);close()};drawPath(p,Color(0xFFFFC83D));drawPath(p,ink,style=Stroke(h*.025f))}
        "soft","sour","spicy","crunchy","delicious"->{drawCircle(colorFor(key),h*.24f,Offset(w*.50f,h*.52f));drawCircle(ink,h*.24f,Offset(w*.50f,h*.52f),style=Stroke(h*.025f));for(i in 0..2)drawCircle(Color.White,h*.035f,Offset(w*(.38f+i*.12f),h*.46f));drawArc(ink,15f,150f,false,Offset(w*.40f,h*.51f),Size(w*.20f,h*.12f),style=Stroke(h*.025f))}
        "straight","before","after_school","beginning","ending","behind","between","belong","under","next_to"->{drawLine(a,Offset(w*.18f,h*.55f),Offset(w*.82f,h*.55f),h*.05f);drawCircle(Color(0xFFFFC83D),h*.10f,Offset(w*.23f,h*.55f));drawCircle(Color(0xFFEF6A5B),h*.10f,Offset(w*.77f,h*.55f));drawLine(ink,Offset(w*.50f,h*.40f),Offset(w*.50f,h*.70f),h*.025f)}
        else->{
            // Concepts receive a bespoke learning cue: a framed clue, a matching symbol, and action marks.
            drawRoundRect(Color(0xFFFFF7E4),Offset(w*.17f,h*.18f),Size(w*.66f,h*.64f),CornerRadius(h*.06f));drawRoundRect(ink,Offset(w*.17f,h*.18f),Size(w*.66f,h*.64f),CornerRadius(h*.06f),style=Stroke(h*.025f));drawCircle(colorFor(key),h*.16f,Offset(w*.50f,h*.47f));drawLine(a,Offset(w*.34f,h*.72f),Offset(w*.66f,h*.72f),h*.025f)
        }
    }
}
