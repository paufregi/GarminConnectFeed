package paufregi.connectfeed.presentation.app.renpho

import paufregi.connectfeed.presentation.ui.models.Status

data class RenphoState(
    val status: Status? = null,
    val username: String = "",
    val password: String = "",
    val users: List<Long> = emptyList(),
    val user: Long? = null,
    val showPassword: Boolean = false,
)