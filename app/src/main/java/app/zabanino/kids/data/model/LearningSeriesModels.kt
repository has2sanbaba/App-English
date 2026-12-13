package app.zabanino.kids.data.model

import kotlinx.serialization.Serializable

/** Statuses describe what the repository has verified, not what a publisher promises. */
@Serializable
enum class LearningPackStatus {
    CURRENT_APP_PACK,
    NOT_IMPLEMENTED,
}

@Serializable
enum class LearningVerificationStatus {
    PENDING_VERIFICATION,
    VERIFIED,
    NEEDS_CORRECTION,
}

/** Extracts the currently loaded series and level for clear, consistent in-app context labels. */
fun learningPackDisplayName(referenceBook: String?): String? {
    val match = Regex("(?i)(New\\s+Big\\s+Fun|Big\\s+English)\\s+(\\d+)")
        .find(referenceBook.orEmpty()) ?: return null
    val series = if (match.groupValues[1].contains("Fun", ignoreCase = true)) "New Big Fun" else "Big English"
    return "$series ${match.groupValues[2]}"
}

@Serializable
data class LearningSeriesCatalog(
    val schemaVersion: Int,
    val series: List<LearningSeries>,
)

@Serializable
data class LearningSeries(
    val seriesId: String,
    val titleEn: String,
    val titleFa: String,
    val editionId: String,
    val editionTitle: String,
    val languageVariant: String,
    val metadataSource: String,
    val verificationStatus: LearningVerificationStatus,
    val levels: List<LearningBookLevel>,
)

@Serializable
data class LearningBookLevel(
    val levelId: String,
    val levelNumber: Int,
    val titleEn: String,
    val studentBookIsbn: String,
    val workbookIsbn: String,
    val components: List<LearningBookComponent>,
    val gseMinimum: Int? = null,
    val gseMaximum: Int? = null,
    val currentContentManifest: String? = null,
    val packStatus: LearningPackStatus,
    val pageMappingStatus: LearningVerificationStatus,
    val sourceVerificationStatus: LearningVerificationStatus,
    val rightsReviewStatus: LearningVerificationStatus,
)

@Serializable
data class LearningBookComponent(
    val componentId: String,
    val isbn: String,
    val verificationStatus: LearningVerificationStatus,
)

/** A page record is deliberately source-agnostic; unverified page numbers must remain null. */
@Serializable
data class PageLearningMapEntry(
    val levelId: String,
    val componentId: String,
    val pageNumber: Int? = null,
    val pageReference: String? = null,
    val unitId: String? = null,
    val lessonId: String? = null,
    val pageType: String? = null,
    val learningObjectiveIds: List<String> = emptyList(),
    val appActivityIds: List<String> = emptyList(),
    val imageAssetIds: List<String> = emptyList(),
    val audioAssetIds: List<String> = emptyList(),
    val verificationStatus: LearningVerificationStatus = LearningVerificationStatus.PENDING_VERIFICATION,
    val rightsReviewStatus: LearningVerificationStatus = LearningVerificationStatus.PENDING_VERIFICATION,
)
