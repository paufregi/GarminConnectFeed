package paufregi.connectfeed.data.api.renpho.interceptor

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.repository.AuthRepository
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class AuthInterceptorTest {

    private lateinit var api: TestApi
    private val authRepo = mockk<AuthRepository>()
    private val now = Instant.parse("2025-01-01T00:00:00Z")
    private val validToken = AuthTokenDto(
        userId = 123L,
        token = "valid-token",
        issuedAt = now - 2.days,
        expiresAt = now - 1.days,
    )
    private val expiredToken = validToken.copy(
        userId = 456L,
        token = "expired-token",
        expiresAt = now + 1.days,
    )

    @JvmField @Rule val server = MockServer()

    interface TestApi {
        @GET("/test")
        suspend fun test(): Response<Unit>
    }

    @Before
    fun setup() {
        mockkObject(Clock.System)
        every { Clock.System.now() } returns now
        server.enqueue(200)
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .client(OkHttpClient.Builder().addInterceptor(AuthInterceptor(authRepo)).build())
            .build()
            .create(TestApi::class.java)
    }

    @After
    fun tearDown() {
        unmockkObject(Clock.System)
        confirmVerified(authRepo)
        clearAllMocks()
    }

    @Test
    fun `Success - valid token`() = runTest {
        every { authRepo.getRenphoToken() } returns flowOf(validToken)

        val response = api.test()

        assertThat(response.isSuccessful).isTrue()
        val request = server.takeRequest()
        assertThat(request.headers["token"]).isEqualTo(validToken.token)
        assertThat(request.headers["userId"]).isEqualTo(validToken.userId.toString())
        verify(exactly = 1) { authRepo.getRenphoToken() }
        coVerify(exactly = 0) { authRepo.getRenphoTimeToken(any(), any()) }
        coVerify(exactly = 0) { authRepo.saveRenphoToken(any()) }
    }

    @Test
    fun `Success - refresh expired token`() = runTest {
        every { authRepo.getRenphoToken() } returns flowOf(expiredToken)
        coEvery { authRepo.getRenphoTimeToken(expiredToken.userId, expiredToken.token) } returns Result.success(validToken)
        coEvery { authRepo.saveRenphoToken(validToken) } returns Unit

        val response = api.test()

        assertThat(response.isSuccessful).isTrue()
        val request = server.takeRequest()
        assertThat(request.headers["token"]).isEqualTo(validToken.token)
        assertThat(request.headers["userId"]).isEqualTo(validToken.userId.toString())
        verify(exactly = 1) { authRepo.getRenphoToken() }
        coVerify(exactly = 1) { authRepo.getRenphoTimeToken(expiredToken.userId, expiredToken.token) }
        coVerify(exactly = 1) { authRepo.saveRenphoToken(validToken) }
    }

    @Test
    fun `Failure - no token`() {
        every { authRepo.getRenphoToken() } returns flowOf(null)
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(authRepo)).build()
        val request = Request.Builder().url(server.url("/test")).build()

        val exception = runCatching { client.newCall(request).execute() }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IllegalStateException::class.java)
        assertThat(exception).hasMessageThat().isEqualTo("No Renpho token found")
        assertThat(server.server.requestCount).isEqualTo(0)
        verify(exactly = 1) { authRepo.getRenphoToken() }
        coVerify(exactly = 0) { authRepo.getRenphoTimeToken(any(), any()) }
        coVerify(exactly = 0) { authRepo.saveRenphoToken(any()) }
    }

    @Test
    fun `Failure - refresh expired token`() = runTest {
        every { authRepo.getRenphoToken() } returns flowOf(expiredToken)
        coEvery { authRepo.getRenphoTimeToken(expiredToken.userId, expiredToken.token) } returns
            Result.failure(IllegalStateException("refresh failed"))

        val response = api.test()

        assertThat(response.isSuccessful).isFalse()
        assertThat(server.server.requestCount).isEqualTo(0)
        verify(exactly = 1) { authRepo.getRenphoToken() }
        coVerify(exactly = 1) { authRepo.getRenphoTimeToken(expiredToken.userId, expiredToken.token) }
        coVerify(exactly = 0) { authRepo.saveRenphoToken(any()) }
    }
}
