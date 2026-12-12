package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import paufregi.connectfeed.data.api.renpho.serializers.InstantSerializer
import kotlin.time.Instant

@Serializable
data class TokenTimeDto(
    @SerialName("userId")
    val userId: Long? = null,
    @SerialName("token")
    val token: String? = null,
    @SerialName("issAt")
    @Serializable(with = InstantSerializer::class)
    val issuedAt: Instant? = null,
    @SerialName("expAt")
    @Serializable(with = InstantSerializer::class)
    val expiresAt: Instant? = null,
)
