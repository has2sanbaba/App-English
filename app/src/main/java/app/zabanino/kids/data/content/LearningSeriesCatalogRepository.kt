package app.zabanino.kids.data.content

import app.zabanino.kids.data.model.LearningBookLevel
import app.zabanino.kids.data.model.LearningPackStatus
import app.zabanino.kids.data.model.LearningSeriesCatalog
import kotlinx.serialization.json.Json

/** Loads the series index separately from the legacy Level 1 curriculum manifest. */
class LearningSeriesCatalogRepository(
    private val dataSource: ContentDataSource,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    fun load(): LearningSeriesCatalog =
        json.decodeFromString<LearningSeriesCatalog>(dataSource.readTextAsset(CATALOG_FILE))

    fun validate(catalog: LearningSeriesCatalog): CatalogValidationReport {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        if (catalog.schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            errors += "Unsupported learning-series catalog schema ${catalog.schemaVersion}."
        }
        if (catalog.series.isEmpty()) errors += "Learning-series catalog has no series."

        val seriesIds = hashSetOf<String>()
        val levelIds = hashSetOf<String>()
        catalog.series.forEach { series ->
            if (series.seriesId.isBlank() || !seriesIds.add(series.seriesId)) {
                errors += "Blank or duplicate seriesId '${series.seriesId}'."
            }
            if (series.editionId.isBlank()) errors += "Missing editionId for '${series.seriesId}'."
            val numbers = mutableSetOf<Int>()
            series.levels.forEach { level ->
                validateLevel(series.seriesId, level, numbers, levelIds, errors, warnings)
            }
            if (numbers.isEmpty()) errors += "Series '${series.seriesId}' has no book levels."
        }
        return CatalogValidationReport(errors.distinct(), warnings.distinct())
    }

    private fun validateLevel(
        seriesId: String,
        level: LearningBookLevel,
        numbers: MutableSet<Int>,
        levelIds: MutableSet<String>,
        errors: MutableList<String>,
        warnings: MutableList<String>,
    ) {
        if (level.levelNumber <= 0 || !numbers.add(level.levelNumber)) {
            errors += "Invalid or duplicate level number ${level.levelNumber} in '$seriesId'."
        }
        if (level.levelId.isBlank() || !levelIds.add(level.levelId)) {
            errors += "Blank or duplicate levelId '${level.levelId}'."
        }
        if (level.titleEn.isBlank()) errors += "Missing English title for '${level.levelId}'."
        if (level.packStatus == LearningPackStatus.CURRENT_APP_PACK && level.currentContentManifest.isNullOrBlank()) {
            errors += "Current pack '${level.levelId}' has no content manifest path."
        }
        level.currentContentManifest?.let { manifestPath ->
            if (manifestPath.startsWith("/") || manifestPath.split('/').any { it.isBlank() || it == ".." || it == "." }) {
                errors += "Unsafe content manifest path '$manifestPath' for '${level.levelId}'."
            } else if (level.packStatus == LearningPackStatus.CURRENT_APP_PACK) {
                runCatching { dataSource.readTextAsset(manifestPath) }
                    .onFailure { errors += "Content manifest '$manifestPath' is missing for '${level.levelId}'." }
            }
        }
        if (level.packStatus == LearningPackStatus.NOT_IMPLEMENTED && level.currentContentManifest != null) {
            errors += "Unimplemented pack '${level.levelId}' must not point at another level's content."
        }
        if (level.gseMinimum != null && level.gseMaximum != null && level.gseMinimum > level.gseMaximum) {
            errors += "Invalid GSE range for '${level.levelId}'."
        }

        checkIsbn(level.studentBookIsbn, "${level.levelId}.studentBook", warnings)
        checkIsbn(level.workbookIsbn, "${level.levelId}.workbook", warnings)
        level.components.forEach { component ->
            if (component.componentId.isBlank()) errors += "Missing componentId in '${level.levelId}'."
            checkIsbn(component.isbn, "${level.levelId}.${component.componentId}", warnings)
        }
    }

    private fun checkIsbn(isbn: String, field: String, warnings: MutableList<String>) {
        val digits = isbn.filterNot(Char::isWhitespace)
        if (digits.length != 13 || digits.any { !it.isDigit() }) {
            warnings += "ISBN for $field is not a 13-digit value; verify against a primary source."
            return
        }
        val expectedCheckDigit = (10 - digits.take(12).mapIndexed { index, char ->
            char.digitToInt() * if (index % 2 == 0) 1 else 3
        }.sum() % 10) % 10
        if (digits.last().digitToInt() != expectedCheckDigit) {
            warnings += "ISBN for $field fails the ISBN-13 checksum and is pending correction."
        }
    }

    companion object {
        const val CATALOG_FILE = "series_catalog.json"
        const val SUPPORTED_SCHEMA_VERSION = 1
    }
}

data class CatalogValidationReport(
    val errors: List<String>,
    val warnings: List<String>,
) {
    val isValid: Boolean get() = errors.isEmpty()
}
