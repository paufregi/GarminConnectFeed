package paufregi.connectfeed.data.api.renpho.models

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class AuthTokenDtoTest {

    private val now = Instant.parse("2025-01-01T00:00:00Z")
    private val token = AuthTokenDto(
        userId = 123L,
        token = "test-token",
        issuedAt = now - 60.seconds,
        expiresAt = now,
    )

    @Test
    fun `Valid token`() {
        assertThat(token.isExpired(now - 1.seconds)).isFalse()
    }

    @Test
    fun `Expired token`() {
        assertThat(token.isExpired(now)).isTrue()
        assertThat(token.isExpired(now + 1.seconds)).isTrue()
    }
}
