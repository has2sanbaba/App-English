package app.zabanino.kids.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class SourceTag {
    CORE_CURRICULUM,
    EXTRA_PRACTICE,
}

@Serializable
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
}

@Serializable
enum class ExerciseType {
    MULTIPLE_CHOICE,
    PICTURE_MATCHING,
    WORD_MATCHING,
    FILL_IN_BLANKS,
    SENTENCE_BUILDER,
    WORD_ORDERING,
    SPELLING_PRACTICE,
    LISTENING_QUIZ,
    TRUE_OR_FALSE,
    ODD_ONE_OUT,
    MEMORY_CARDS,
    DRAG_AND_DROP,
    WORD_PUZZLE,
    DIALOGUE_COMPLETION,
    PICTURE_DESCRIPTION,
    INTERACTIVE_STORY,
    DICTATION,
    QUICK_QUIZ,
    CHALLENGE_MODE,
}

@Serializable
data class ContentManifest(
    val schemaVersion: Int = 3,
    val appBrand: String = "Zabanino",
    val appBrandFa: String = "زبانینو",
    val referenceBook: String = "",
    val unitFiles: List<String> = emptyList(),
    val checkpointFiles: List<String> = emptyList(),
    val startersFile: String = "starters.json",
    val cutoutsFile: String = "cutouts.json",
)

@Serializable
data class BilingualItem(
    val en: String,
    val fa: String,
    val audioAsset: String? = null,
)

@Serializable
data class VocabularyItem(
    val id: String,
    val unitId: String,
    val wordEn: String,
    val meaningFa: String,
    val pronunciationHintFa: String = "",
    val audioAsset: String? = null,
    val exampleAudioAsset: String? = null,
    val imageKey: String = "",
    val exampleEn: String = "",
    val exampleFa: String = "",
    val category: String = "",
    val sourceTag: SourceTag = SourceTag.CORE_CURRICULUM,
)

@Serializable
data class GrammarPattern(
    val id: String,
    val unitId: String,
    val titleEn: String,
    val titleFa: String,
    val explanationEn: String,
    val explanationFa: String,
    val pattern: String,
    val examples: List<BilingualItem> = emptyList(),
    val sourceTag: SourceTag = SourceTag.CORE_CURRICULUM,
)

@Serializable
data class DialogueLine(
    val speaker: String,
    val textEn: String,
    val textFa: String,
    val audioAsset: String? = null,
)

@Serializable
data class DialogueContent(
    val id: String,
    val unitId: String,
    val titleEn: String,
    val titleFa: String,
    val lines: List<DialogueLine> = emptyList(),
    val sourceTag: SourceTag = SourceTag.CORE_CURRICULUM,
)

@Serializable
data class PhonicsBlendWord(
    val parts: String,
    val word: String,
    val fa: String,
    val audioAsset: String? = null,
)

@Serializable
data class PhonicsSection(
    val sounds: String,
    val titleEn: String = "",
    val titleFa: String,
    val explanationEn: String = "",
    val explanationFa: String,
    val blendWords: List<PhonicsBlendWord> = emptyList(),
    val audioAsset: String? = null,
    /** Exact narration for the phonics overview clip; defaults to the generated blend-word list. */
    val audioTextEn: String = "",
)

@Serializable
data class ClilSection(
    val area: String,
    val titleEn: String,
    val titleFa: String,
    val summaryEn: String = "",
    val summaryFa: String,
    val keyWords: List<BilingualItem> = emptyList(),
    val projectPromptEn: String = "",
    val projectPromptFa: String = "",
)

@Serializable
data class CultureSection(
    val titleEn: String,
    val titleFa: String,
    val summaryEn: String = "",
    val summaryFa: String,
)

@Serializable
data class ValueSection(
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String = "",
    val descriptionFa: String,
    val practicePhraseEn: String,
    val practicePhraseFa: String,
    val audioAsset: String? = null,
)

@Serializable
data class StorySection(
    val titleEn: String,
    val titleFa: String,
    val panels: List<BilingualItem> = emptyList(),
    val audioAsset: String? = null,
    val sourceTag: SourceTag = SourceTag.EXTRA_PRACTICE,
)

@Serializable
data class LessonContent(
    val id: String,
    val unitId: String,
    val order: Int,
    val kind: String,
    val titleEn: String,
    val titleFa: String,
    val instructionEn: String = "",
    val instructionFa: String,
    val objectives: List<String> = emptyList(),
    val selfCheckEn: String = "",
    val selfCheckFa: String = "",
    val vocabularyIds: List<String> = emptyList(),
    val exerciseIds: List<String> = emptyList(),
    val sourceTag: SourceTag = SourceTag.CORE_CURRICULUM,
)

