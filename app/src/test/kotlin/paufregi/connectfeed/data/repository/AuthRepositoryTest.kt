package paufregi.connectfeed.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import paufregi.connectfeed.authToken
import paufregi.connectfeed.data.api.garmin.GarminAuth
import paufregi.connectfeed.data.api.garmin.GarminSSO
import paufregi.connectfeed.data.api.garmin.models.CSRF
import paufregi.connectfeed.data.api.garmin.models.Ticket
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.api.strava.StravaAuth
import paufregi.connectfeed.data.datastore.AuthStore
import paufregi.connectfeed.stravaAuthToken
import retrofit2.Response
import kotlin.time.Instant

class AuthRepositoryTest {

    private lateinit var repo: AuthRepository
    private val garminSSO = mockk<GarminSSO>()
    private val garminAuth = mockk<GarminAuth>()
    private val stravaAuth = mockk<StravaAuth>()
    private val renphoAuth = mockk<RenphoAuth>()
    private val datastore = mockk<AuthStore>()

    @Before
    fun setup(){
        repo = AuthRepository(garminSSO, garminAuth, stravaAuth, renphoAuth, datastore)
    }

    @After
    fun tearDown(){
        confirmVerified(garminSSO, garminAuth, stravaAuth, renphoAuth, datastore)
        clearAllMocks()
    }

    @Test
    fun `Garmin login - all good`() = runTest {
        val csrf = CSRF("csrf")
        val ticket = Ticket("ST-0123456-XXXXXXXXXXXXXXXXXXXX-sso")

        coEvery { garminSSO.getCSRF() } returns Response.success(csrf)
        coEvery { garminSSO.login(any(), any(), any()) } returns Response.success(ticket)

        val res = repo.garminLogin("user@example.com", "password123")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(ticket)

        coVerify { garminSSO.getCSRF() }
        coVerify { garminSSO.login("user@example.com", "password123", csrf) }
    }

    @Test
    fun `Garmin login - failed to get CSRF`() = runTest {
        coEvery { garminSSO.getCSRF() } returns Response.error(
            500,
            "failed to get CSRF".toResponseBody("text/plain; charset=UTF-8".toMediaType())
        )

        val res = repo.garminLogin("user@example.com", "password123")

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).contains("failed to get CSRF")

