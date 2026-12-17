package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.interceptor.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.RenphoInterceptor
import paufregi.connectfeed.data.api.renpho.models.AuthTokenDto
import paufregi.connectfeed.data.api.renpho.models.EncryptedRequest
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.LoginResponseDto
import paufregi.connectfeed.data.api.renpho.utils.RenphoCrypto
import paufregi.connectfeed.renphoEncryptedLoginJson
import paufregi.connectfeed.renphoEncryptedTokenTimeJson
import paufregi.connectfeed.renphoUser
import paufregi.connectfeed.secret
import paufregi.connectfeed.today
import java.io.IOException
import kotlin.time.Duration.Companion.days

class RenphoEncryptedAuthTest {

    @JvmField @Rule val server = MockServer()
    private lateinit var api: RenphoAuth
    private lateinit var crypto: RenphoCrypto

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Before
    fun setup() {
        crypto = RenphoCrypto(secret)
        api = RenphoAuth.client(RenphoInterceptor(), EncryptionInterceptor(crypto), server.url("/").toString())
    }

    @Test
    fun `Login - success`() = runTest {
        server.enqueue(code = 200, body = renphoEncryptedLoginJson)

        val res = api.login(
            LoginRequestDto(
                login = LoginRequestDto.LoginDto(
                    email = "test@example.com",
                    password = "password123"
                )
            )
        )

        val request = server.takeRequest()
        val encryptedRequest = json.decodeFromString(
            EncryptedRequest.serializer(),
            request.body?.utf8().orEmpty()
        )
        val decryptedRequestBody = crypto.decrypt(encryptedRequest.encryptedData)

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/renpho-aggregation/user/login")
        assertThat(decryptedRequestBody).contains("test@example.com")
        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(
            LoginResponseDto(login = renphoUser)
        )
    }

    @Test
    fun `Login - encrypted failure`() = runTest {
        server.enqueue(code = 200, body = """{"code":400,"msg":"invalid request"}""")

        val exception = runCatching {
            api.login(
                LoginRequestDto(
                    login = LoginRequestDto.LoginDto(
                        email = "test@example.com",
                        password = "password123"
                    )
                )
            )
        }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat((exception as IOException).message).isEqualTo("Renpho request failed: invalid request")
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
        server.enqueue(code = 200, body = renphoEncryptedTokenTimeJson)

        val res = api.getTokenTime(token = "ACCESS_TOKEN", userId = 1)

        val request = server.takeRequest()
        val encryptedRequest = json.decodeFromString(
            EncryptedRequest.serializer(),
            request.body?.utf8().orEmpty()
        )
        val decryptedRequestBody = crypto.decrypt(encryptedRequest.encryptedData)

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/app/sync/getTokenTime")
        assertThat(request.headers["token"]).isEqualTo("ACCESS_TOKEN")
        assertThat(request.headers["userId"]).isEqualTo("1")
        assertThat(decryptedRequestBody).isEqualTo("{}")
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
    fun `Get token time - encrypted failure`() = runTest {
        server.enqueue(code = 200, body = """{"code":400,"msg":"invalid request"}""")

        val exception = runCatching {
            api.getTokenTime(token = "ACCESS_TOKEN", userId = 1)
        }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat((exception as IOException).message).isEqualTo("Renpho request failed: invalid request")
    }

    @Test
    fun `Get token time - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.getTokenTime(token = "ACCESS_TOKEN", userId = 1)

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
    }
}
