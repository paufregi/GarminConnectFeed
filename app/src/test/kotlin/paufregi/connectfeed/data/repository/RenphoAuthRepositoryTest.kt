package paufregi.connectfeed.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.RenphoResponse
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.datastore.AuthStore
import paufregi.connectfeed.data.repository.converters.RenphoException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class RenphoAuthRepositoryTest {
    private val api = mockk<RenphoAuth>()
    private val store = mockk<AuthStore>()
    private val repo = AuthRepository(
        mockk(), mockk(), mockk(), store, { api }, "test-version", "test-platform",
    )
    private val expiry = Long.MAX_VALUE

    private fun login(user: UserDto = UserDto(123, "session")) {
        coEvery { api.login(any()) } returns Response.success(RenphoResponse(101, "OK", LoginResponseDto(user)))
    }

    private fun tokenTime(time: TokenTimeDto = TokenTimeDto(1000, expiry, 123)) {
        coEvery { api.getTokenTime("session", 123) } returns Response.success(RenphoResponse(101, "OK", time))
    }

    @Test
    fun `Login validates token expiry and saves the session without the password`() = runTest {
        val request = slot<LoginRequestDto>()
        login()
        tokenTime()
        coEvery { api.login(capture(request)) } returns Response.success(
            RenphoResponse(101, "OK", LoginResponseDto(UserDto(123, "session")))
        )
        coEvery { store.saveRenphoToken(any()) } returns Unit

        val result = repo.renphoLogin("test@example.com", "password", "NZ")

        val expected = AuthTokenDto("session", 123, expiry, 1000)
        assertThat(result.getOrThrow()).isEqualTo(expected)
        assertThat(request.captured.login.email).isEqualTo("test@example.com")
        assertThat(request.captured.login.password).isEqualTo("password")
        assertThat(request.captured.login.areaCode).isEqualTo("NZ")
        assertThat(request.captured.login.appRevision).isEqualTo("test-version")
        assertThat(request.captured.login.platform).isEqualTo("test-platform")
        coVerify(exactly = 1) { api.getTokenTime("session", 123) }
        coVerify(exactly = 1) { store.saveRenphoToken(expected) }
    }

    @Test
    fun `Login Renpho error remains a failure and does not overwrite stored auth`() = runTest {
        coEvery { api.login(any()) } returns Response.success(RenphoResponse(104, "Password error"))

        val error = repo.renphoLogin("test@example.com", "wrong").exceptionOrNull()

        assertThat(error).isInstanceOf(RenphoException::class.java)
        assertThat((error as RenphoException).code).isEqualTo(104)
        coVerify(exactly = 0) { store.saveRenphoToken(any()) }
        coVerify(exactly = 0) { api.getTokenTime(any(), any()) }
    }

    @Test
    fun `HTTP empty body and network failures are explicit Results`() = runTest {
        coEvery { api.login(any()) } returns Response.error(401, "Unauthorized".toResponseBody())
        assertThat(repo.renphoLogin("test@example.com", "password").exceptionOrNull())
            .isInstanceOf(HttpException::class.java)

        coEvery { api.login(any()) } returns Response.success(null)
        assertThat(repo.renphoLogin("test@example.com", "password").exceptionOrNull()?.message)
            .isEqualTo("Missing Renpho response body")

        coEvery { api.login(any()) } throws IOException("offline")
        assertThat(repo.renphoLogin("test@example.com", "password").exceptionOrNull()?.message)
            .isEqualTo("offline")
        coVerify(exactly = 0) { store.saveRenphoToken(any()) }
    }

    @Test
    fun `Invalid login details are never persisted or used for token lookup`() = runTest {
        for (user in listOf(UserDto(123), UserDto(123, ""), UserDto(0, "session"))) {
            login(user)
            assertThat(repo.renphoLogin("test@example.com", "password").isFailure).isTrue()
        }
        coVerify(exactly = 0) { api.getTokenTime(any(), any()) }
        coVerify(exactly = 0) { store.saveRenphoToken(any()) }
    }

    @Test
    fun `Invalid or failed token time never persists a session`() = runTest {
        login()
        for (time in listOf(
            TokenTimeDto(expiresAt = expiry, userId = 456),
            TokenTimeDto(userId = 123),
            TokenTimeDto(expiresAt = 1, userId = 123),
        )) {
            tokenTime(time)
            assertThat(repo.renphoLogin("test@example.com", "password").isFailure).isTrue()
        }
        coEvery { api.getTokenTime("session", 123) } returns Response.success(RenphoResponse(401, "Expired"))
        assertThat(repo.renphoLogin("test@example.com", "password").isFailure).isTrue()
        coVerify(exactly = 0) { store.saveRenphoToken(any()) }
    }

    @Test
    fun `Store failures are returned rather than claiming successful login`() = runTest {
        login()
        tokenTime()
        coEvery { store.saveRenphoToken(any()) } throws IOException("disk error")

        assertThat(repo.renphoLogin("test@example.com", "password").exceptionOrNull()?.message)
            .isEqualTo("disk error")
    }

    @Test
    fun `Get active token rejects missing expired and malformed sessions`() = runTest {
        for (token in listOf(null, AuthTokenDto("session", 123, 1),
            AuthTokenDto("", 123, expiry), AuthTokenDto("session", 0, expiry))) {
            every { store.renphoToken } returns flowOf(token)
            assertThat(repo.getActiveRenphoToken().isFailure).isTrue()
        }
        coVerify(exactly = 0) { api.login(any()) }
    }

    @Test
    fun `Get active token and token flow use the stored session`() = runTest {
        val token = AuthTokenDto("session", 123, expiry)
        every { store.renphoToken } returns flowOf(token)

        assertThat(repo.getActiveRenphoToken().getOrThrow()).isEqualTo(token)
        assertThat(repo.getRenphoToken().first()).isEqualTo(token)
    }

    @Test
    fun `Clear Renpho token affects only Renpho storage`() = runTest {
        coEvery { store.clearRenphoToken() } returns Unit

        repo.clearRenphoToken()

        coVerify(exactly = 1) { store.clearRenphoToken() }
        coVerify(exactly = 0) { store.clear() }
    }

    @Test
    fun `Cancellation is propagated rather than returned as failure`() = runTest {
        coEvery { api.login(any()) } throws CancellationException("cancelled")
        try {
            repo.renphoLogin("test@example.com", "password")
            throw AssertionError("Expected cancellation")
        } catch (error: CancellationException) {
            assertThat(error.message).isEqualTo("cancelled")
        }
        coVerify(exactly = 0) { store.saveRenphoToken(any()) }
    }

    @Test
    fun `Blank credentials fail before making network calls`() = runTest {
        assertThat(repo.renphoLogin("", "password").isFailure).isTrue()
        assertThat(repo.renphoLogin("test@example.com", "").isFailure).isTrue()
        assertThat(repo.renphoLogin("test@example.com", "password", "").isFailure).isTrue()
        coVerify(exactly = 0) { api.login(any()) }
    }

    @Test
    fun `Expiry uses milliseconds and treats the expiry instant as expired`() {
        val token = AuthTokenDto("session", 123, 1700000000000)
        assertThat(token.isExpired(1699999999999)).isFalse()
        assertThat(token.isExpired(1700000000000)).isTrue()
    }
}
