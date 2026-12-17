package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import paufregi.connectfeed.data.api.renpho.serializers.InstantSerializer
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@Serializable
data class AuthTokenDto(
    @SerialName("userId")
    val userId: Long,
    @SerialName("token")
    val token: String,
    @SerialName("issAt")
    @Serializable(with = InstantSerializer::class)
    val issuedAt: Instant,
    @SerialName("expAt")
    @Serializable(with = InstantSerializer::class)
    val expiresAt: Instant,
) {
    fun isExpired(now: Instant = Clock.System.now()): Boolean =
        expiresAt <= now
}
