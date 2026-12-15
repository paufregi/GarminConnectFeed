package paufregi.connectfeed.presentation.app.renpho

import androidx.compose.ui.tooling.preview.PreviewParameterProvider

class RenphoStatePreview : PreviewParameterProvider<RenphoState> {
    override val values = sequenceOf(
        RenphoState(username = "user", password = "pass"),
        RenphoState(username = "user", password = "pass", showPassword = true),
        RenphoState(username = "", password = ""),
    )
}
