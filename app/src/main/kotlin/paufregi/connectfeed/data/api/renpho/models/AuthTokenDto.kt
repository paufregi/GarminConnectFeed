package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable

@Serializable
data class AuthTokenDto(
    val token: String,
    val userId: Long,
    val expiresAt: Long,
    val issuedAt: Long? = null,
) {
    // Renpho token times are Unix milliseconds, not seconds.
    fun isExpired(now: Long = System.currentTimeMillis()): Boolean = now >= expiresAt
}
