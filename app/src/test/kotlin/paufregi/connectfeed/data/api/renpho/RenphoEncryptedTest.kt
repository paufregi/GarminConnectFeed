package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.interceptor.AuthInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.EncryptionInterceptor
import paufregi.connectfeed.data.api.renpho.interceptor.RenphoInterceptor
import paufregi.connectfeed.data.api.renpho.models.DeviceInfoDto
import paufregi.connectfeed.data.api.renpho.models.EncryptedRequest
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.data.api.renpho.utils.RenphoCrypto
import paufregi.connectfeed.renphoEncryptedDeviceInfo
import paufregi.connectfeed.renphoEncryptedFamilyMembers
import paufregi.connectfeed.secret
import java.io.IOException

class RenphoEncryptedTest {

    @JvmField @Rule val server = MockServer()
    private lateinit var api: Renpho
    private lateinit var crypto: RenphoCrypto
    private val authInterceptor = mockk<AuthInterceptor>()
    private val chain = slot<Interceptor.Chain>()

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Before
    fun setup() {
        crypto = RenphoCrypto(secret)
        api = Renpho.client(
            RenphoInterceptor(),
            authInterceptor,
            EncryptionInterceptor(crypto),
            server.url("/").toString()
        )
        every {
            authInterceptor.intercept(capture(chain))
        } answers {
            chain.captured.proceed(chain.captured.request())
        }
    }

    @After
    fun tearDown() {
        confirmVerified(authInterceptor)
        clearAllMocks()
    }

    @Test
    fun `Get device info`() = runTest {
        server.enqueue(code = 200, body = renphoEncryptedDeviceInfo)

        val res = api.getDeviceInfo()
        val request = server.takeRequest()
        val encryptedRequest = json.decodeFromString(
            EncryptedRequest.serializer(),
            request.body?.utf8().orEmpty()
        )

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/renpho-aggregation/device/count")
        assertThat(crypto.decrypt(encryptedRequest.encryptedData)).isEmpty()
        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(
            DeviceInfoDto(
                scale = listOf(
                    DeviceInfoDto.ScaleDto(
                        userIds = listOf(1),
                        count = 119,
                        tableName = "measurements_info_1"
                    ),
                    DeviceInfoDto.ScaleDto(
                        userIds = listOf(2),
                        count = 1453,
                        tableName = "measurements_info_2"
                    ),
                    DeviceInfoDto.ScaleDto(
                        userIds = listOf(3),
                        count = 72,
                        tableName = "measurements_info_3"
                    )
                )
            )
        )
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get device info - encrypted failure`() = runTest {
        server.enqueue(code = 200, body = """{"code":400,"msg":"invalid request"}""")

        val exception = runCatching { api.getDeviceInfo() }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat(exception?.message).isEqualTo("Renpho request failed: invalid request")
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Get device info - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.getDeviceInfo()

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Query family members`() = runTest {
        server.enqueue(code = 200, body = renphoEncryptedFamilyMembers)

        val res = api.queryFamilyMembers()
        val request = server.takeRequest()
        val encryptedRequest = json.decodeFromString(
            EncryptedRequest.serializer(),
            request.body?.utf8().orEmpty()
        )

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/centerUser/queryFamilyMemberList")
        assertThat(crypto.decrypt(encryptedRequest.encryptedData)).isEqualTo("{}")
        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(
            listOf(
                UserDto(id = 2, name = "Family Member 1"),
                UserDto(id = 3, name = "Family Member 2")
            )
        )
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Query family members - encrypted failure`() = runTest {
        server.enqueue(code = 200, body = """{"code":400,"msg":"invalid request"}""")

        val exception = runCatching { api.queryFamilyMembers() }.exceptionOrNull()

        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat(exception?.message).isEqualTo("Renpho request failed: invalid request")
        verify { authInterceptor.intercept(any()) }
    }

    @Test
    fun `Query family members - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.queryFamilyMembers()

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
        verify { authInterceptor.intercept(any()) }
    }
}
