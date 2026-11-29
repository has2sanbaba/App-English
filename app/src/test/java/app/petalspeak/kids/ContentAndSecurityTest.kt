package app.petalspeak.kids

import android.content.Intent
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import app.petalspeak.kids.core.adaptive.HeightSizeClass
import app.petalspeak.kids.core.adaptive.WidthSizeClass
import app.petalspeak.kids.core.adaptive.calculateAdaptiveLayoutInfo
import app.petalspeak.kids.core.security.IntentValidator
import app.petalspeak.kids.data.content.AssetContentDataSource
import app.petalspeak.kids.data.content.ContentDataSource
import app.petalspeak.kids.data.content.ContentRepository
import app.petalspeak.kids.data.model.ExerciseType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContentAndSecurityTest {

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

        // Verify v2 seamless looping BGM really exists inside assets/audio/
        context.assets.open("audio/bgm_joyful_loop.ogg").use { stream ->
            val header = ByteArray(4)
            stream.read(header)
            assertEquals("OggS", String(header))
        }

        // Verify v2 audio coverage & zero pre-answer audio spoilers
        bundle.units.forEach { unit ->
            unit.vocabulary.forEach { v ->
                assertFalse("Missing exampleAudioAsset on ${v.id}", v.exampleAudioAsset.isNullOrBlank())
            }
            unit.exercises.forEach { ex ->
                if (ex.type !in setOf(ExerciseType.LISTENING_QUIZ, ExerciseType.DICTATION)) {
                    assertFalse(
                        "Pre-answer spoiler detected in ${ex.id}",
                        !ex.audioTextEn.isNullOrBlank() && ex.audioTextEn.equals(ex.correctAnswer, ignoreCase = true),
                    )
                }
            }
        }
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
