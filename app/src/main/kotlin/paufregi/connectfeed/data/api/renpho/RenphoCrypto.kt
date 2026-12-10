package paufregi.connectfeed.data.api.renpho

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object RenphoCrypto {
    private const val TRANSFORMATION = "AES/ECB/PKCS5Padding"

    fun encrypt(content: String, secretKey: String): String =
        encrypt(content.toByteArray(Charsets.UTF_8), secretKey)

    fun encrypt(content: ByteArray, secretKey: String): String =
        Base64.getEncoder().encodeToString(cipher(Cipher.ENCRYPT_MODE, secretKey).doFinal(content))

    fun decrypt(encryptedContent: String, secretKey: String): String {
        val decrypted = cipher(Cipher.DECRYPT_MODE, secretKey).doFinal(Base64.getDecoder().decode(encryptedContent))
        return decrypted.toString(Charsets.UTF_8)
    }

    private fun cipher(mode: Int, secretKey: String): Cipher {
        require(secretKey.toByteArray(Charsets.UTF_8).size == 16) {
            "Renpho encryption secret must be 16 bytes"
        }

        return Cipher.getInstance(TRANSFORMATION).apply {
            init(mode, SecretKeySpec(secretKey.toByteArray(Charsets.UTF_8), "AES"))
        }
    }
}
