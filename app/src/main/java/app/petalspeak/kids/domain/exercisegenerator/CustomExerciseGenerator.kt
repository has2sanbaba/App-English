package app.petalspeak.kids.domain.exercisegenerator

import app.petalspeak.kids.data.model.Difficulty
import app.petalspeak.kids.data.model.Exercise
import app.petalspeak.kids.data.model.ExercisePair
import app.petalspeak.kids.data.model.ExerciseType
import app.petalspeak.kids.data.model.SourceTag
import app.petalspeak.kids.data.model.UnitContent
import app.petalspeak.kids.data.model.VocabularyItem
import kotlin.random.Random

/**
 * Rule-based, pedagogically grounded Custom Exercise Generator (Section 9.20).
 * Never generates nonsense sentences — every item is derived deterministically
 * from verified unit vocabulary, translations, and examples.
 */
object CustomExerciseGenerator {

    fun generateExtraDrill(
        unit: UnitContent,
        count: Int = 6,
        seed: Long = System.currentTimeMillis(),
    ): List<Exercise> {
        val vocab = unit.vocabulary
        if (vocab.size < 4) return unit.exercises.take(count)

        val rng = Random(seed)
        val shuffled = vocab.shuffled(rng)
        val generated = mutableListOf<Exercise>()

        shuffled.take(count).forEachIndexed { idx, target ->
            val distractors = vocab.filter { it.id != target.id }.shuffled(rng).take(3)
            val generatedEx = when (idx % 5) {
                0 -> buildMultipleChoice(unit.id, idx, target, distractors, rng)
                1 -> buildListeningQuiz(unit.id, idx, target, distractors, rng)
                2 -> buildTrueOrFalse(unit.id, idx, target, distractors.first(), rng)
                3 -> buildLetterOrdering(unit.id, idx, target, rng)
                else -> buildWordMatching(unit.id, idx, (listOf(target) + distractors).take(4))
            }
            generated.add(generatedEx)
        }

        return generated
    }

    fun generateReviewSession(
        dueVocab: List<VocabularyItem>,
        allVocab: List<VocabularyItem>,
        seed: Long = System.currentTimeMillis(),
    ): List<Exercise> {
        if (dueVocab.isEmpty() || allVocab.size < 4) return emptyList()
        val rng = Random(seed)
        return dueVocab.take(8).mapIndexed { idx, target ->
            val distractors = allVocab.filter { it.id != target.id }.shuffled(rng).take(3)
            when (idx % 3) {
                0 -> buildMultipleChoice(target.unitId, idx + 100, target, distractors, rng)
                1 -> buildListeningQuiz(target.unitId, idx + 100, target, distractors, rng)
                else -> buildLetterOrdering(target.unitId, idx + 100, target, rng)
            }
        }
    }

    private fun buildMultipleChoice(
        unitId: String,
        idx: Int,
        target: VocabularyItem,
        distractors: List<VocabularyItem>,
        rng: Random,
    ): Exercise {
        val options = (listOf(target.meaningFa) + distractors.map { it.meaningFa }).shuffled(rng)
        return Exercise(
            id = "${unitId}_gen_mc_$idx",
            unitId = unitId,
            type = ExerciseType.MULTIPLE_CHOICE,
            promptEn = "Choose the Persian meaning of \"${target.wordEn}\":",
            promptFa = "معنی فارسی واژه «${target.wordEn}» را انتخاب کن:",
            options = options,
            correctAnswer = target.meaningFa,
            explanationFa = "«${target.wordEn}» یعنی «${target.meaningFa}». مثال: ${target.exampleEn}",
            hintFa = "تلفظ تقریبی: ${target.pronunciationHintFa}",
            difficulty = Difficulty.EASY,
            audioAsset = target.audioAsset,
            audioTextEn = target.wordEn,
            answerAudioAsset = target.exampleAudioAsset,
            answerAudioTextEn = target.exampleEn,
            imageKey = target.imageKey,
            sourceTag = SourceTag.EXTRA_PRACTICE,
            targetVocabId = target.id,
        )
    }

    private fun buildListeningQuiz(
        unitId: String,
        idx: Int,
        target: VocabularyItem,
        distractors: List<VocabularyItem>,
        rng: Random,
    ): Exercise {
        val options = (listOf(target.wordEn) + distractors.map { it.wordEn }).shuffled(rng)
        return Exercise(
            id = "${unitId}_gen_listen_$idx",
            unitId = unitId,
            type = ExerciseType.LISTENING_QUIZ,
            promptEn = "Listen and tap the English word you hear.",
            promptFa = "گوش بده و کلمه انگلیسی که می‌شنوی انتخاب کن.",
            options = options,
            correctAnswer = target.wordEn,
            explanationFa = "تلفظ پخش‌شده مربوط به «${target.wordEn}» (${target.meaningFa}) بود.",
            hintFa = "معنی این کلمه «${target.meaningFa}» است.",
            difficulty = Difficulty.EASY,
            audioAsset = target.audioAsset,
            audioTextEn = target.wordEn,
            answerAudioAsset = target.exampleAudioAsset,
            answerAudioTextEn = target.exampleEn,
            imageKey = null,
            sourceTag = SourceTag.EXTRA_PRACTICE,
            targetVocabId = target.id,
        )
    }

