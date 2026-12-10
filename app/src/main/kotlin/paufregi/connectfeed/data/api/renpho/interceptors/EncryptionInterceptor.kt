package paufregi.connectfeed.data.api.renpho.interceptors

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import paufregi.connectfeed.data.api.renpho.RenphoCrypto
import paufregi.connectfeed.data.api.renpho.models.EncryptedRequest
import paufregi.connectfeed.data.api.renpho.models.EncryptedResponse
import java.io.IOException

class EncryptionInterceptor(
    private val secretKey: String,
) : Interceptor {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val encryptedRequest = chain.request().newBuilder()
            .method(
                chain.request().method,
                encryptedBody(chain.request())
            )
            .build()

        val response = chain.proceed(encryptedRequest)
        val body = response.body
        val rawBody = body.string()
        if (!response.isSuccessful) {
            return response.newBuilder()
                .body(rawBody.toResponseBody(body.contentType()))
                .build()
        }

        val envelope = try {
            json.decodeFromString(EncryptedResponse.serializer(), rawBody)
        } catch (e: SerializationException) {
            throw IOException("Failed to parse Renpho encrypted response", e)
        }

        if (envelope.code != SUCCESS_CODE) {
            throw IOException("Renpho request failed: ${envelope.message ?: "code=${envelope.code}"}")
        }

        val encryptedData = envelope.encryptedData
            ?: throw IOException("Renpho response is missing encrypted data")
        val decryptedData = RenphoCrypto.decrypt(encryptedData, secretKey)

        return response.newBuilder()
            .body(decryptedData.toResponseBody(body.contentType()))
            .build()
    }

    private fun encryptedBody(request: okhttp3.Request) =
        json.encodeToString(
            EncryptedRequest.serializer(),
            EncryptedRequest(
                encryptedData = RenphoCrypto.encrypt(request.rawBodyBytes(), secretKey)
            )
        ).toRequestBody(JSON_MEDIA_TYPE)

    private fun okhttp3.Request.rawBodyBytes(): ByteArray {
        val requestBody = body ?: return byteArrayOf()
        val buffer = Buffer()
        requestBody.writeTo(buffer)
        return buffer.readByteArray()
    }

    private companion object {
        const val SUCCESS_CODE = 101
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }
}
