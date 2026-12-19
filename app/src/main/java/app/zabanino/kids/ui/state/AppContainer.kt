package app.zabanino.kids.ui.state

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.zabanino.kids.core.audio.AndroidOfflineAudioEngine
import app.zabanino.kids.core.audio.NoOpAudioEngine
import app.zabanino.kids.core.audio.OfflineAudioEngine
import app.zabanino.kids.data.content.AssetContentDataSource
import app.zabanino.kids.data.content.ContentRepository
import app.zabanino.kids.data.content.LearningSeriesCatalogRepository
import app.zabanino.kids.data.database.ZabaninoDatabase
import app.zabanino.kids.data.settings.AppSettingsRepository
import java.io.File
import java.util.UUID

class AppContainer(
    val applicationContext: Context,
    val contentRepository: ContentRepository,
    val learningSeriesCatalogRepository: LearningSeriesCatalogRepository,
    val database: ZabaninoDatabase,
    val settingsRepository: AppSettingsRepository,
    val audioEngine: OfflineAudioEngine,
) {
    companion object {
        fun createProduction(context: Context): AppContainer {
            val appCtx = context.applicationContext
            val contentDataSource = AssetContentDataSource(appCtx)
            return AppContainer(
                applicationContext = appCtx,
                contentRepository = ContentRepository(contentDataSource),
                learningSeriesCatalogRepository = LearningSeriesCatalogRepository(contentDataSource),
                database = ZabaninoDatabase.getInstance(appCtx),
                settingsRepository = AppSettingsRepository(appCtx),
                audioEngine = AndroidOfflineAudioEngine(appCtx),
            )
        }

        fun createForTest(context: Context): AppContainer {
            val appCtx = context.applicationContext
            val testDataStore = PreferenceDataStoreFactory.create(
                produceFile = {
                    File(appCtx.cacheDir, "test_settings_${UUID.randomUUID()}.preferences_pb")
                },
            )
            val contentDataSource = AssetContentDataSource(appCtx)
            return AppContainer(
                applicationContext = appCtx,
                contentRepository = ContentRepository(contentDataSource),
                learningSeriesCatalogRepository = LearningSeriesCatalogRepository(contentDataSource),
                database = ZabaninoDatabase.createInMemory(appCtx),
                settingsRepository = AppSettingsRepository(testDataStore),
                audioEngine = NoOpAudioEngine(),
            )
        }
    }
}
