package paufregi.connectfeed.presentation.app.settings

sealed interface SettingsAction {
    data object RefreshUser : SettingsAction
    data object SignOut : SettingsAction
    data object StravaDisconnect : SettingsAction
    data object RenphoDisconnect : SettingsAction
    data object Update : SettingsAction
    data object Reset : SettingsAction
}
