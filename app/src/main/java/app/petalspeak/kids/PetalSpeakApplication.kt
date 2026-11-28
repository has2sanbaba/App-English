package app.petalspeak.kids

import android.app.Application
import app.petalspeak.kids.ui.state.AppContainer

class PetalSpeakApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer.createProduction(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        if (::container.isInitialized) {
            container.audioEngine.release()
        }
    }
}
