package app.petalspeak.kids.ui.state

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.petalspeak.kids.core.audio.AndroidOfflineAudioEngine
import app.petalspeak.kids.core.audio.NoOpAudioEngine
import app.petalspeak.kids.core.audio.OfflineAudioEngine
import app.petalspeak.kids.data.content.AssetContentDataSource
import app.petalspeak.kids.data.content.ContentRepository
import app.petalspeak.kids.data.database.PetalSpeakDatabase
import app.petalspeak.kids.data.settings.AppSettingsRepository
import java.io.File
import java.util.UUID

class AppContainer(
    val contentRepository: ContentRepository,
    val database: PetalSpeakDatabase,
    val settingsRepository: AppSettingsRepository,
    val audioEngine: OfflineAudioEngine,
) {
    companion object {
        fun createProduction(context: Context): AppContainer {
            val appCtx = context.applicationContext
            return AppContainer(
                contentRepository = ContentRepository(AssetContentDataSource(appCtx)),
                database = PetalSpeakDatabase.getInstance(appCtx),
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
            return AppContainer(
                contentRepository = ContentRepository(AssetContentDataSource(appCtx)),
                database = PetalSpeakDatabase.createInMemory(appCtx),
                settingsRepository = AppSettingsRepository(testDataStore),
                audioEngine = NoOpAudioEngine(),
            )
        }
    }
}
