package app.zabanino.kids

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import app.zabanino.kids.core.adaptive.HeightSizeClass
import app.zabanino.kids.core.adaptive.WidthSizeClass
import app.zabanino.kids.core.adaptive.calculateAdaptiveLayoutInfo
import app.zabanino.kids.core.audio.SpeechPlaybackRate
import app.zabanino.kids.core.network.AppUpdateManager
import app.zabanino.kids.core.network.FeedbackAttachmentStorage
import app.zabanino.kids.core.network.StoredFeedbackAttachment
import app.zabanino.kids.core.network.PrivateFeedbackClient
import app.zabanino.kids.core.network.SemVer
import app.zabanino.kids.core.security.IntentValidator
import app.zabanino.kids.core.security.ParentGateCrypto
import app.zabanino.kids.data.content.AssetContentDataSource
import app.zabanino.kids.data.content.ContentDataSource
import app.zabanino.kids.data.content.ContentRepository
import app.zabanino.kids.data.content.LearningSeriesCatalogRepository
import app.zabanino.kids.data.model.LearningPackStatus
import app.zabanino.kids.data.model.LearningVerificationStatus
import app.zabanino.kids.data.database.FeedbackCategory
import app.zabanino.kids.data.database.FeedbackReportEntity
import app.zabanino.kids.data.model.BookReferenceStatus
import app.zabanino.kids.data.model.ExerciseType
import app.zabanino.kids.data.model.LearnerAgePolicy
import app.zabanino.kids.data.model.learningPackDisplayName
import app.zabanino.kids.ui.components.WordIllustrationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContentAndSecurityTest {

    private fun containsPersian(text: String?): Boolean =
        text?.any { it in '\u0600'..'\u06FF' } == true

    @Test
    fun activeLearningPackLabelClearlyDistinguishesBothSeriesAndLevels() {
        assertEquals("Big English 1", learningPackDisplayName("Big English 1 — Student Book — Second Edition"))
        assertEquals("Big English 4", learningPackDisplayName("Original companion material informed by Big English 4 Student Book contents"))
        assertEquals("New Big Fun 2", learningPackDisplayName("Original companion material informed by New Big Fun 2 Student Book contents"))
        assertNull(learningPackDisplayName("No verified book reference"))
        assertNull(learningPackDisplayName(null))
    }

    @Test
    fun learningSeriesCatalogKeepsSixLevelsDistinctAndOnlyEnablesPacksWithManifests() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repository = LearningSeriesCatalogRepository(AssetContentDataSource(context))
        val catalog = repository.load()
        val report = repository.validate(catalog)

        assertTrue("Catalog errors: ${report.errors}", report.isValid)
        assertEquals(2, catalog.series.size)
        val levels = catalog.series.first { it.seriesId == "bigenglish" }.levels.sortedBy { it.levelNumber }
        val bigFunLevels = catalog.series.first { it.seriesId == "newbigfun" }.levels.sortedBy { it.levelNumber }
        assertEquals((1..3).toList(), bigFunLevels.map { it.levelNumber })
        assertTrue(bigFunLevels.all { it.packStatus == LearningPackStatus.CURRENT_APP_PACK })
        assertEquals((1..3).map { "series/newbigfun-$it/manifest.json" }, bigFunLevels.map { it.currentContentManifest })
        assertEquals((1..6).toList(), levels.map { it.levelNumber })
        assertEquals(6, levels.map { it.levelId }.distinct().size)
        assertEquals(LearningPackStatus.CURRENT_APP_PACK, levels.first().packStatus)
        assertEquals("manifest.json", levels.first().currentContentManifest)
        assertTrue(levels.drop(1).all { it.packStatus == LearningPackStatus.CURRENT_APP_PACK })
        assertEquals("series/bigenglish-2/manifest.json", levels[1].currentContentManifest)
        assertEquals((3..6).map { "series/bigenglish-$it/manifest.json" }, levels.drop(2).map { it.currentContentManifest })
        assertTrue(levels.all { it.pageMappingStatus == LearningVerificationStatus.PENDING_VERIFICATION })
        assertTrue(levels.all { it.sourceVerificationStatus == LearningVerificationStatus.PENDING_VERIFICATION })
        assertTrue(levels.all { it.rightsReviewStatus == LearningVerificationStatus.PENDING_VERIFICATION })
        assertTrue("Known source-data anomalies must be visible as warnings.", report.warnings.isNotEmpty())
    }

    @Test
    fun bigEnglishLevelTwoPackLoadsAsNineOriginalValidatedUnits() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repository = ContentRepository(AssetContentDataSource(context))
        val bundle = repository.loadCurriculum("series/bigenglish-2/manifest.json")

        assertEquals(9, bundle.units.size)
        assertTrue(bundle.validationIssues.joinToString("\\n"), bundle.validationIssues.isEmpty())
        assertTrue(bundle.units.all { it.exercises.size == it.vocabulary.size + 2 && it.lessons.size == 3 })
        assertTrue(bundle.units.all { unit ->
            unit.lessons[0].exerciseIds.size == unit.vocabulary.size &&
                unit.lessons[1].exerciseIds.size == 2 &&
                unit.lessons[2].exerciseIds.size == unit.exercises.size
        })
        assertTrue(bundle.units.all { unit ->
            unit.vocabulary.all { it.sourceTag.name == "EXTRA_PRACTICE" } &&
                unit.exercises.all { it.sourceTag.name == "EXTRA_PRACTICE" }
        })
    }

    @Test
    fun everyBookLevelLoadsItsOwnNineUnitCourse() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val catalog = LearningSeriesCatalogRepository(AssetContentDataSource(context)).load()
        val content = ContentRepository(AssetContentDataSource(context))
        val levels = catalog.series.flatMap { it.levels }

        assertEquals(9, levels.size)
        levels.forEach { level ->
            val manifest = requireNotNull(level.currentContentManifest)
            val bundle = content.loadCurriculum(manifest)
            assertTrue("${level.levelId}: ${bundle.validationIssues}", bundle.validationIssues.isEmpty())
            assertTrue("${level.levelId} must show which companion sections are covered", bundle.units.all { it.bookAlignment.alignedSections.isNotEmpty() })
            assertTrue("${level.levelId} lessons need a child-friendly reflection prompt", bundle.units.all { unit -> unit.lessons.all { it.selfCheckEn.isNotBlank() && it.selfCheckFa.isNotBlank() } })
            assertTrue("${level.levelId} units need an original cross-curricular task", bundle.units.all { it.clil.projectPromptEn.isNotBlank() && it.clil.projectPromptFa.isNotBlank() })
            if (level.levelId == "bigenglish.ae.2e.level1") {
                assertEquals("pp. 4–15", bundle.units.first { it.unitNumber == 1 }.bookAlignment.studentBookPages)
                assertEquals("pp. a–d", bundle.units.first { it.unitNumber == 0 }.bookAlignment.studentBookPages)
            }
            if (level.levelId == "bigenglish.ae.2e.level2") {
                assertEquals("pp. 4–15", bundle.units.first().bookAlignment.studentBookPages)
                assertEquals(BookReferenceStatus.VERIFIED, bundle.units.first().bookAlignment.studentBookPageStatus)
            }
            if (level.levelId == "newbigfun.level1") {
                assertEquals("pp. 1–14", bundle.units.first().bookAlignment.studentBookPages)
                assertEquals("pp. 1–10", bundle.units.first().bookAlignment.workbookPages)
                assertEquals(BookReferenceStatus.VERIFIED, bundle.units.first().bookAlignment.workbookPageStatus)
            }
            if (level.levelId != "bigenglish.ae.2e.level1") {
                assertEquals("${level.levelId} must have nine units", 9, bundle.units.size)
                assertTrue(bundle.units.all { it.lessons.size == 3 })
                assertTrue("${level.levelId} must have multiple usable practice activities per unit", bundle.units.all { it.exercises.size >= 6 })
            }
        }
    }

    @Test
    fun seriesCatalogRejectsUnsafeOrMissingManifestForCurrentPack() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repository = LearningSeriesCatalogRepository(AssetContentDataSource(context))
        val catalog = repository.load()
        val series = catalog.series.first { it.seriesId == "bigenglish" }
        val currentLevel = series.levels.first { it.packStatus == LearningPackStatus.CURRENT_APP_PACK }

        val unsafe = catalog.copy(
            series = listOf(series.copy(levels = listOf(currentLevel.copy(currentContentManifest = "../manifest.json")))),
        )
        val unsafeReport = repository.validate(unsafe)
        assertFalse(unsafeReport.isValid)
        assertTrue(unsafeReport.errors.any { it.contains("Unsafe content manifest path") })

        val missing = catalog.copy(
            series = listOf(series.copy(levels = listOf(currentLevel.copy(currentContentManifest = "missing.json")))),
        )
        val missingReport = repository.validate(missing)
        assertFalse(missingReport.isValid)
        assertTrue(missingReport.errors.any { it.contains("is missing") })
    }

    @Test
    fun everyIllustrationKeyHasDedicatedNonMisleadingVisualCoverage() {
        val missing = WordIllustrationRegistry.allSupportedKeys.filterNot {
            WordIllustrationRegistry.hasDedicatedIllustration(it)
        }
        assertTrue("Missing dedicated illustration mappings: $missing", missing.isEmpty())
        assertEquals("sock", WordIllustrationRegistry.normalizeKey("socks"))
        assertNotEquals("boots", WordIllustrationRegistry.normalizeKey("socks"))
        assertTrue("Desk must use a purpose-drawn furniture illustration.", WordIllustrationRegistry.hasDedicatedIllustration("desk"))
        assertTrue("Table must use a purpose-drawn furniture illustration.", WordIllustrationRegistry.hasDedicatedIllustration("table"))
        assertEquals("water", WordIllustrationRegistry.normalizeKey("drink_water"))
        assertEquals("banana", WordIllustrationRegistry.normalizeKey("banana"))
        listOf("classroom", "brother", "sister", "banana", "water", "bread", "cheese", "learned", "feed_the_cat", "blocks", "calf", "jumping", "kicking", "hitting", "flying", "marker", "puppet", "toy_box", "throwing", "wet").forEach {
            assertTrue("$it must use a purpose-drawn semantic illustration.", WordIllustrationRegistry.hasDedicatedIllustration(it))
        }
        listOf("red", "blue", "yellow", "green", "orange_color", "purple", "pink", "brown", "black", "white").forEach {
            assertTrue("Color $it must have a visible color swatch.", WordIllustrationRegistry.hasDedicatedIllustration(it))
        }
    }

    @Test
    fun realAssetsBundle_loadsAll10Units_3Checkpoints_Starters_And3PrintablePdfs_withZeroIssues() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo = ContentRepository(AssetContentDataSource(context))
        val bundle = repo.loadCurriculum()

        assertTrue("Validation issues: ${bundle.validationIssues}", bundle.validationIssues.isEmpty())
        assertEquals(10, bundle.units.size)
        val countingSection = bundle.units.single { it.id == "unit_01" }.clil
        val countingWords = countingSection.keyWords.map { it.en }
        assertEquals(listOf("one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten"), countingWords)
        assertTrue(countingSection.summaryEn.contains("tap each card to hear"))
        assertTrue(countingSection.summaryFa.contains("تلفظش"))
        assertEquals("welcome", bundle.units.first().id)
        assertEquals("unit_09", bundle.units.last().id)
        assertEquals(3, bundle.checkpoints.size)
        assertTrue(bundle.starters.papers.isNotEmpty())
        assertEquals(3, bundle.cutouts.items.size)

        val totalVocab = bundle.units.sumOf { it.vocabulary.size }
        val totalExercises = bundle.units.sumOf { it.exercises.size } +
            bundle.checkpoints.sumOf { it.exercises.size } +
            bundle.starters.papers.sumOf { it.exercises.size }

        assertTrue("Expected >=140 vocab items, got $totalVocab", totalVocab >= 140)
        assertTrue("Expected >=240 exercises, got $totalExercises", totalExercises >= 240)

        // Verify all 3 printables for the default selected course really exist in assets/printables/
        bundle.cutouts.items.forEach { kit ->
            context.assets.open(kit.pdfAsset).use { stream ->
                val header = ByteArray(4)
                stream.read(header)
                assertEquals("%PDF", String(header))
            }
        }

        // Verify 100% custom illustration coverage across every imageKey (zero star fallbacks!)
        val missingIllustrations = mutableListOf<String>()
        bundle.units.forEach { unit ->
            unit.vocabulary.forEach { v ->
                assertFalse("Missing exampleAudioAsset on ${v.id}", v.exampleAudioAsset.isNullOrBlank())
                v.pronunciationHintFa.replace("\u200c", " ").split(Regex("\\s+")).forEach { syllable ->
                    if (syllable.any { it in '\u0600'..'\u06ff' }) {
                        assertTrue(
                            "Missing vowel marks in ${v.id} pronunciation '$syllable'",
                            syllable.any { it in '\u064b'..'\u065f' } || syllable == "آی",
                        )
                    }
                }
                if (!WordIllustrationRegistry.hasIllustration(v.imageKey)) {
                    missingIllustrations += "${unit.id}:${v.imageKey}"
                }
            }
            unit.clil.keyWords.forEach { kw ->
                if (!WordIllustrationRegistry.hasIllustration(kw.en)) {
                    missingIllustrations += "${unit.id}:clil:${kw.en}"
                }
            }
            unit.exercises.forEach { ex ->
                ex.imageKey?.takeIf { it.isNotBlank() }?.let { key ->
                    if (!WordIllustrationRegistry.hasIllustration(key)) {
                        missingIllustrations += "${ex.id}:$key"
                    }
                }
                if (ex.type !in setOf(ExerciseType.LISTENING_QUIZ, ExerciseType.DICTATION)) {
                    assertFalse(
                        "Pre-answer spoiler detected in ${ex.id}",
                        !ex.audioTextEn.isNullOrBlank() && ex.audioTextEn.equals(ex.correctAnswer, ignoreCase = true),
                    )
                }
            }
        }
        bundle.checkpoints.flatMap { it.exercises }.forEach { ex ->
            ex.imageKey?.takeIf { it.isNotBlank() }?.let { key ->
                if (!WordIllustrationRegistry.hasIllustration(key)) missingIllustrations += "${ex.id}:$key"
            }
        }
        bundle.starters.papers.flatMap { it.exercises }.forEach { ex ->
            ex.imageKey?.takeIf { it.isNotBlank() }?.let { key ->
                if (!WordIllustrationRegistry.hasIllustration(key)) missingIllustrations += "${ex.id}:$key"
            }
        }
        assertTrue("Missing dedicated illustrations: $missingIllustrations", missingIllustrations.isEmpty())
    }

    @Test
    fun v3EnglishModeContent_hasZeroPersianCharactersInAnyEnglishField() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val bundle = ContentRepository(AssetContentDataSource(context)).loadCurriculum()

        val leaks = mutableListOf<String>()
        bundle.units.forEach { unit ->
            if (containsPersian(unit.titleEn)) leaks += "${unit.id}.titleEn"
            if (containsPersian(unit.subtitleEn)) leaks += "${unit.id}.subtitleEn"
            if (containsPersian(unit.phonics.explanationEn)) leaks += "${unit.id}.phonics.explanationEn"
            if (containsPersian(unit.clil.titleEn)) leaks += "${unit.id}.clil.titleEn"
            if (containsPersian(unit.clil.summaryEn)) leaks += "${unit.id}.clil.summaryEn"
            if (containsPersian(unit.culture.summaryEn)) leaks += "${unit.id}.culture.summaryEn"
            if (containsPersian(unit.values.descriptionEn)) leaks += "${unit.id}.values.descriptionEn"
            unit.exercises.forEach { ex ->
                if (containsPersian(ex.promptEn)) leaks += "${ex.id}.promptEn"
                if (containsPersian(ex.promptEnOnly)) leaks += "${ex.id}.promptEnOnly"
                if (containsPersian(ex.hintEn)) leaks += "${ex.id}.hintEn"
                if (containsPersian(ex.explanationEn)) leaks += "${ex.id}.explanationEn"
                if (containsPersian(ex.correctAnswerEn)) leaks += "${ex.id}.correctAnswerEn"
                if (ex.optionsEn.any { containsPersian(it) }) leaks += "${ex.id}.optionsEn"
            }
        }
        bundle.checkpoints.flatMap { it.exercises }.forEach { ex ->
            if (containsPersian(ex.promptEnOnly ?: ex.promptEn)) leaks += "${ex.id}.promptEn"
            if (containsPersian(ex.explanationEn)) leaks += "${ex.id}.explanationEn"
            if (ex.optionsEn.any { containsPersian(it) }) leaks += "${ex.id}.optionsEn"
        }
        if (containsPersian(bundle.starters.disclaimerEn)) leaks += "starters.disclaimerEn"
        bundle.starters.papers.forEach { paper ->
            if (containsPersian(paper.descriptionEn)) leaks += "${paper.id}.descriptionEn"
            paper.exercises.forEach { ex ->
                if (containsPersian(ex.promptEnOnly ?: ex.promptEn)) leaks += "${ex.id}.promptEn"
                if (containsPersian(ex.explanationEn)) leaks += "${ex.id}.explanationEn"
                if (ex.optionsEn.any { containsPersian(it) }) leaks += "${ex.id}.optionsEn"
            }
        }
        bundle.cutouts.items.forEach { kit ->
            if (containsPersian(kit.descriptionEn)) leaks += "${kit.id}.descriptionEn"
        }

        assertTrue("Persian script leaked into English fields: $leaks", leaks.isEmpty())
    }

    @Test
    fun parentGateCrypto_verifiesSaltedPin_recoveryAnswer_andQuietHours() {
        val salt1 = ParentGateCrypto.generateSalt()
        val salt2 = ParentGateCrypto.generateSalt()
        assertNotEquals(salt1, salt2)

        val hash = ParentGateCrypto.hashPin("2486", salt1)
        assertTrue(ParentGateCrypto.verifyPin("2486", salt1, hash))
        assertTrue("Persian digits PIN must verify identically", ParentGateCrypto.verifyPin("۲۴۸۶", salt1, hash))
        assertTrue("Arabic-Indic digits PIN must verify identically", ParentGateCrypto.verifyPin("٢٤٨٦", salt1, hash))
        assertTrue("Whitespace-padded PIN must verify", ParentGateCrypto.verifyPin(" ۲۴۸۶ ", salt1, hash))
        assertFalse(ParentGateCrypto.verifyPin("0000", salt1, hash))
        assertFalse(ParentGateCrypto.verifyPin("248", salt1, hash))
        assertFalse(ParentGateCrypto.verifyPin("24ab", salt1, hash))
        assertFalse(ParentGateCrypto.verifyPin("2486", "", hash))

        val recoverySalt = ParentGateCrypto.generateSalt()
        val recoveryHash = ParentGateCrypto.hashRecoveryAnswer("  Volvo  XC90 ", recoverySalt)
        assertTrue(ParentGateCrypto.verifyRecoveryAnswer("volvo   xc90", recoverySalt, recoveryHash))
        assertFalse(ParentGateCrypto.verifyRecoveryAnswer("Tesla", recoverySalt, recoveryHash))
        assertFalse(ParentGateCrypto.verifyRecoveryAnswer(" ", recoverySalt, recoveryHash))

        // Overnight quiet hours 21:00 -> 07:00
        assertTrue(ParentGateCrypto.isWithinQuietHours(22, 21, 7))
        assertTrue(ParentGateCrypto.isWithinQuietHours(3, 21, 7))
        assertFalse(ParentGateCrypto.isWithinQuietHours(14, 21, 7))
        assertFalse(ParentGateCrypto.isWithinQuietHours(7, 21, 7))
    }

    @Test
    fun mergedManifest_doesNotRequestPackageInstallationPermission() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        @Suppress("DEPRECATION")
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val requestedPermissions = packageInfo.requestedPermissions.orEmpty().toSet()

        assertTrue("Manual release checks still require internet access", requestedPermissions.contains(android.Manifest.permission.INTERNET))
        assertFalse(
            "App must not request permission to install downloaded packages",
            requestedPermissions.contains("android.permission.REQUEST_INSTALL_PACKAGES"),
        )
    }

    @Test
    fun appUpdateManager_validatesSemVer_and_trustsOnlyExpectedGitHubPages() {
        assertTrue(SemVer.parse("v3.1.0")!! > SemVer.parse("3.0.0")!!)
        assertEquals(SemVer.parse("3.0.0"), SemVer.parse("v3.0.0"))
        assertTrue(SemVer.parse("v3.0.1")!! > SemVer.parse("3.0.0")!!)
        assertNull(SemVer.parse("invalid-tag"))
        assertNull(SemVer.parse("v3.0.0-rc1"))

        assertTrue(AppUpdateManager.isAllowedHttpsUrl("https://api.github.com/repos/has2sanbaba/App-English/releases/latest"))
        assertFalse(AppUpdateManager.isAllowedHttpsUrl("http://api.github.com/repos/has2sanbaba/App-English/releases/latest"))
        assertFalse(AppUpdateManager.isAllowedHttpsUrl("https://evil.example.com/repos/has2sanbaba/App-English/releases/latest"))
        assertFalse(AppUpdateManager.isAllowedHttpsUrl("https://api.github.com.evil.example/repos/has2sanbaba/App-English/releases/latest"))
        assertFalse(AppUpdateManager.isAllowedHttpsUrl("https://user@api.github.com/repos/has2sanbaba/App-English/releases/latest"))

        assertTrue(AppUpdateManager.isAllowedReleasePageUrl("https://github.com/has2sanbaba/App-English/releases/tag/v3.1.0"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("http://github.com/has2sanbaba/App-English/releases/tag/v3.1.0"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("https://github.com/another/repo/releases/tag/v3.1.0"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("https://github.com/has2sanbaba/App-English/releases/tag/v3.1.0/extra"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("https://github.com/has2sanbaba/App-English/releases/tag/not-a-version"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("https://github.com.evil.example/has2sanbaba/App-English/releases/tag/v3.1.0"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("https://github.com@evil.example/has2sanbaba/App-English/releases/tag/v3.1.0"))
        assertFalse(AppUpdateManager.isAllowedReleasePageUrl("https://github.com/has2sanbaba/App-English/releases/tag/v3.1.0?next=https://evil.example"))
    }

    @Test
    fun profileAgeBandAndSlowSpeechRatesStayConsistentAndDistinct() {
        assertEquals(8, LearnerAgePolicy.supportedAges.first)
        assertEquals(10, LearnerAgePolicy.supportedAges.last)
        assertEquals(8, LearnerAgePolicy.normalize(6))
        assertEquals(9, LearnerAgePolicy.normalize(9))
        assertEquals(10, LearnerAgePolicy.normalize(11))
        assertEquals(10, LearnerAgePolicy.normalize(12))
        assertEquals(1.0f, SpeechPlaybackRate.NORMAL, 0.0f)
        assertTrue("Slow playback must be meaningfully slower", SpeechPlaybackRate.SLOW < 0.8f)
        assertTrue(SpeechPlaybackRate.SLOW < SpeechPlaybackRate.NORMAL)
    }

    @Test
    fun privateFeedbackClient_formatsCleanReportWithoutChildPii() {
        assertFalse(PrivateFeedbackClient.isRelayConfigured(""))
        assertFalse(PrivateFeedbackClient.isRelayConfigured("http://insecure.example.com", "key"))
        assertFalse(PrivateFeedbackClient.isRelayConfigured("https://relay.zabanino.workers.dev", ""))
        assertTrue(PrivateFeedbackClient.isRelayConfigured("https://relay.zabanino.workers.dev", "configured-key"))

        val report = FeedbackReportEntity(
            id = 1L,
            category = FeedbackCategory.FEATURE_SUGGESTION.name,
            title = "More phonics games",
            description = "Please add a short vowel sorting game.",
            screenContext = "Unit 2",
            appVersion = "3.0.0 (3)",
            deviceSummary = "Android 14 (API 34)",
        )
        val summary = PrivateFeedbackClient.formatShareableSummary(report)
        assertTrue(summary.contains("Zabanino Private Feedback"))
        assertTrue(summary.contains("More phonics games"))
        assertTrue(summary.contains("Unit 2"))
    }

    @Test
    fun feedbackAttachmentMetadata_roundTripsForOfflineQueue() {
        val original = listOf(
            StoredFeedbackAttachment(
                filePath = "/private/app/files/feedback-attachments/report/screen.png",
                fileName = "screen.png",
                mimeType = "image/png",
                sizeBytes = 128,
            ),
        )
        assertEquals(original, FeedbackAttachmentStorage.decode(FeedbackAttachmentStorage.encode(original)))
        assertEquals(emptyList<StoredFeedbackAttachment>(), FeedbackAttachmentStorage.decode("[]"))
    }

    @Test
    fun contentRepository_recoversSafelyFromMalformedJson() = runTest {
        val corruptedSource = object : ContentDataSource {
            override fun readTextAsset(relativePath: String): String = "{ invalid_json !!"
        }
        val repo = ContentRepository(corruptedSource)
        val bundle = repo.loadCurriculum()

        assertTrue(bundle.validationIssues.isNotEmpty())
        assertTrue(bundle.units.isEmpty())
    }

    @Test
    fun intentValidator_blocksDangerousFlagsAndPathTraversal() {
        val maliciousUriGrant = Intent(Intent.ACTION_VIEW).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra("unit_id", "unit_01")
        }
        assertFalse(IntentValidator.isSafeLaunchIntent(maliciousUriGrant))
        assertNull(IntentValidator.sanitizeUnitDeepLink(maliciousUriGrant))

        val maliciousDeepLink = Intent(Intent.ACTION_VIEW).apply {
            putExtra("unit_id", "../../etc/passwd")
        }
        assertNull(IntentValidator.sanitizeUnitDeepLink(maliciousDeepLink))

        val validDeepLink = Intent(Intent.ACTION_VIEW).apply {
            putExtra("unit_id", "unit_05")
        }
        assertTrue(IntentValidator.isSafeLaunchIntent(validDeepLink))
        assertEquals("unit_05", IntentValidator.sanitizeUnitDeepLink(validDeepLink))
    }

    @Test
    fun adaptiveLayout_classifiesAllFiveWidthClassesAndThreeHeightClasses() {
        assertEquals(WidthSizeClass.COMPACT, calculateAdaptiveLayoutInfo(400.dp, 800.dp).widthClass)
        assertEquals(WidthSizeClass.MEDIUM, calculateAdaptiveLayoutInfo(610.dp, 1000.dp).widthClass)
        assertEquals(WidthSizeClass.EXPANDED, calculateAdaptiveLayoutInfo(900.dp, 1000.dp).widthClass)
        assertEquals(WidthSizeClass.LARGE, calculateAdaptiveLayoutInfo(1280.dp, 800.dp).widthClass)
        assertEquals(WidthSizeClass.EXTRA_LARGE, calculateAdaptiveLayoutInfo(1680.dp, 1000.dp).widthClass)

        assertEquals(HeightSizeClass.COMPACT, calculateAdaptiveLayoutInfo(900.dp, 400.dp).heightClass)
        assertEquals(HeightSizeClass.MEDIUM, calculateAdaptiveLayoutInfo(610.dp, 500.dp).heightClass)
        assertEquals(HeightSizeClass.EXPANDED, calculateAdaptiveLayoutInfo(900.dp, 1000.dp).heightClass)

        assertFalse(calculateAdaptiveLayoutInfo(400.dp, 800.dp).useNavigationRail)
        assertTrue(calculateAdaptiveLayoutInfo(610.dp, 500.dp).useNavigationRail)
    }

    @Test
    fun welcomePhonicsNarrationMatchesAlphabetAndPhoneCardsStayReadable() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val bundle = ContentRepository(AssetContentDataSource(context)).loadCurriculum()
        val welcome = bundle.units.first { it.id == "welcome" }

        assertEquals(
            "The English alphabet: A, B, C, D, E, F, G, H, I, J, K, L, M, N, O, P, Q, R, S, T, U, V, W, X, Y, Z.",
            welcome.phonics.audioTextEn,
        )
        assertTrue(welcome.phonics.titleEn.contains("A to Z"))
        bundle.units.filter { it.unitNumber > 0 }.forEach { unit ->
            val narration = unit.phonics.audioTextEn
            assertTrue("${unit.id} needs explicit phonics narration", narration.isNotBlank())
            unit.phonics.blendWords.forEach { word ->
                assertTrue("${unit.id} narration omits ${word.word}", narration.contains(word.word, ignoreCase = true))
            }
        }
        val eye = bundle.units.single { it.id == "unit_03" }.vocabulary.single { it.wordEn == "eye" }
        assertEquals("چشم", eye.meaningFa)
        assertEquals("آی", eye.pronunciationHintFa)
        assertEquals(1, calculateAdaptiveLayoutInfo(320.dp, 800.dp).cardGridColumns)
        assertEquals(2, calculateAdaptiveLayoutInfo(360.dp, 800.dp).cardGridColumns)
        assertEquals(2, calculateAdaptiveLayoutInfo(400.dp, 800.dp).cardGridColumns)
        assertEquals(2, calculateAdaptiveLayoutInfo(420.dp, 800.dp).cardGridColumns)
        assertEquals(1f, calculateAdaptiveLayoutInfo(360.dp, 800.dp).cardAspectRatio, 0f)
        assertEquals(1f, calculateAdaptiveLayoutInfo(610.dp, 800.dp).cardAspectRatio, 0f)
    }

    @Test
    fun parentalControls_enforceUnitPacing_quietHours_andDailyScreenTimeLimit() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val bundle = ContentRepository(AssetContentDataSource(ctx)).loadCurriculum()
        val today = java.time.LocalDate.now().toEpochDay()
        val nowMs = System.currentTimeMillis()

        val state = app.zabanino.kids.ui.state.AppUiState(
            isLoading = false,
            curriculum = bundle,
            settings = app.zabanino.kids.data.settings.AppSettings(
                maxUnlockedUnitOrder = 2,
                quietHoursEnabled = true,
                quietHoursStartHour = 21,
                quietHoursEndHour = 7,
                dailyTimeLimitMinutes = 15,
                todayUsageSeconds = 15 * 60,
                todayUsageDayEpoch = today,
            ),
        )

        // Unit pacing: only Welcome (0), Unit 1 (1), Unit 2 (2) unlocked
        assertEquals(listOf("welcome", "unit_01", "unit_02"), state.unlockedUnits.map { it.id })
        assertFalse(state.isUnitLocked("unit_02"))
        assertTrue(state.isUnitLocked("unit_03"))
        assertTrue(state.isUnitLocked("unit_09"))

        // Quiet hours
        assertTrue(state.isInQuietHours(currentHour = 22))
        assertTrue(state.isInQuietHours(currentHour = 6))
        assertFalse(state.isInQuietHours(currentHour = 15))

        // Daily screen-time limit
        assertTrue(state.isDailyTimeLimitReached(nowMs))
        val nextDayMs = java.time.LocalDate.now().plusDays(1)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        assertFalse("Limit resets cleanly on a new calendar day", state.isDailyTimeLimitReached(nextDayMs))
        val underLimit = state.copy(settings = state.settings.copy(todayUsageSeconds = 14 * 60))
        assertFalse(underLimit.isDailyTimeLimitReached(nowMs))
    }
}
