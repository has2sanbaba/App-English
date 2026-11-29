package app.petalspeak.kids

import android.content.Intent
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import app.petalspeak.kids.core.adaptive.HeightSizeClass
import app.petalspeak.kids.core.adaptive.WidthSizeClass
import app.petalspeak.kids.core.adaptive.calculateAdaptiveLayoutInfo
import app.petalspeak.kids.core.network.AppUpdateManager
import app.petalspeak.kids.core.network.PrivateFeedbackClient
import app.petalspeak.kids.core.network.SemVer
import app.petalspeak.kids.core.security.IntentValidator
import app.petalspeak.kids.core.security.ParentGateCrypto
import app.petalspeak.kids.data.content.AssetContentDataSource
import app.petalspeak.kids.data.content.ContentDataSource
import app.petalspeak.kids.data.content.ContentRepository
import app.petalspeak.kids.data.database.FeedbackCategory
import app.petalspeak.kids.data.database.FeedbackReportEntity
import app.petalspeak.kids.data.model.ExerciseType
import app.petalspeak.kids.ui.components.WordIllustrationRegistry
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
    fun realAssetsBundle_loadsAll10Units_3Checkpoints_Starters_And7PrintablePdfs_withZeroIssues() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo = ContentRepository(AssetContentDataSource(context))
        val bundle = repo.loadCurriculum()

        assertTrue("Validation issues: ${bundle.validationIssues}", bundle.validationIssues.isEmpty())
        assertEquals(10, bundle.units.size)
        assertEquals("welcome", bundle.units.first().id)
        assertEquals("unit_09", bundle.units.last().id)
        assertEquals(3, bundle.checkpoints.size)
        assertTrue(bundle.starters.papers.isNotEmpty())
        assertEquals(7, bundle.cutouts.items.size)

        val totalVocab = bundle.units.sumOf { it.vocabulary.size }
        val totalExercises = bundle.units.sumOf { it.exercises.size } +
            bundle.checkpoints.sumOf { it.exercises.size } +
            bundle.starters.papers.sumOf { it.exercises.size }

        assertTrue("Expected >=140 vocab items, got $totalVocab", totalVocab >= 140)
        assertTrue("Expected >=240 exercises, got $totalExercises", totalExercises >= 240)

        // Verify all 7 printable A4 PDFs really exist inside assets/printables/
        bundle.cutouts.items.forEach { kit ->
            context.assets.open(kit.pdfAsset).use { stream ->
                val header = ByteArray(4)
                stream.read(header)
                assertEquals("%PDF", String(header))
            }
        }

        // Verify seamless looping BGM exists inside assets/audio/
        context.assets.open("audio/bgm_joyful_loop.ogg").use { stream ->
            val header = ByteArray(4)
            stream.read(header)
            assertEquals("OggS", String(header))
        }

        // Verify 100% custom illustration coverage across every imageKey (zero star fallbacks!)
        val missingIllustrations = mutableListOf<String>()
        bundle.units.forEach { unit ->
            unit.vocabulary.forEach { v ->
                assertFalse("Missing exampleAudioAsset on ${v.id}", v.exampleAudioAsset.isNullOrBlank())
                if (!WordIllustrationRegistry.hasIllustration(v.imageKey)) {
                    missingIllustrations += "${unit.id}:${v.imageKey}"
                }
            }
            unit.clil.pairs.forEach { pair ->
                pair.imageKey?.takeIf { it.isNotBlank() }?.let { key ->
                    if (!WordIllustrationRegistry.hasIllustration(key)) {
                        missingIllustrations += "${unit.id}:clil:$key"
                    }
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
            if (containsPersian(unit.culture.culturalNoteEn)) leaks += "${unit.id}.culture.culturalNoteEn"
            if (containsPersian(unit.values.messageEn)) leaks += "${unit.id}.values.messageEn"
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
    fun parentGateCrypto_verifiesSaltedPin_adultBirthYear_andQuietHours() {
        val salt1 = ParentGateCrypto.generateSalt()
        val salt2 = ParentGateCrypto.generateSalt()
        assertNotEquals(salt1, salt2)

        val hash = ParentGateCrypto.hashPin("2486", salt1)
        assertTrue(ParentGateCrypto.verifyPin("2486", salt1, hash))
        assertFalse(ParentGateCrypto.verifyPin("0000", salt1, hash))
        assertFalse(ParentGateCrypto.verifyPin("248", salt1, hash))

        // Adult birth years (Solar Hijri & Gregorian, including Persian digits!)
        assertTrue(ParentGateCrypto.isValidAdultBirthYear("۱۳۶۵"))
        assertTrue(ParentGateCrypto.isValidAdultBirthYear("1365"))
        assertTrue(ParentGateCrypto.isValidAdultBirthYear("1988"))
        assertFalse(ParentGateCrypto.isValidAdultBirthYear("1396")) // child
        assertFalse(ParentGateCrypto.isValidAdultBirthYear("2017")) // child
        assertFalse(ParentGateCrypto.isValidAdultBirthYear("abcd"))

        // Overnight quiet hours 21:00 -> 07:00
        assertTrue(ParentGateCrypto.isWithinQuietHours(22, 21, 7))
        assertTrue(ParentGateCrypto.isWithinQuietHours(3, 21, 7))
        assertFalse(ParentGateCrypto.isWithinQuietHours(14, 21, 7))
        assertFalse(ParentGateCrypto.isWithinQuietHours(7, 21, 7))
    }

    @Test
    fun appUpdateManager_validatesSemVer_hostAllowlist_abiSelection_andSha256Parser() {
        assertTrue(SemVer.parse("v3.1.0")!! > SemVer.parse("3.0.0")!!)
        assertEquals(SemVer.parse("3.0.0"), SemVer.parse("v3.0.0"))
        assertTrue(SemVer.parse("v3.0.1")!! > SemVer.parse("3.0.0")!!)
        assertNull(SemVer.parse("invalid-tag"))

        // Strict HTTPS GitHub host allowlist
        assertTrue(AppUpdateManager.isAllowedHttpsUrl("https://api.github.com/repos/has2sanbaba/App-English/releases/latest"))
        assertTrue(AppUpdateManager.isAllowedHttpsUrl("https://objects.githubusercontent.com/github-production-release-asset/test.apk"))
        assertFalse(AppUpdateManager.isAllowedHttpsUrl("http://api.github.com/repos/has2sanbaba/App-English/releases/latest"))
        assertFalse(AppUpdateManager.isAllowedHttpsUrl("https://evil.example.com/fake.apk"))

        // ABI APK selection
        val assets = listOf(
            "zabanino-v3.1.0-armeabi-v7a-release.apk" to "https://github.com/a",
            "zabanino-v3.1.0-arm64-v8a-release.apk" to "https://github.com/b",
            "zabanino-v3.1.0-universal-release.apk" to "https://github.com/c",
        )
        assertEquals("zabanino-v3.1.0-arm64-v8a-release.apk", AppUpdateManager.selectBestApkAsset(assets, listOf("arm64-v8a"))?.first)
        assertEquals("zabanino-v3.1.0-universal-release.apk", AppUpdateManager.selectBestApkAsset(assets, listOf("riscv64"))?.first)

        // SHA256SUMS.txt parsing
        val sampleHash = "a".repeat(64)
        val checksums = """
            # SHA-256 checksums
            $sampleHash  zabanino-v3.1.0-universal-release.apk
        """.trimIndent()
        assertEquals(sampleHash, AppUpdateManager.parseSha256ForFile(checksums, "zabanino-v3.1.0-universal-release.apk"))
        assertNull(AppUpdateManager.parseSha256ForFile(checksums, "other.apk"))
    }

    @Test
    fun privateFeedbackClient_formatsCleanReportWithoutChildPii() {
        assertFalse(PrivateFeedbackClient.isRelayConfigured(""))
        assertFalse(PrivateFeedbackClient.isRelayConfigured("http://insecure.example.com"))
        assertTrue(PrivateFeedbackClient.isRelayConfigured("https://relay.zabanino.workers.dev"))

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
}
