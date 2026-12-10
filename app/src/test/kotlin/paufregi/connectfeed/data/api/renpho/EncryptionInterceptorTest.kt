package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import okio.GzipSink
import okio.buffer
import mockwebserver3.MockResponse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import paufregi.connectfeed.MockServer
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import java.io.IOException

class EncryptionInterceptorTest {
    @JvmField @Rule val server = MockServer()

    @Test
    fun `Reject invalid and missing AES keys without exposing values`() {
        listOf("", "short", "a".repeat(17), "\u00e9".repeat(16) + "a").forEach { key ->
            val error = assertThrows(IllegalArgumentException::class.java) {
                EncryptionInterceptor(key, "version", "platform")
            }
            assertThat(error.message).isEqualTo("Renpho encryption secret must be a valid AES key")
        }
    }

    @Test
    fun `Accept all AES key lengths in UTF-8 bytes`() {
        listOf("a".repeat(16), "b".repeat(24), "c".repeat(32), "\u00e9".repeat(8)).forEach { key ->
            EncryptionInterceptor(key, "version", "platform")
        }
    }

    @Test
    fun `Malformed encrypted and JSON responses fail explicitly`() = runTest {
        val api = Renpho.client(testInterceptor(), server.url("/").toString())
        val badResponses = listOf(
            "not JSON",
            "[]",
            """{"msg":"Missing code","data":null}""",
            """{"code":101,"msg":"Missing data"}""",
            """{"code":101,"msg":"Null data","data":null}""",
            """{"code":101,"msg":"Not encrypted","data":{}}""",
            """{"code":101,"msg":"Bad Base64","data":"!!!"}""",
            """{"code":101,"msg":"Bad AES","data":"AA=="}""",
            encryptedResponse("not JSON"),
            encryptedResponse("null"),
        )
        for (body in badResponses) {
            server.enqueue(body = body)
            val error = try {
                api.getDeviceInfo("session", 123)
                throw AssertionError("Expected IOException")
            } catch (error: IOException) {
                error
            }
            assertThat(error.message).matches(
                "(Invalid|Missing) Renpho.*|Renpho payload encryption or decryption failed"
            )
        }
    }

    @Test
    fun `Rewriting response preserves status and metadata without stale length`() {
        server.enqueue(
            headers = mapOf("X-Renpho-Test" to "preserved", "Content-Type" to "application/json"),
            body = encryptedResponse("""{"scale":[]}"""),
        )
        val client = OkHttpClient.Builder().addInterceptor(testInterceptor()).build()
        val request = Request.Builder()
            .url(server.url("/renpho-aggregation/device/count"))
            .header("Content-Length", "0")
            .post(ByteArray(0).toRequestBody())
            .build()

        client.newCall(request).execute().use { response ->
            assertThat(response.code).isEqualTo(200)
            assertThat(response.header("X-Renpho-Test")).isEqualTo("preserved")
            assertThat(response.header("Content-Length")).isNull()
            assertThat(response.header("Content-Encoding")).isNull()
            assertThat(response.body.contentType().toString()).isEqualTo("application/json; charset=utf-8")
            val bytes = response.body.bytes()
            assertThat(response.body.contentLength()).isEqualTo(bytes.size.toLong())
            assertThat(Json.parseToJsonElement(bytes.toString(Charsets.UTF_8)))
                .isEqualTo(Json.parseToJsonElement("""{"code":101,"msg":"OK","data":{"scale":[]}}"""))
        }
        val recorded = server.takeRequest()
        assertThat(recorded.headers["Content-Length"]?.toLong()).isEqualTo(recorded.bodySize)
    }

    @Test
    fun `Configured app metadata is applied to requests`() {
        server.enqueue(body = encryptedResponse("[]"))
        val client = OkHttpClient.Builder()
            .addInterceptor(EncryptionInterceptor(TEST_KEY, "custom-version", "custom-platform"))
            .build()
        client.newCall(Request.Builder().url(server.url("/test")).post("{}".toRequestBody()).build())
            .execute().close()

        val request = server.takeRequest()
        assertThat(request.headers["appVersion"]).isEqualTo("custom-version")
        assertThat(request.headers["platform"]).isEqualTo("custom-platform")
    }

    @Test
    fun `Transparent gzip response is decrypted without retaining compression metadata`() = runTest {
        val compressed = Buffer()
        GzipSink(compressed).buffer().use {
            it.writeUtf8(encryptedResponse("""{"scale":[]}"""))
        }
        server.server.enqueue(
            MockResponse.Builder()
                .addHeader("Content-Encoding", "gzip")
                .body(compressed)
                .build()
        )

        val result = Renpho.client(testInterceptor(), server.url("/").toString())
            .getDeviceInfo("session", 123)

        assertThat(result.body()?.isSuccessful).isTrue()
        assertThat(result.body()?.data?.scale).isEmpty()
        assertThat(result.headers()["Content-Encoding"]).isNull()
        assertThat(result.headers()["Content-Length"]).isNull()
    }

    @Test
    fun `Encrypted error data is decrypted without changing code or message`() {
        server.enqueue(body = encryptedResponse("""{"reason":"expired"}""", 401, "Expired token"))
        val client = OkHttpClient.Builder().addInterceptor(testInterceptor()).build()
        val request = Request.Builder().url(server.url("/test")).post("{}".toRequestBody()).build()

        client.newCall(request).execute().use { response ->
            assertThat(Json.parseToJsonElement(response.body.string())).isEqualTo(
                Json.parseToJsonElement("""{"code":401,"msg":"Expired token","data":{"reason":"expired"}}""")
            )
        }
    }
}
