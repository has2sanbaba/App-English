package app.zabanino.kids

import androidx.test.core.app.ApplicationProvider
import app.zabanino.kids.ui.state.AppContainer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LearningPackSelectionTest {
    @Test
    fun selectedSeriesPersistsAcrossSettingsReloadAndRejectsUnsafeManifestPaths() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val container = AppContainer.createForTest(context)
        try {
            val repository = container.settingsRepository
            val selected = "series/newbigfun-2/manifest.json"
            repository.setActiveLearningManifestPath(selected)
            assertEquals(selected, repository.settingsFlow.first().activeLearningManifestPath)

            repository.setActiveLearningManifestPath("../../outside/manifest.json")
            assertEquals(selected, repository.settingsFlow.first().activeLearningManifestPath)
        } finally {
            container.database.close()
        }
    }
}
