package app.zabanino.kids.data.model

/** Supported learner ages used consistently by onboarding and every profile editor. */
object LearnerAgePolicy {
    val supportedAges: IntRange = 8..11

    fun normalize(age: Int): Int = age.coerceIn(supportedAges.first, supportedAges.last)
}
