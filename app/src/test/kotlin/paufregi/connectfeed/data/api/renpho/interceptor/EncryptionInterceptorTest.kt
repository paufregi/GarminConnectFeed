package paufregi.connectfeed.data.api.renpho.interceptor

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.models.EncryptedRequest
import paufregi.connectfeed.data.api.renpho.utils.RenphoCrypto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException

class EncryptionInterceptorTest {

    private lateinit var interceptor: EncryptionInterceptor
    private lateinit var api: TestApi

    private val crypto = mockk<RenphoCrypto>()
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @JvmField @Rule val server = MockServer()

    interface TestApi {
        @POST("/test")
        suspend fun test(
            @Body body: RequestBody
        ): Response<Unit>
    }

    @Before
    fun setup() {
        interceptor = EncryptionInterceptor(crypto)
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(OkHttpClient.Builder().addInterceptor(interceptor).build())
            .build()
            .create(TestApi::class.java)
    }

    @After
    fun tearDown() {
        confirmVerified(crypto)
        clearAllMocks()
    }

    @Test
    fun `Success - empty body`() = runTest {
        val requestBody = "".toRequestBody("application/json".toMediaType())
        val responseBody = """{"code":101,"data":"encrypted-response"}"""
        server.enqueue(200, body = responseBody)
        every { crypto.encrypt(byteArrayOf()) } returns "encrypted-empty-request"
        every { crypto.decrypt("encrypted-response") } returns """{"ok":true}"""

        val response = api.test(requestBody)

        assertThat(response.isSuccessful).isTrue()
        val encryptedRequest = json.decodeFromString(
            EncryptedRequest.serializer(),
            requireNotNull(server.takeRequest().body).toByteArray().toString(Charsets.UTF_8)
        )
        assertThat(encryptedRequest.encryptedData).isEqualTo("encrypted-empty-request")

        verify {
            crypto.encrypt(byteArrayOf())
            crypto.decrypt("encrypted-response")
        }
    }

    @Test
    fun `Success - request`() = runTest {
        val plainRequest = """{"weight":82.1}"""
        val requestBody = plainRequest.toRequestBody("application/json".toMediaType())
        val responseBody = """{"code":101,"data":"encrypted-response"}"""
        server.enqueue(200, body = responseBody)
        every { crypto.encrypt(plainRequest.toByteArray()) } returns "encrypted-request"
        every { crypto.decrypt("encrypted-response") } returns """{"status":"ok"}"""

        val response = api.test(requestBody)

        assertThat(response.isSuccessful).isTrue()
        val encryptedRequest = json.decodeFromString(
            EncryptedRequest.serializer(),
            requireNotNull(server.takeRequest().body).toByteArray().toString(Charsets.UTF_8)
        )
        assertThat(encryptedRequest.encryptedData).isEqualTo("encrypted-request")

        verify {
            crypto.encrypt(plainRequest.toByteArray())
            crypto.decrypt("encrypted-response")
        }
    }

    @Test
    fun `Failure - invalid encrypted envelope`() = runTest {
        val request = """{"weight":82.1}""".toRequestBody("application/json".toMediaType())
        server.enqueue(200, body = "not-json")
        every { crypto.encrypt("""{"weight":82.1}""".toByteArray()) } returns "encrypted-request"

        val exception = runCatching { api.test(request) }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat((exception as IOException).message).isEqualTo("Failed to parse Renpho encrypted response")

        verify {
            crypto.encrypt("""{"weight":82.1}""".toByteArray())
        }
        verify(exactly = 0) { crypto.decrypt(any()) }
    }

    @Test
    fun `Failure - non-success code`() = runTest {
        val request = """{"weight":82.1}""".toRequestBody("application/json".toMediaType())
        server.enqueue(200, body = """{"code":400,"msg":"invalid request"}""")
        every { crypto.encrypt("""{"weight":82.1}""".toByteArray()) } returns "encrypted-request"

        val exception = runCatching { api.test(request) }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat((exception as IOException).message).isEqualTo("Renpho request failed: invalid request")

        verify {
            crypto.encrypt("""{"weight":82.1}""".toByteArray())
        }
        verify(exactly = 0) { crypto.decrypt(any()) }
    }

    @Test
    fun `Failure - missing data`() = runTest {
        val request = """{"weight":82.1}""".toRequestBody("application/json".toMediaType())
        server.enqueue(200, body = """{"code":101}""")
        every { crypto.encrypt("""{"weight":82.1}""".toByteArray()) } returns "encrypted-request"

        val exception = runCatching { api.test(request) }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat((exception as IOException).message).isEqualTo("Renpho response is missing encrypted data")

        verify {
            crypto.encrypt("""{"weight":82.1}""".toByteArray())
        }
        verify(exactly = 0) { crypto.decrypt(any()) }
    }

    @Test
    fun `Failure - network failure`() = runTest {
        val request = """{"weight":82.1}""".toRequestBody("application/json".toMediaType())
        every { crypto.encrypt("""{"weight":82.1}""".toByteArray()) } returns "encrypted-request"
        server.server.close()

        val exception = runCatching { api.test(request) }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)

        verify {
            crypto.encrypt("""{"weight":82.1}""".toByteArray())
        }
        verify(exactly = 0) { crypto.decrypt(any()) }
    }
}
