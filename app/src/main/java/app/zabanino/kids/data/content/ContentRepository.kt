package app.zabanino.kids.data.content

import android.content.Context
import android.util.Log
import app.zabanino.kids.data.model.CheckpointContent
import app.zabanino.kids.data.model.ContentManifest
import app.zabanino.kids.data.model.CurriculumBundle
import app.zabanino.kids.data.model.CutoutsCatalog
import app.zabanino.kids.data.model.StartersContent
import app.zabanino.kids.data.model.UnitContent
import app.zabanino.kids.data.model.VocabularyItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

interface ContentDataSource {
    fun readTextAsset(relativePath: String): String
}

class AssetContentDataSource(private val context: Context) : ContentDataSource {
    override fun readTextAsset(relativePath: String): String {
        return context.assets.open("content/$relativePath").bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}

class ContentRepository(
    private val dataSource: ContentDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val cachedBundles = mutableMapOf<String, CurriculumBundle>()

    suspend fun loadCurriculum(manifestPath: String = "manifest.json"): CurriculumBundle = withContext(ioDispatcher) {
        synchronized(cachedBundles) { cachedBundles[manifestPath] }?.let { return@withContext it }

        val issues = mutableListOf<String>()
        val manifest = parseSafe(manifestPath, ContentManifest(), issues) {
            json.decodeFromString<ContentManifest>(it)
        }

        val units = manifest.unitFiles.mapNotNull { file ->
            try {
                json.decodeFromString<UnitContent>(dataSource.readTextAsset(file))
            } catch (e: Exception) {
                issues.add("Failed to parse unit file '$file': ${e.message}")
                Log.w(TAG, "Malformed unit asset '$file'", e)
                null
            }
        }.sortedBy { it.order }

        val checkpoints = manifest.checkpointFiles.mapNotNull { file ->
            try {
                json.decodeFromString<CheckpointContent>(dataSource.readTextAsset(file))
            } catch (e: Exception) {
                issues.add("Failed to parse checkpoint file '$file': ${e.message}")
                Log.w(TAG, "Malformed checkpoint asset '$file'", e)
                null
            }
        }.sortedBy { it.checkpointNumber }

        val starters = parseSafe(
            manifest.startersFile,
            StartersContent(
                id = "starters_fallback",
                titleEn = "Pre A1 Starters",
                titleFa = "تمرین کمبریج استارترز",
                disclaimerFa = "",
            ),
            issues,
        ) { json.decodeFromString<StartersContent>(it) }

        val cutouts = parseSafe(
            manifest.cutoutsFile,
            CutoutsCatalog(
                id = "cutouts_fallback",
                titleEn = "Cutouts",
                titleFa = "برگه‌های چاپی",
                descriptionFa = "",
            ),
            issues,
        ) { json.decodeFromString<CutoutsCatalog>(it) }

        val rawBundle = CurriculumBundle(
            manifest = manifest,
            units = units,
            checkpoints = checkpoints,
            starters = starters,
            cutouts = cutouts,
            validationIssues = issues,
        )

        val report = ContentValidator.validate(rawBundle)
        val finalBundle = rawBundle.copy(validationIssues = issues + report.issues)
        synchronized(cachedBundles) { cachedBundles[manifestPath] = finalBundle }
        finalBundle
    }

    suspend fun getUnitById(unitId: String): UnitContent? =
        loadCurriculum().units.firstOrNull { it.id == unitId }

    suspend fun getAllVocabulary(): List<VocabularyItem> =
        loadCurriculum().units.flatMap { it.vocabulary }

    suspend fun getCheckpointById(checkpointId: String): CheckpointContent? =
        loadCurriculum().checkpoints.firstOrNull { it.id == checkpointId }

    private inline fun <T> parseSafe(
        file: String,
        fallback: T,
        issues: MutableList<String>,
        decoder: (String) -> T,
    ): T {
        return try {
            decoder(dataSource.readTextAsset(file))
        } catch (e: Exception) {
            issues.add("Recovered from malformed JSON '$file': ${e.message}")
            Log.w(TAG, "Recovered from malformed JSON '$file'", e)
            fallback
        }
    }

    companion object {
        private const val TAG = "ContentRepository"
    }
}
