package app.petalspeak.kids

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.petalspeak.kids.core.security.IntentValidator
import app.petalspeak.kids.ui.navigation.PetalSpeakAppRoot
import app.petalspeak.kids.ui.state.AppViewModel

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels {
        val app = application as PetalSpeakApplication
        AppViewModel.Factory(app.container)
    }

    private var deepLinkUnitId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        deepLinkUnitId = IntentValidator.sanitizeUnitDeepLink(intent)

        setContent {
            PetalSpeakAppRoot(
                viewModel = appViewModel,
                deepLinkUnitId = deepLinkUnitId,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkUnitId = IntentValidator.sanitizeUnitDeepLink(intent)
    }

    override fun onResume() {
        super.onResume()
        (application as? PetalSpeakApplication)?.container?.audioEngine?.onAppForegrounded()
    }

    override fun onPause() {
        (application as? PetalSpeakApplication)?.container?.audioEngine?.onAppBackgrounded()
        super.onPause()
    }
}
