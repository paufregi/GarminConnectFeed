package paufregi.connectfeed.data.api.renpho.interceptors

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.RenphoAuth
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto
import paufregi.connectfeed.data.repository.AuthRepository
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class AuthInterceptorTest {
    private lateinit var auth: AuthInterceptor
    private lateinit var api: TestApi

    private val authRepo = mockk<AuthRepository>()
    private val renphoAuth = mockk<RenphoAuth>()
    private val appVersion = "6.6.0-GarminSync"
    private val platform = "android-GarminSync"

    @JvmField @Rule val server = MockServer()

    interface TestApi {
        @POST("/test")
        suspend fun test(@Body request: EmptyRequestDto = EmptyRequestDto): Response<Unit>
    }

    @Before
    fun setup() {
        auth = AuthInterceptor(authRepo, renphoAuth, appVersion, platform)
        server.enqueue(200)
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .client(OkHttpClient.Builder().addInterceptor(auth).build())
            .build()
            .create(TestApi::class.java)
    }

    @After
    fun tearDown() {
        confirmVerified(authRepo, renphoAuth)
        clearAllMocks()
    }

    @Test
    fun `Success - valid token`() = runTest {
        val token = AuthTokenDto(
            token = "token-value",
            userId = 123L,
            expiresAt = (Clock.System.now() + 1.days).toEpochMilliseconds(),
        )
        every { authRepo.getRenphoToken() } returns flowOf(token)

        api.test()

        val req = server.takeRequest()
        assertThat(req.headers["token"]).isEqualTo("token-value")
        assertThat(req.headers["userId"]).isEqualTo("123")
        assertThat(req.headers["appVersion"]).isEqualTo(appVersion)
        assertThat(req.headers["platform"]).isEqualTo(platform)

        verify { authRepo.getRenphoToken() }
    }

    @Test
    fun `Success - refresh expired token`() = runTest {
        val tokenFlow = MutableStateFlow<AuthTokenDto?>(
            AuthTokenDto(
                token = "expired-token",
                userId = 123L,
                expiresAt = (Clock.System.now() - 1.days).toEpochMilliseconds(),
            )
        )
        val refreshed = AuthTokenDto(
            token = "new-token",
            userId = 123L,
            expiresAt = (Clock.System.now() + 1.days).toEpochMilliseconds(),
        )

        every { authRepo.getRenphoToken() } returns tokenFlow
        coEvery {
            renphoAuth.getTokenTime(
                request = any(),
                token = "expired-token",
                userId = 123L,
                appVersion = appVersion,
            )
        } returns Response.success(
            TokenTimeDto(
                userId = 123L,
                expiresAt = Instant.fromEpochMilliseconds(refreshed.expiresAt),
                issuedAt = Instant.fromEpochMilliseconds(1L),
                token = refreshed.token
            )
        )
        coEvery { authRepo.saveRenphoToken(any()) } answers {
            tokenFlow.value = firstArg()
        }

        api.test()

        val req = server.takeRequest()
        assertThat(req.headers["token"]).isEqualTo("new-token")
        assertThat(req.headers["userId"]).isEqualTo("123")
        assertThat(req.headers["appVersion"]).isEqualTo(appVersion)
        assertThat(req.headers["platform"]).isEqualTo(platform)

        verify { authRepo.getRenphoToken() }
        coVerify {
            renphoAuth.getTokenTime(
                request = any(),
                token = "expired-token",
                userId = 123L,
                appVersion = appVersion,
            )
        }
        coVerify { authRepo.saveRenphoToken(refreshed) }
    }

    @Test
    fun `Failure - expired token refresh failure`() = runTest {
        val expiredToken = AuthTokenDto(
            token = "token-value",
            userId = 123L,
            expiresAt = (Clock.System.now() - 1.days).toEpochMilliseconds(),
        )
        every { authRepo.getRenphoToken() } returns flowOf(expiredToken)
        coEvery {
            renphoAuth.getTokenTime(
                request = any(),
                token = "token-value",
                userId = 123L,
                appVersion = appVersion,
            )
        } returns Response.error(401, "{}".toResponseBody("application/json".toMediaType()))

        val response = api.test()

        assertThat(response.isSuccessful).isFalse()
        verify { authRepo.getRenphoToken() }
        coVerify {
            renphoAuth.getTokenTime(
                request = any(),
                token = "token-value",
                userId = 123L,
                appVersion = appVersion,
            )
        }
    }
}
