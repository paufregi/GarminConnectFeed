package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable
import kotlin.time.Clock

@Serializable
data class AuthTokenDto(
    val token: String,
    val userId: Long,
    val expiresAt: Long,
) {
    fun isExpired(nowMillis: Long = Clock.System.now().toEpochMilliseconds()): Boolean =
        expiresAt <= nowMillis
}
