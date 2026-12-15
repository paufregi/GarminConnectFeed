package paufregi.connectfeed.presentation.app.renpho


sealed interface RenphoAction {
    data class SetUsername(val username: String) : RenphoAction
    data class SetPassword(val password: String) : RenphoAction
    data class ShowPassword(val showPassword: Boolean) : RenphoAction
    data object SignIn : RenphoAction
    data object Reset : RenphoAction
}