@Serializable
data class ExercisePair(
    val left: String,
    val right: String,
    val imageKey: String = "",
)

@Serializable
data class Exercise(
    val id: String,
    val unitId: String,
    val type: ExerciseType,
    val promptEn: String,
    val promptFa: String,
    val promptEnOnly: String? = null,
    val options: List<String> = emptyList(),
    val optionsEn: List<String> = emptyList(),
    val correctAnswer: String,
    val correctAnswerEn: String? = null,
    val explanationEn: String = "",
    val explanationFa: String,
    val hintEn: String? = null,
    val hintFa: String? = null,
    val difficulty: Difficulty = Difficulty.EASY,
    val audioAsset: String? = null,
    val audioTextEn: String? = null,
    val answerAudioAsset: String? = null,
    val answerAudioTextEn: String? = null,
    val imageKey: String? = null,
    val pairs: List<ExercisePair> = emptyList(),
    val sourceTag: SourceTag = SourceTag.CORE_CURRICULUM,
    val targetVocabId: String? = null,
)

@Serializable
enum class BookReferenceStatus {
    VERIFIED,
    PENDING_VERIFICATION,
}

@Serializable
data class BookAlignment(
    val studentBookPages: String = "",
    val studentBookPageStatus: BookReferenceStatus = BookReferenceStatus.PENDING_VERIFICATION,
    val workbookPages: String = "",
    val workbookPageStatus: BookReferenceStatus = BookReferenceStatus.PENDING_VERIFICATION,
    val alignedSections: List<BilingualItem> = emptyList(),
    val noteEn: String = "",
    val noteFa: String = "",
)

@Serializable
data class UnitContent(
    val id: String,
    val order: Int,
    val unitNumber: Int,
    val code: String,
    val titleEn: String,
    val titleFa: String,
    val subtitleEn: String = "",
    val subtitleFa: String,
    val themeColorHex: String = "#0891B2",
    val accentColorHex: String = "#22D3EE",
    val bookPagesRef: String = "",
    val objectives: List<BilingualItem> = emptyList(),
    val vocabulary: List<VocabularyItem> = emptyList(),
    val grammarPatterns: List<GrammarPattern> = emptyList(),
    val dialogues: List<DialogueContent> = emptyList(),
    val phonics: PhonicsSection,
    val clil: ClilSection,
    val culture: CultureSection,
    val values: ValueSection,
    val story: StorySection,
    val lessons: List<LessonContent> = emptyList(),
    val exercises: List<Exercise> = emptyList(),
    val gameIds: List<String> = emptyList(),
    val bookAlignment: BookAlignment = BookAlignment(),
)

@Serializable
data class CheckpointContent(
    val id: String,
    val checkpointNumber: Int,
    val titleEn: String,
    val titleFa: String,
    val coveredUnitIds: List<String> = emptyList(),
    val bookPagesRef: String = "",
    val canDoStatements: List<BilingualItem> = emptyList(),
    val exercises: List<Exercise> = emptyList(),
)

@Serializable
data class StartersPaper(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String = "",
    val descriptionFa: String,
    val maxShields: Int = 5,
    val exercises: List<Exercise> = emptyList(),
)

@Serializable
data class StartersSpeakingPrompt(
    val part: Int,
    val titleEn: String,
    val titleFa: String,
    val examinerPromptEn: String,
    val examinerPromptFa: String,
    val modelAnswerEn: String,
    val modelAnswerFa: String,
    val audioAsset: String? = null,
    val modelAnswerAudioAsset: String? = null,
)

@Serializable
data class StartersContent(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val disclaimerEn: String = "",
    val disclaimerFa: String,
    val papers: List<StartersPaper> = emptyList(),
    val speakingPrompts: List<StartersSpeakingPrompt> = emptyList(),
)

@Serializable
data class CutoutActivity(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val category: String,
    val unitRef: String,
    val pdfAsset: String,
    val descriptionEn: String = "",
    val descriptionFa: String,
    val cards: List<String> = emptyList(),
)

@Serializable
data class CutoutsCatalog(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String = "",
    val descriptionFa: String,
    val items: List<CutoutActivity> = emptyList(),
)

