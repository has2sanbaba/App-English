package app.petalspeak.kids

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.petalspeak.kids.core.security.IntentValidator
import app.petalspeak.kids.ui.navigation.PetalSpeakAppRoot
import app.petalspeak.kids.ui.state.AppViewModel

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels {
        val app = application as PetalSpeakApplication
        AppViewModel.Factory(app.container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val deepLinkUnitId = if (IntentValidator.isSafeLaunchIntent(intent)) {
            IntentValidator.sanitizeUnitDeepLink(intent)
        } else {
            null
        }

        setContent {
            PetalSpeakAppRoot(
                viewModel = appViewModel,
                deepLinkUnitId = deepLinkUnitId,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (IntentValidator.isSafeLaunchIntent(intent)) {
            setIntent(intent)
        }
    }
}
