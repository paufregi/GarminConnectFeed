package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val login: UserDto,
)

@Serializable
data class UserDto(
    val id: Long,
    val token: String? = null,
    val accountName: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
)
