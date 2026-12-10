package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenTimeDto(
    @SerialName("issAt") val issuedAt: Long? = null,
    @SerialName("expAt") val expiresAt: Long? = null,
    val userId: Long? = null,
    val token: String? = null,
)