    private fun buildTrueOrFalse(
        unitId: String,
        idx: Int,
        target: VocabularyItem,
        other: VocabularyItem,
        rng: Random,
    ): Exercise {
        val makeTrue = rng.nextBoolean()
        val shownFa = if (makeTrue) target.meaningFa else other.meaningFa
        val answer = if (makeTrue) "True" else "False"
        return Exercise(
            id = "${unitId}_gen_tf_$idx",
            unitId = unitId,
            type = ExerciseType.TRUE_OR_FALSE,
            promptEn = "True or False: \"${target.wordEn}\" means \"$shownFa\".",
            promptFa = "درست یا غلط: آیا «${target.wordEn}» یعنی «$shownFa»؟",
            options = listOf("True", "False"),
            correctAnswer = answer,
            explanationFa = "معنی دقیق «${target.wordEn}» برابر با «${target.meaningFa}» است.",
            hintFa = "به تصویر و تلفظ کلمه دقت کن.",
            difficulty = Difficulty.EASY,
            audioAsset = target.audioAsset,
            audioTextEn = target.wordEn,
            answerAudioAsset = target.exampleAudioAsset,
            answerAudioTextEn = target.exampleEn,
            imageKey = target.imageKey,
            sourceTag = SourceTag.EXTRA_PRACTICE,
            targetVocabId = target.id,
        )
    }

    private fun buildLetterOrdering(
        unitId: String,
        idx: Int,
        target: VocabularyItem,
        rng: Random,
    ): Exercise {
        val clean = target.wordEn.trim()
        return if (clean.all { it.isLetter() } && clean.length in 3..8) {
            val orig = clean.lowercase().map { it.toString() }
            var letters = orig.shuffled(rng)
            if (letters == orig) letters = orig.reversed()
            Exercise(
                id = "${unitId}_gen_order_$idx",
                unitId = unitId,
                type = ExerciseType.WORD_ORDERING,
                promptEn = "Arrange the letters to spell \"${target.meaningFa}\".",
                promptFa = "حروف را مرتب کن تا املای «${target.meaningFa}» ساخته شود.",
                options = letters,
                correctAnswer = clean.lowercase(),
                explanationFa = "املای درست «${target.wordEn}» است.",
                hintFa = "با حرف «${clean.first().uppercaseChar()}» شروع می‌شود.",
                difficulty = Difficulty.MEDIUM,
                audioAsset = null,
                audioTextEn = null,
                answerAudioAsset = target.audioAsset,
                answerAudioTextEn = target.wordEn,
                imageKey = target.imageKey,
                sourceTag = SourceTag.EXTRA_PRACTICE,
                targetVocabId = target.id,
            )
        } else {
            val words = target.exampleEn.split(" ").filter { it.isNotBlank() }
            var shuffledWords = words.shuffled(rng)
            if (shuffledWords == words && words.size > 1) shuffledWords = words.reversed()
            Exercise(
                id = "${unitId}_gen_sent_$idx",
                unitId = unitId,
                type = ExerciseType.SENTENCE_BUILDER,
                promptEn = "Build the sentence: \"${target.exampleFa}\"",
                promptFa = "جمله را بساز: «${target.exampleFa}»",
                options = shuffledWords,
                correctAnswer = target.exampleEn,
                explanationFa = "جمله کامل: ${target.exampleEn}",
                hintFa = "اولین کلمه «${words.firstOrNull().orEmpty()}» است.",
                difficulty = Difficulty.MEDIUM,
                audioAsset = null,
                audioTextEn = null,
                answerAudioAsset = target.exampleAudioAsset,
                answerAudioTextEn = target.exampleEn,
                imageKey = target.imageKey,
                sourceTag = SourceTag.EXTRA_PRACTICE,
                targetVocabId = target.id,
            )
        }
    }

    private fun buildWordMatching(
        unitId: String,
        idx: Int,
        items: List<VocabularyItem>,
    ): Exercise {
        return Exercise(
            id = "${unitId}_gen_match_$idx",
            unitId = unitId,
            type = ExerciseType.WORD_MATCHING,
            promptEn = "Match each English word to its Persian meaning.",
            promptFa = "هر کلمه انگلیسی را به معنی فارسی آن وصل کن.",
            options = items.map { it.wordEn },
            correctAnswer = items.joinToString("|") { "${it.wordEn}=${it.meaningFa}" },
            explanationFa = "آفرین! تمام واژگان را به‌درستی تطبیق دادی.",
            hintFa = "اگر شک داری، به تلفظ کلمه گوش بده.",
            difficulty = Difficulty.MEDIUM,
            pairs = items.map { ExercisePair(left = it.wordEn, right = it.meaningFa, imageKey = it.imageKey) },
            sourceTag = SourceTag.EXTRA_PRACTICE,
        )
    }
}
