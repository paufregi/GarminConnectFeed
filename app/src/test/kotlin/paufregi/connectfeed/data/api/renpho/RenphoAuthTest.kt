package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.interceptor.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.RenphoInterceptor
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.renphoLoginJson
import paufregi.connectfeed.renphoTokenTimeJson
import paufregi.connectfeed.renphoUser
import paufregi.connectfeed.today
import kotlin.time.Duration.Companion.days

class RenphoAuthTest {

    @JvmField @Rule val server = MockServer()
    private lateinit var api: RenphoAuth
    private val interceptor = mockk<EncryptionInterceptor>()

    val chain = slot<Interceptor.Chain>()

    @Before
    fun setup() {
        api = RenphoAuth.client(RenphoInterceptor(), interceptor, server.url("/").toString())
        every {
            interceptor.intercept(capture(chain))
        } answers {
            chain.captured.proceed(chain.captured.request())
        }
    }

    @Test
    fun `Login - success`() = runTest {
        server.enqueue(code = 200, body = renphoLoginJson)

        val res = api.login(
            LoginRequestDto(
                login = LoginRequestDto.LoginDto(
                    email = "test@example.com",
                    password = "password123"
                )
            )
        )

        val request = server.takeRequest()

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/renpho-aggregation/user/login")
        assertThat(request.body?.utf8()).contains("test@example.com")
        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(
            LoginResponseDto(login = renphoUser)
        )
    }

    @Test
    fun `Login - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.login(
            LoginRequestDto(
                login = LoginRequestDto.LoginDto(
                    email = "test@example.com",
                    password = "password123"
                )
            )
        )

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
    }

    @Test
    fun `Get token time - success`() = runTest {
        server.enqueue(code = 200, body = renphoTokenTimeJson)

        val res = api.getTokenTime(token = "ACCESS_TOKEN", userId = 1)

        val request = server.takeRequest()

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/app/sync/getTokenTime")
        assertThat(request.headers["token"]).isEqualTo("ACCESS_TOKEN")
        assertThat(request.headers["userId"]).isEqualTo("1")
        assertThat(request.body?.utf8()).isEqualTo("{}")
        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(
            AuthTokenDto(
                userId = 1,
                token = "ACCESS_TOKEN",
                issuedAt = today - 1.days,
                expiresAt = today
            )
        )
    }

    @Test
    fun `Get token time - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.getTokenTime(token = "ACCESS_TOKEN", userId = 1)

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
    }
}
