package paufregi.connectfeed.presentation.syncweight

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import paufregi.connectfeed.presentation.ui.components.ActivityFrame
import paufregi.connectfeed.presentation.ui.components.FailureMessage
import paufregi.connectfeed.presentation.ui.components.Loading
import paufregi.connectfeed.presentation.ui.components.OkBar
import paufregi.connectfeed.presentation.ui.components.SuccessMessage
import paufregi.connectfeed.presentation.ui.models.Status
import paufregi.connectfeed.presentation.ui.theme.Theme

@AndroidEntryPoint
@ExperimentalMaterial3Api
class SyncWeightActivity : ComponentActivity() {
    private val viewModel: SyncWeightViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val stream = intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            ?.let { runCatching { contentResolver.openInputStream(it) }.getOrNull() }
        viewModel.updateWeight(stream)

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val user by viewModel.user.collectAsStateWithLifecycle()
            Theme {
                ActivityFrame(
                    title = "Sync weight",
                    user = user,
                    loading = state is Status.Loading,
                    bottomBar = { OkBar({ finish() }) },
                ) { padding ->
                    when (val s = state) {
                        is Status.Success -> SuccessMessage(s.message ?: "", padding)
                        is Status.Failure -> FailureMessage("Sync failed!", s.reason, padding)
                        is Status.Loading -> Loading()
                    }
                }
            }
        }
    }
}
