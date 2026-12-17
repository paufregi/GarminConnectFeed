package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import io.mockk.clearAllMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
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
import paufregi.connectfeed.data.api.renpho.models.EmptyRequestDto
import paufregi.connectfeed.data.api.renpho.models.UserDto
import paufregi.connectfeed.renphoDeviceInfo
import paufregi.connectfeed.renphoFamilyMembers

class RenphoTest {

    @JvmField @Rule val server = MockServer()
    private lateinit var api: Renpho
    private val authInterceptor = mockk<AuthInterceptor>()
    private val encryptionInterceptor = mockk<EncryptionInterceptor>()
    private val chain = slot<Interceptor.Chain>()

    @Before
    fun setup() {
        api = Renpho.client(
            RenphoInterceptor(),
            authInterceptor,
            encryptionInterceptor,
            server.url("/").toString()
        )
        every {
            authInterceptor.intercept(capture(chain))
        } answers {
            chain.captured.proceed(chain.captured.request())
        }
        every {
            encryptionInterceptor.intercept(capture(chain))
        } answers {
            chain.captured.proceed(chain.captured.request())
        }
    }

    @After
    fun tearDown() {
        confirmVerified(authInterceptor, encryptionInterceptor)
        clearAllMocks()
    }

    @Test
    fun `Get device info`() = runTest {
        server.enqueue(code = 200, body = renphoDeviceInfo)

        val res = api.getDeviceInfo()
        val request = server.takeRequest()

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/renpho-aggregation/device/count")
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
                    ),
                )
            )
        )
        verify { authInterceptor.intercept(any()) }
        verify { encryptionInterceptor.intercept(any()) }
    }

    @Test
    fun `Get device info - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.getDeviceInfo()

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
        verify { authInterceptor.intercept(any()) }
        verify { encryptionInterceptor.intercept(any()) }
    }

    @Test
    fun `Query family members`() = runTest {
        server.enqueue(code = 200, body = renphoFamilyMembers)

        val res = api.queryFamilyMembers()
        val request = server.takeRequest()

        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/centerUser/queryFamilyMemberList")
        assertThat(request.body?.utf8()).isEqualTo("{}")
        assertThat(res.isSuccessful).isTrue()
        assertThat(res.body()).isEqualTo(
            listOf(
                UserDto(id = 2, name = "Family Member 1"),
                UserDto(id = 3, name = "Family Member 2")
            )
        )
        verify { authInterceptor.intercept(any()) }
        verify { encryptionInterceptor.intercept(any()) }
    }

    @Test
    fun `Query family members - failure`() = runTest {
        server.enqueue(code = 400)

        val res = api.queryFamilyMembers(EmptyRequestDto)

        assertThat(res.isSuccessful).isFalse()
        assertThat(res.body()).isNull()
        verify { authInterceptor.intercept(any()) }
        verify { encryptionInterceptor.intercept(any()) }
    }
}
