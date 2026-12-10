package paufregi.connectfeed.data.api.renpho

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import paufregi.connectfeed.data.api.renpho.interceptors.EncryptionInterceptor
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

internal const val TEST_KEY = "0123456789abcdef"

internal fun testInterceptor() =
    EncryptionInterceptor(TEST_KEY, RenphoAuth.APP_VERSION, RenphoAuth.PLATFORM)

internal fun encryptedResponse(data: String, code: Int = 101, message: String = "OK"): String =
    buildJsonObject {
        put("code", code)
        put("msg", message)
        put("data", Base64.getEncoder().encodeToString(testCipher(Cipher.ENCRYPT_MODE, data.toByteArray())))
    }.toString()

internal fun decryptRequest(body: String): String {
    val wrapper = Json.parseToJsonElement(body).jsonObject
    check(wrapper.keys == setOf("encryptData"))
    val ciphertext = wrapper.getValue("encryptData").jsonPrimitive.content
    return testCipher(Cipher.DECRYPT_MODE, Base64.getDecoder().decode(ciphertext)).toString(Charsets.UTF_8)
}

internal fun encryptedRequestValue(body: String): JsonPrimitive =
    Json.parseToJsonElement(body).jsonObject.getValue("encryptData").jsonPrimitive

private fun testCipher(mode: Int, bytes: ByteArray): ByteArray =
    Cipher.getInstance("AES/ECB/PKCS5Padding").run {
        init(mode, SecretKeySpec(TEST_KEY.toByteArray(), "AES"))
        doFinal(bytes)
    }