data class CurriculumBundle(
    val manifest: ContentManifest,
    val units: List<UnitContent>,
    val checkpoints: List<CheckpointContent>,
    val starters: StartersContent,
    val cutouts: CutoutsCatalog,
    val validationIssues: List<String> = emptyList(),
)

enum class EducationalGameType(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descEn: String,
    val descFa: String,
    val colorHex: Long,
) {
    WORD_QUEST(
        id = "word_quest",
        titleEn = "Word Quest",
        titleFa = "ماجراجویی واژگان",
        descEn = "Help Zino fly across the turquoise sky by picking the right English words!",
        descFa = "با انتخاب کلمه‌های درست انگلیسی به زینو کمک کن در آسمان فیروزه‌ای پرواز کند!",
        colorHex = 0xFF0891B2,
    ),
    MEMORY_MATCH(
        id = "memory_match",
        titleEn = "Memory Match",
        titleFa = "جفت‌یابی حافظه",
        descEn = "Flip cards to pair each English word with its matching picture!",
        descFa = "کارت‌ها را برگردان و هر کلمه انگلیسی را با معنی فارسی آن جفت کن.",
        colorHex = 0xFF7C3AED,
    ),
    PICTURE_DETECTIVE(
        id = "picture_detective",
        titleEn = "Picture Detective",
        titleFa = "کارآگاه تصویر",
        descEn = "Spot the requested objects hidden inside Zino's colorful discovery scene!",
        descFa = "در تصویر بزرگ و رنگی زینو، اشیا یا حیوانات خواسته‌شده را پیدا و لمس کن!",
        colorHex = 0xFF0D9488,
    ),
    LISTEN_AND_CATCH(
        id = "listen_and_catch",
        titleEn = "Listen & Catch",
        titleFa = "بشنو و بگیر",
        descEn = "Listen to the American English pronunciation and catch the matching picture!",
        descFa = "به تلفظ انگلیسی گوش بده و تصویر درست را شکار کن!",
        colorHex = 0xFFF59E0B,
    ),
    SENTENCE_BUILDER(
        id = "sentence_builder",
        titleEn = "Sentence Builder",
        titleFa = "جمله‌ساز",
        descEn = "Tap word tiles in order to build complete unit sentences.",
        descFa = "کارت‌های کلمه را به ترتیب بچین و جمله‌های کامل انگلیسی بساز.",
        colorHex = 0xFF16A34A,
    ),
    SPELLING_RACE(
        id = "spelling_race",
        titleEn = "Spelling Race",
        titleFa = "مسابقه املا",
        descEn = "Pick the right letters to spell each unit word — hints always ready!",
        descFa = "حروف درست را به ترتیب انتخاب کن تا املای کلمه کامل شود!",
        colorHex = 0xFFEA580C,
    ),
    VOCAB_BINGO(
        id = "vocab_bingo",
        titleEn = "Vocabulary Bingo",
        titleFa = "بینگو واژگان",
        descEn = "Listen to clues and complete a winning row on your 3×3 Bingo board!",
        descFa = "به راهنما و صدا گوش بده و یک ردیف کامل در جدول بینگو پر کن!",
        colorHex = 0xFFDB2777,
    ),
    MYSTERY_BOX(
        id = "mystery_box",
        titleEn = "Mystery Box",
        titleFa = "جعبه اسرارآمیز",
        descEn = "Open friendly clues step by step to guess what's hiding inside the box!",
        descFa = "مرحله‌به‌مرحله راهنماها را باز کن و کلمه پنهان داخل جعبه را حدس بزن!",
        colorHex = 0xFF4F46E5,
    ),
    DIALOGUE_THEATER(
        id = "dialogue_theater",
        titleEn = "Dialogue Theater",
        titleFa = "تئاتر مکالمه",
        descEn = "Step on stage, choose a character, and pick the best spoken reply!",
        descFa = "روی صحنه بیا، نقش یک شخصیت را بگیر و جمله درست مکالمه را بگو!",
        colorHex = 0xFF0284C7,
    ),
    UNIT_CHALLENGE(
        id = "unit_challenge",
        titleEn = "Unit Challenge",
        titleFa = "چالش نهایی واحد",
        descEn = "A joyful mix of listening, matching, spelling, and sentences to master the unit!",
        descFa = "ترکیبی از شنیداری، تطبیق، املا و جمله‌سازی برای قهرمانی در واحد!",
        colorHex = 0xFFD97706,
    ),
}
