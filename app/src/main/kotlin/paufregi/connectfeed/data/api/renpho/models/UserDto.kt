package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id")
    val id: Long,
    @SerialName("accountName")
    val accountName: String? = null,
    @SerialName("token")
    val token: String? = null,
    @SerialName("avatar")
    val avatar: String? = null
)
