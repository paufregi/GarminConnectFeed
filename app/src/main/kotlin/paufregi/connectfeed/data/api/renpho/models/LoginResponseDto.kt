package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    @SerialName("login")
    val login: LoginUserDto? = null,
) {
    @Serializable
    data class LoginUserDto(
        @SerialName("id")
        val id: Long,
        @SerialName("token")
        val token: String,
    )
}

