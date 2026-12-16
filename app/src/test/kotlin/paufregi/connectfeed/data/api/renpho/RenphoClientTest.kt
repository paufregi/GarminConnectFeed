package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.interceptors.AuthInterceptor
import paufregi.connectfeed.data.repository.AuthRepository

class RenphoClientTest {

    @JvmField @Rule val server = MockServer()

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val tokenFlow = MutableStateFlow<paufregi.connectfeed.data.api.renpho.models.AuthTokenDto?>(null)
    private val authRepository = mockk<AuthRepository>()
    private val encryptionInterceptor by lazy { paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor(SECRET) }
    private val auth: RenphoAuth by lazy { RenphoAuth.client(server.url("/").toString(), encryptionInterceptor) }
    private val authHeaderInterceptor by lazy { AuthInterceptor(authRepository, auth, APP_VERSION, PLATFORM) }
    private val api: Renpho by lazy { Renpho.client(server.url("/").toString(), authHeaderInterceptor, encryptionInterceptor) }
    private val client: RenphoClient by lazy {
        RenphoClient(
            renphoAuth = auth,
            renpho = api,
            authRepository = authRepository,
            appVersion = APP_VERSION,
            platform = PLATFORM,
        )
    }

    @Test
    fun `getBodyScaleMeasurements authenticates and reads paged data`() = runTest {
        every { authRepository.getRenphoToken() } returns tokenFlow
        coEvery { authRepository.saveRenphoToken(any()) } answers {
            tokenFlow.value = firstArg()
        }

        server.enqueue(body = encryptedResponse("""{"login":{"id":123,"token":"token-123"}}"""))
        server.enqueue(body = encryptedResponse("""{"issAt":1,"expAt":9999999999999,"userId":123}"""))
        server.enqueue(body = encryptedResponse("""{"scale":[{"userIds":[123],"count":2,"tableName":"user_weight_123"}]}"""))
        server.enqueue(body = encryptedResponse("""[{"id":1,"timeStamp":1700000000000,"weight":70.5}]"""))
        server.enqueue(body = encryptedResponse("""[]"""))

        val result = client.getBodyScaleMeasurements("user@example.com", "password")

        assertThat(result.isSuccess).isTrue()
        val measurements = requireNotNull(result.getOrNull())
        assertThat(measurements).hasSize(1)
        assertThat(measurements.first().weight).isEqualTo(70.5f)

        val loginRequest = server.takeRequest()
        assertThat(loginRequest.url.encodedPath).isEqualTo("/renpho-aggregation/user/login")
        assertThat(loginRequest.headers["appVersion"]).isEqualTo(APP_VERSION)
        assertThat(loginRequest.headers["platform"]).isEqualTo(PLATFORM)

        val tokenRequest = server.takeRequest()
        assertThat(tokenRequest.url.encodedPath).isEqualTo("/RenphoHealth/app/sync/getTokenTime")
        assertThat(tokenRequest.headers["token"]).isEqualTo("token-123")
        assertThat(tokenRequest.headers["userId"]).isEqualTo("123")

        val deviceRequest = server.takeRequest()
        assertThat(deviceRequest.url.encodedPath).isEqualTo("/renpho-aggregation/device/count")
        assertThat(deviceRequest.headers["token"]).isEqualTo("token-123")
        assertThat(deviceRequest.headers["platform"]).isEqualTo(PLATFORM)

        val measurementRequest1 = server.takeRequest()
        val page1 = decryptedRequestBody(requireNotNull(measurementRequest1.body).utf8())
        assertThat(page1["pageNum"]?.jsonPrimitive?.int).isEqualTo(1)
        assertThat(page1["pageSize"]?.jsonPrimitive?.int).isEqualTo(50)

        val measurementRequest2 = server.takeRequest()
        val page2 = decryptedRequestBody(requireNotNull(measurementRequest2.body).utf8())
        assertThat(page2["pageNum"]?.jsonPrimitive?.int).isEqualTo(2)
    }

    @Test
    fun `login returns failure when renpho responds with error code`() = runTest {
        every { authRepository.getRenphoToken() } returns tokenFlow
        coEvery { authRepository.saveRenphoToken(any()) } answers {
            tokenFlow.value = firstArg()
        }
        server.enqueue(body = """{"code":20001,"msg":"Email or password incorrect","data":"${RenphoCrypto.encrypt("{}", SECRET)}"}""")

        val result = client.login("user@example.com", "bad-password")

        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun `getFamilyMembers authenticates and requests family member list`() = runTest {
        every { authRepository.getRenphoToken() } returns tokenFlow
        coEvery { authRepository.saveRenphoToken(any()) } answers {
            tokenFlow.value = firstArg()
        }

        server.enqueue(body = encryptedResponse("""{"login":{"id":123,"token":"token-123"}}"""))
        server.enqueue(body = encryptedResponse("""{"issAt":1,"expAt":9999999999999,"userId":123}"""))
        server.enqueue(body = encryptedResponse("""[{"id":123,"accountName":"Owner"},{"id":456,"accountName":"Family"}]"""))

        val result = client.getFamilyMembers("user@example.com", "password")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).hasSize(2)
        assertThat(result.getOrNull()?.first()?.accountName).isEqualTo("Owner")

        server.takeRequest()
        server.takeRequest()
        val familyRequest = server.takeRequest()
        assertThat(familyRequest.url.encodedPath).isEqualTo("/RenphoHealth/centerUser/queryFamilyMemberList")
        val requestBody = decryptedRequestBody(requireNotNull(familyRequest.body).utf8())
        assertThat(requestBody).isEmpty()
    }

    @Test
    fun `getBodyScaleMeasurements returns newest records first`() = runTest {
        every { authRepository.getRenphoToken() } returns tokenFlow
        tokenFlow.value = paufregi.connectfeed.data.api.renpho.models.AuthTokenDto(
            token = "token-123",
            userId = 123L,
            expiresAt = Long.MAX_VALUE,
        )

        server.enqueue(
            body = encryptedResponse(
                """[
                {"id":1,"timeStamp":1700000000000,"weight":70.5},
                {"id":2,"timeStamp":1700000000100,"weight":70.6}
            ]""".trimIndent()
            )
        )
        server.enqueue(body = encryptedResponse("""[]"""))

        val result = client.getBodyScaleMeasurements(
            session = RenphoSession(token = "token-123", userId = 123L, expiresAt = Long.MAX_VALUE),
            tableName = "measurements_info_6",
            totalCount = 2,
            userId = 123L,
        )

        assertThat(result.isSuccess).isTrue()
        val measurements = requireNotNull(result.getOrNull())
        assertThat(measurements).hasSize(2)
        assertThat(measurements.map { it.id }).containsExactly(2L, 1L).inOrder()
    }

    private fun encryptedResponse(payload: String): String =
        """{"code":101,"msg":"ok","data":"${RenphoCrypto.encrypt(payload, SECRET)}"}"""

    private fun decryptedRequestBody(body: String) =
        json.parseToJsonElement(
            RenphoCrypto.decrypt(
                json.parseToJsonElement(body).jsonObject["encryptData"]?.jsonPrimitive?.content
                    ?: error("encryptData is missing"),
                SECRET,
            ),
        ).jsonObject

    companion object {
        private const val SECRET = "ed*wijdi\$h6fe3ew"
        private const val APP_VERSION = "6.6.0-GarminSync"
        private const val PLATFORM = "android-GarminSync"
    }
}
