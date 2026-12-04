package paufregi.connectfeed.presentation.strava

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
class StravaActivity : ComponentActivity() {
    private val viewModel: StravaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel.authorize(
            code = intent.data?.getQueryParameter("code"),
            error = intent.data?.getQueryParameter("error"),
        )

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val user by viewModel.user.collectAsStateWithLifecycle()
            Theme {
                ActivityFrame(
                    title = "Connect Strava",
                    user = user,
                    loading = state is Status.Loading,
                    bottomBar = { OkBar({ finish() }) },
                ) { padding ->
                    when (val s = state) {
                        is Status.Success -> SuccessMessage("Strava linked!", padding)
                        is Status.Failure -> FailureMessage("Link failed!", s.reason, padding)
                        is Status.Loading -> Loading()
                    }
                }
            }
        }
    }
}