        coVerify { garminSSO.getCSRF() }
    }

    @Test
    fun `Garmin login - failed to login`() = runTest {
        val csrf = CSRF("csrf")

        coEvery { garminSSO.getCSRF() } returns Response.success(csrf)
        coEvery { garminSSO.login(any(), any(), any()) } returns Response.error(
            401,
            "failed to login".toResponseBody("text/plain; charset=UTF-8".toMediaType())
        )

        val res = repo.garminLogin("user@example.com", "password123")

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).contains("failed to login")

        coVerify { garminSSO.getCSRF() }
        coVerify { garminSSO.login("user@example.com", "password123", csrf) }
    }

    @Test
    fun `Garmin exchange token - success`() = runTest {
        coEvery { garminAuth.exchange(any(), any(), any()) } returns Response.success(authToken)

        val res = repo.exchangeGarminToken(Ticket("ST-0123456-XXXXXXXXXXXXXXXXXXXX-sso"), "client-id")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(authToken)

        coVerify { garminAuth.exchange(any(), any(), any()) }
    }

    @Test
    fun `Garmin exchange token - failure`() = runTest {
        coEvery { garminAuth.exchange(any(), any(), any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val res = repo.exchangeGarminToken(Ticket("invalid-ticket"), "client-id")

        assertThat(res.isSuccess).isFalse()

        coVerify { garminAuth.exchange(any(), any(), any()) }
    }

    @Test
    fun `Garmin refresh token - success`() = runTest {
        coEvery { garminAuth.refresh(any(), any(), any()) } returns Response.success(authToken)

        val res = repo.refreshGarminToken(authToken.refreshToken, "client-id")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(authToken)

        coVerify { garminAuth.refresh(any(), any(), any()) }
    }

    @Test
    fun `Garmin refresh token - failure`() = runTest {
        coEvery { garminAuth.refresh(any(), any(), any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val res = repo.refreshGarminToken("invalid-refresh-token", "client-id")

        assertThat(res.isSuccess).isFalse()

        coVerify { garminAuth.refresh(any(), any(), any()) }
    }

    @Test
    fun `Get Garmin token`() = runTest {
        every { datastore.garminToken } returns flowOf(authToken)

        repo.getGarminToken().test {
            assertThat(awaitItem()).isEqualTo(authToken)
            cancelAndIgnoreRemainingEvents()
        }

        verify { datastore.garminToken }
    }

    @Test
    fun `Save Garmin token`() = runTest {
        coEvery { datastore.saveGarminToken(any()) } returns Unit

        repo.saveGarminToken(authToken)

        coVerify { datastore.saveGarminToken(authToken) }
    }

    @Test
    fun `Strava exchange token - success`() = runTest {
        coEvery { stravaAuth.exchange(any(), any(), any()) } returns Response.success(stravaAuthToken)

        val res = repo.exchangeStravaToken("client-id", "client-secret", "auth-code")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(stravaAuthToken)

        coVerify { stravaAuth.exchange("client-id", "client-secret", "auth-code") }
    }

    @Test
    fun `Strava exchange token - failure`() = runTest {
        coEvery { stravaAuth.exchange(any(), any(), any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val res = repo.exchangeStravaToken("client-id", "client-secret", "invalid-code")

        assertThat(res.isSuccess).isFalse()

        coVerify { stravaAuth.exchange("client-id", "client-secret", "invalid-code") }
    }

    @Test
    fun `Strava refresh token - success`() = runTest {
        coEvery { stravaAuth.refresh(any(), any(), any()) } returns Response.success(stravaAuthToken)

        val res = repo.refreshStravaToken("client-id", "client-secret", "refresh-token")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(stravaAuthToken)

        coVerify { stravaAuth.refresh("client-id", "client-secret", "refresh-token") }
    }

    @Test
    fun `Strava refresh token - failure`() = runTest {
        coEvery { stravaAuth.refresh(any(), any(), any()) } returns Response.error(400, "error".toResponseBody("text/plain; charset=UTF-8".toMediaType()))

        val res = repo.refreshStravaToken("client-id", "client-secret", "invalid-refresh-token")

        assertThat(res.isSuccess).isFalse()

        coVerify { stravaAuth.refresh("client-id", "client-secret", "invalid-refresh-token") }
    }

    @Test
    fun `Get Strava token`() = runTest {
        every { datastore.stravaToken } returns flowOf(stravaAuthToken)

        repo.getStravaToken().test {
            assertThat(awaitItem()).isEqualTo(stravaAuthToken)
            cancelAndIgnoreRemainingEvents()
        }

        verify { datastore.stravaToken }
    }

    @Test
    fun `Save Strava token`() = runTest {
        coEvery { datastore.saveStravaToken(any()) } returns Unit

        repo.saveStravaToken(stravaAuthToken)

        coVerify { datastore.saveStravaToken(stravaAuthToken) }
    }

    @Test
    fun `Clear Strava token`() = runTest {
        coEvery { datastore.clearStravaToken() } returns Unit

        repo.clearStravaToken()

        coVerify { datastore.clearStravaToken() }
    }

    @Test
    fun `Renpho login - success`() = runTest {
        val response = LoginResponseDto(
            user = UserDto(id = 1L, token = "renpho-token")
        )
        coEvery { renphoAuth.login(any()) } returns Response.success(response)

        val res = repo.renphoLogin("user@example.com", "password123")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(response.user)
        coVerify {
            renphoAuth.login(match {
                it.login.email == "user@example.com" &&
                    it.login.password == "password123"
            })
        }
    }

    @Test
    fun `Renpho login - failure`() = runTest {
        coEvery { renphoAuth.login(any()) } returns Response.error(
            401,
            "renpho login failed".toResponseBody("text/plain; charset=UTF-8".toMediaType())
        )

        val res = repo.renphoLogin("user@example.com", "wrong-password")

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).contains("renpho login failed")
        coVerify {
            renphoAuth.login(match {
                it.login.email == "user@example.com" &&
                    it.login.password == "wrong-password"
            })
        }
    }

    @Test
    fun `Renpho token time - success`() = runTest {
        val tokenTime = AuthTokenDto(
            userId = 101L,
            token = "renpho-token",
            issuedAt = Instant.parse("2025-01-03T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-03T02:00:00Z"),
        )
        coEvery { renphoAuth.getTokenTime(any(), any(), any()) } returns Response.success(tokenTime)

        val res = repo.getRenphoTimeToken(101L, "renpho-token")

        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo(tokenTime)
        coVerify { renphoAuth.getTokenTime(token = "renpho-token", userId = 101L) }
    }

    @Test
    fun `Renpho token time - failure`() = runTest {
        coEvery { renphoAuth.getTokenTime(any(), any(), any()) } returns Response.error(
            403,
            "invalid renpho token".toResponseBody("text/plain; charset=UTF-8".toMediaType())
        )

        val res = repo.getRenphoTimeToken(101L, "invalid-token")

        assertThat(res.isSuccess).isFalse()
        assertThat(res.exceptionOrNull()?.message).contains("invalid renpho token")
        coVerify { renphoAuth.getTokenTime(token = "invalid-token", userId = 101L) }
    }

    @Test
    fun `Get Renpho token`() = runTest {
        val tokenTime = AuthTokenDto(
            userId = 101L,
            token = "renpho-token",
            issuedAt = Instant.parse("2025-01-03T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-03T02:00:00Z"),
        )
        every { datastore.renphoToken } returns flowOf(tokenTime)

        repo.getRenphoToken().test {
            assertThat(awaitItem()).isEqualTo(tokenTime)
            cancelAndIgnoreRemainingEvents()
        }

        verify { datastore.renphoToken }
    }

    @Test
    fun `Get Renpho user`() = runTest {
        every { datastore.renphoUser } returns flowOf(101L)

        repo.getRenphoUser().test {
            assertThat(awaitItem()).isEqualTo(101L)
            cancelAndIgnoreRemainingEvents()
        }

        verify { datastore.renphoUser }
    }

    @Test
    fun `Save Renpho token`() = runTest {
        val tokenTime = AuthTokenDto(
            userId = 101L,
            token = "renpho-token",
            issuedAt = Instant.parse("2025-01-03T01:00:00Z"),
            expiresAt = Instant.parse("2025-01-03T02:00:00Z"),
        )
        coEvery { datastore.saveRenphoToken(any()) } returns Unit

        repo.saveRenphoToken(tokenTime)

        coVerify { datastore.saveRenphoToken(tokenTime) }
    }

    @Test
    fun `Save Renpho user`() = runTest {
        coEvery { datastore.saveRenphoUser(any()) } returns Unit

        repo.saveRenphoUser(101L)

        coVerify { datastore.saveRenphoUser(101L) }
    }

    @Test
    fun `Clear Renpho`() = runTest {
        coEvery { datastore.clearRenpho() } returns Unit

        repo.clearRenpho()

        coVerify { datastore.clearRenpho() }
    }

    @Test
    fun `Clear all auth data`() = runTest {
        coEvery { datastore.clear() } returns Unit

        repo.clear()

        coVerify { datastore.clear() }
    }
}