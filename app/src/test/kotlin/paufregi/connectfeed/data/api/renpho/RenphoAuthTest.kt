package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.models.LoginDto
import paufregi.connectfeed.data.api.renpho.models.LoginRequestDto
import paufregi.connectfeed.data.api.renpho.models.TokenTimeDto

class RenphoAuthTest {
    @JvmField @Rule val server = MockServer()

    private fun api() = RenphoAuth.client(testInterceptor(), server.url("/").toString())

    @Test
    fun `Login encrypts full payload and ignores unused device bindings`() = runTest {
        server.enqueue(body = encryptedResponse("""
            {
                "login":{"id":123,"email":"test@example.com","token":"session","unknown":"ignored"},
                "questionnaire":false,
                "bindingList":{"bluetooth":[{"deviceType":"00002","mac":"test-mac"}],"wifi":[]}
            }
        """.trimIndent()))

        val result = api().login(LoginRequestDto(LoginDto("test@example.com", "password", areaCode = "NZ")))

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/renpho-aggregation/user/login")
        assertThat(request.headers["appVersion"]).isEqualTo(RenphoAuth.APP_VERSION)
        assertThat(request.headers["platform"]).isEqualTo(RenphoAuth.PLATFORM)
        assertThat(request.headers["token"]).isNull()
        assertThat(request.headers["Content-Type"]).startsWith("application/json")
        val body = requireNotNull(request.body).utf8()
        assertThat(body).doesNotContain("test@example.com")
        assertThat(body).doesNotContain("password")
        assertThat(Json.parseToJsonElement(decryptRequest(body))).isEqualTo(Json.parseToJsonElement("""
            {
                "questionnaire":{},
                "login":{
                    "email":"test@example.com","password":"password","areaCode":"NZ",
                    "appRevision":"6.6.0-GarminSync","cellphoneType":"GarminRenphoSync",
                    "systemType":"11","platform":"android-GarminSync"
                },
                "bindingList":{"deviceTypes":[
                    "00002","00003","00007","00008","00009",
                    "00016","00026","00034","00038","00051"
                ]}
            }
        """.trimIndent()))
        assertThat(result.isSuccessful).isTrue()
        val envelope = requireNotNull(result.body())
        assertThat(envelope.isSuccessful).isTrue()
        assertThat(envelope.msg).isEqualTo("OK")
        val data = requireNotNull(envelope.data)
        assertThat(data.login.id).isEqualTo(123)
        assertThat(data.login.token).isEqualTo("session")
    }

    @Test
    fun `Token time sends authenticated encrypted empty object`() = runTest {
        server.enqueue(body = encryptedResponse(
            """{"issAt":1700000000,"expAt":1700003600,"userId":123,"token":"session"}"""
        ))

        val result = api().getTokenTime("session", 123)

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/app/sync/getTokenTime")
        assertThat(request.headers["token"]).isEqualTo("session")
        assertThat(request.headers["userId"]).isEqualTo("123")
        assertThat(request.headers["appVersion"]).isEqualTo(RenphoAuth.APP_VERSION)
        val body = requireNotNull(request.body).utf8()
        assertThat(decryptRequest(body)).isEqualTo("{}")
        assertThat(encryptedRequestValue(body).content).isEqualTo("y3DdwloqIEW0wTCEQYqauw==")
        assertThat(result.body()?.data).isEqualTo(TokenTimeDto(1700000000, 1700003600, 123, "session"))
    }

    @Test
    fun `Wrong credentials preserve Renpho failure code and message`() = runTest {
        server.enqueue(body = """{"code":104,"msg":"Password error","data":null}""")

        val result = api().login(LoginRequestDto(LoginDto("test@example.com", "wrong")))

        assertThat(result.isSuccessful).isTrue()
        assertThat(result.body()?.isSuccessful).isFalse()
        assertThat(result.body()?.code).isEqualTo(104)
        assertThat(result.body()?.msg).isEqualTo("Password error")
        assertThat(result.body()?.data).isNull()
    }

    @Test
    fun `Auth HTTP failure is preserved unchanged`() = runTest {
        server.enqueue(code = 401, body = "Unauthorized")

        val result = api().getTokenTime("expired", 123)

        assertThat(result.code()).isEqualTo(401)
        assertThat(result.body()).isNull()
        assertThat(result.errorBody()?.string()).isEqualTo("Unauthorized")
    }
}
