package paufregi.connectfeed.data.api.renpho.interceptors

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import paufregi.connectfeed.data.api.renpho.RenphoClient
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class EncryptionInterceptor @Inject constructor(
    @Named("RenphoEncryptionSecret") secret: String,
    @Named("RenphoAppVersion") private val appVersion: String,
    @Named("RenphoPlatform") private val platform: String,
) : Interceptor {
    private val key = SecretKeySpec(secret.toByteArray(Charsets.UTF_8).also {
        require(it.size in listOf(16, 24, 32)) { "Renpho encryption secret must be a valid AES key" }
    }, "AES")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val plaintext = Buffer().also { request.body?.writeTo(it) }.readByteArray()
        val encrypted = Base64.getEncoder().encodeToString(crypt(Cipher.ENCRYPT_MODE, plaintext))
        val body = buildJsonObject { put("encryptData", encrypted) }.toString()
            .toRequestBody(JSON_MEDIA_TYPE)
        val response = chain.proceed(
            request.newBuilder()
                .header("appVersion", appVersion)
                .header("platform", platform)
                .removeHeader("Content-Length")
                .method(request.method, body)
                .build()
        )
        if (!response.isSuccessful) return response

        val decoded = response.body.use { responseBody ->
            decodeEnvelope(responseBody.string())
        }
        return response.newBuilder()
            .removeHeader("Content-Length")
            .removeHeader("Content-Encoding")
            .header("Content-Type", JSON_MEDIA_TYPE.toString())
            .body(decoded.toResponseBody(JSON_MEDIA_TYPE))
            .build()
    }


    private fun decodeEnvelope(body: String): String {
        val envelope = parseJson(body) as? JsonObject
            ?: throw IOException("Invalid Renpho response envelope")
        val code = (envelope["code"] as? JsonPrimitive)?.intOrNull
            ?: throw IOException("Missing Renpho response code")
        val data = envelope["data"]
        if (data == null || data == JsonNull) {
            if (code == 101) throw IOException("Missing Renpho success data")
            return envelope.toString()
        }
        val ciphertext = (data as? JsonPrimitive)?.takeIf { it.isString }?.content
            ?: throw IOException("Invalid Renpho encrypted data")
        val bytes = try {
            Base64.getDecoder().decode(ciphertext)
        } catch (_: IllegalArgumentException) {
            throw IOException("Invalid Renpho encrypted data")
        }
        val decrypted = crypt(Cipher.DECRYPT_MODE, bytes).toString(Charsets.UTF_8)
        val decoded = parseJson(decrypted)
        if (code == 101 && decoded == JsonNull) throw IOException("Missing Renpho success data")
        return JsonObject(envelope + ("data" to decoded)).toString()
    }

    private fun parseJson(value: String) = try {
        RenphoClient.json.parseToJsonElement(value)
    } catch (_: SerializationException) {
        throw IOException("Invalid Renpho JSON response")
    }

    private fun crypt(mode: Int, bytes: ByteArray): ByteArray = try {
        // Renpho's protocol requires ECB and PKCS7-compatible AES padding.
        Cipher.getInstance("AES/ECB/PKCS5Padding").run {
            init(mode, key)
            doFinal(bytes)
        }
    } catch (_: GeneralSecurityException) {
        throw IOException("Renpho payload encryption or decryption failed")
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
