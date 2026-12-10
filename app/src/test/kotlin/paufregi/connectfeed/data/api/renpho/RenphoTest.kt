package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.models.MeasurementRequestDto

class RenphoTest {
    @JvmField @Rule val server = MockServer()

    private fun api() = Renpho.client(testInterceptor(), server.url("/").toString())

    @Test
    fun `Device count encrypts zero bytes and accepts independent ciphertext vector`() = runTest {
        // Generated with OpenSSL AES-128-ECB using the synthetic test key.
        server.enqueue(body = """{"code":101,"msg":"OK","data":"HdR9KijLOP8Rkb7I3aZ/7g=="}""")

        val result = api().getDeviceInfo("session", 123)

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/renpho-aggregation/device/count")
        assertThat(request.headers["token"]).isEqualTo("session")
        assertThat(request.headers["userId"]).isEqualTo("123")
        assertThat(request.headers["appVersion"]).isEqualTo(RenphoAuth.APP_VERSION)
        assertThat(request.headers["platform"]).isEqualTo(RenphoAuth.PLATFORM)
        val body = requireNotNull(request.body).utf8()
        assertThat(decryptRequest(body)).isEmpty()
        assertThat(encryptedRequestValue(body).content).isEqualTo("N3Ii4GGpJMWRzZwn6hY+1A==")
        assertThat(result.body()?.isSuccessful).isTrue()
        assertThat(result.body()?.data?.scale).isEmpty()
    }

    @Test
    fun `Device count returns measurement table names user IDs and counts`() = runTest {
        server.enqueue(body = encryptedResponse(
            """{"scale":[{"userIds":[123,456],"count":78,"tableName":"scale_2026"}],"scaleGoal":2}"""
        ))

        val result = requireNotNull(api().getDeviceInfo("session", 123).body()?.data)

        assertThat(result.scale?.single()?.userIds).containsExactly(123L, 456L)
        assertThat(result.scale?.single()?.count).isEqualTo(78)
        assertThat(result.scale?.single()?.tableName).isEqualTo("scale_2026")
    }

    @Test
    fun `Family members encrypts empty object and decrypts array`() = runTest {
        server.enqueue(body = encryptedResponse("""[{"id":123,"accountName":"Test"},{"id":456}]"""))

        val result = api().getFamilyMembers("session", 123)

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/centerUser/queryFamilyMemberList")
        assertThat(request.headers["token"]).isEqualTo("session")
        assertThat(request.headers["userId"]).isEqualTo("123")
        assertThat(decryptRequest(requireNotNull(request.body).utf8())).isEqualTo("{}")
        assertThat(result.body()?.data?.map { it.id }).containsExactly(123L, 456L).inOrder()
        assertThat(result.body()?.data?.last()?.token).isNull()
    }

    @Test
    fun `Measurements preserve pagination nullable values and wire units`() = runTest {
        server.enqueue(body = encryptedResponse("""
            [{
                "id":9007199254740993,"bUserId":456,"subUserId":789,"timeStamp":1700000000,
                "localCreatedAt":"2026-12-10 11:00:00","timeZone":"Pacific/Auckland",
                "weight":72.34567,"weightUnit":2,"bodyfat":21.5,"bodyage":35,"subfat":18.2,
                "visfat":4.5,"bodytype":2,"TW":1.1,"WC":2.2,"FC":3.3,"A1":4.4,
                "heightUnit":99,"water":null,"isNew":true,"isAuto":1,"unknown":"ignored"
            }]
        """.trimIndent()))
        val query = MeasurementRequestDto(listOf("456", "789"), "scale_2026", pageNum = 3, pageSize = 25)

        val result = api().getMeasurements("session", 123, query)

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("POST")
        assertThat(request.url.encodedPath).isEqualTo("/RenphoHealth/scale/queryAllMeasureDataList")
        assertThat(request.headers["token"]).isEqualTo("session")
        assertThat(request.headers["userId"]).isEqualTo("123")
        assertThat(Json.parseToJsonElement(decryptRequest(requireNotNull(request.body).utf8())))
            .isEqualTo(Json.parseToJsonElement(
                """{"userIds":["456","789"],"tableName":"scale_2026","pageNum":3,"pageSize":25}"""
            ))
        val measurement = requireNotNull(result.body()?.data?.single())
        assertThat(measurement.id).isEqualTo(9007199254740993L)
        assertThat(measurement.userId).isEqualTo(456)
        assertThat(measurement.weight).isEqualTo(72.34567)
        assertThat(measurement.weightUnit).isEqualTo(2)
        assertThat(measurement.bodyFat).isEqualTo(21.5)
        assertThat(measurement.bodyAge).isEqualTo(35)
        assertThat(measurement.subFat).isEqualTo(18.2)
        assertThat(measurement.visceralFat).isEqualTo(4.5)
        assertThat(measurement.water).isNull()
        assertThat(measurement.timeStamp).isEqualTo(1700000000)
        assertThat(measurement.localCreatedAt).isEqualTo("2026-12-10 11:00:00")
        assertThat(measurement.timeZone).isEqualTo("Pacific/Auckland")
    }

    @Test
    fun `Default measurement page is serialized and empty result is not aggregated`() = runTest {
        server.enqueue(body = encryptedResponse("[]"))

        val result = api().getMeasurements("session", 123, MeasurementRequestDto(listOf("123"), "scale"))

        val body = decryptRequest(requireNotNull(server.takeRequest().body).utf8())
        assertThat(Json.parseToJsonElement(body)).isEqualTo(Json.parseToJsonElement(
            """{"userIds":["123"],"tableName":"scale","pageNum":1,"pageSize":50}"""
        ))
        assertThat(result.body()?.data).isEmpty()
        assertThat(server.server.requestCount).isEqualTo(1)
    }

    @Test
    fun `Data API preserves HTTP and application failures without retry`() = runTest {
        server.enqueue(code = 403, body = """{"code":403,"msg":"Forbidden"}""")
        server.enqueue(body = """{"code":401,"msg":"Expired token"}""")

        val httpFailure = api().getDeviceInfo("expired", 123)
        val applicationFailure = api().getFamilyMembers("expired", 123)

        assertThat(httpFailure.isSuccessful).isFalse()
        assertThat(httpFailure.errorBody()?.string()).isEqualTo("""{"code":403,"msg":"Forbidden"}""")
        assertThat(applicationFailure.isSuccessful).isTrue()
        assertThat(applicationFailure.body()?.isSuccessful).isFalse()
        assertThat(applicationFailure.body()?.code).isEqualTo(401)
        assertThat(applicationFailure.body()?.msg).isEqualTo("Expired token")
        assertThat(applicationFailure.body()?.data).isNull()
        assertThat(server.server.requestCount).isEqualTo(2)
    }

    @Test
    fun `Measurement queries reject invalid pagination and missing selectors`() {
        assertThrows(IllegalArgumentException::class.java) { MeasurementRequestDto(emptyList(), "scale") }
        assertThrows(IllegalArgumentException::class.java) { MeasurementRequestDto(listOf(""), "scale") }
        assertThrows(IllegalArgumentException::class.java) { MeasurementRequestDto(listOf("1"), "") }
        assertThrows(IllegalArgumentException::class.java) { MeasurementRequestDto(listOf("1"), "scale", pageNum = 0) }
        assertThrows(IllegalArgumentException::class.java) { MeasurementRequestDto(listOf("1"), "scale", pageSize = 0) }
    }
}
