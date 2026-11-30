package app.zabanino.kids

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.zabanino.kids.core.security.IntentValidator
import app.zabanino.kids.ui.navigation.ZabaninoAppRoot
import app.zabanino.kids.ui.state.AppViewModel

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels {
        val app = application as ZabaninoApplication
        AppViewModel.Factory(app.container)
    }

    private var deepLinkUnitId by mutableStateOf<String?>(null)
    private var foregroundStartMs: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        deepLinkUnitId = IntentValidator.sanitizeUnitDeepLink(intent)

        setContent {
            ZabaninoAppRoot(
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
        foregroundStartMs = System.currentTimeMillis()
        (application as? ZabaninoApplication)?.container?.audioEngine?.onAppForegrounded()
    }

    override fun onPause() {
        if (foregroundStartMs > 0L) {
            val elapsedSeconds = ((System.currentTimeMillis() - foregroundStartMs) / 1000L).toInt()
            if (elapsedSeconds > 0) {
                appViewModel.recordUsageSeconds(elapsedSeconds)
            }
            foregroundStartMs = 0L
        }
        (application as? ZabaninoApplication)?.container?.audioEngine?.onAppBackgrounded()
        super.onPause()
    }
}
