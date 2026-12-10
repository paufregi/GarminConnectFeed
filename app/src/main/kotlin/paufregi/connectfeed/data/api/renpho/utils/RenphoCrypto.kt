package paufregi.connectfeed.data.api.renpho.utils

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Named

class RenphoCrypto @Inject constructor(
    @param:Named("RenphoSecretKey") private val secretKey: String
) {
    private val transformation = "AES/ECB/PKCS5Padding"

    fun encrypt(content: String): String =
        encrypt(content.toByteArray(Charsets.UTF_8), secretKey)

    fun encrypt(content: ByteArray, secretKey: String): String =
        Base64.getEncoder().encodeToString(cipher(Cipher.ENCRYPT_MODE).doFinal(content))

    fun decrypt(encryptedContent: String): String {
        val decrypted = cipher(Cipher.DECRYPT_MODE).doFinal(Base64.getDecoder().decode(encryptedContent))
        return decrypted.toString(Charsets.UTF_8)
    }

    private fun cipher(mode: Int): Cipher {
        require(secretKey.toByteArray(Charsets.UTF_8).size == 16) {
            "Renpho encryption secret must be 16 bytes"
        }

        return Cipher.getInstance(transformation).apply {
            init(mode, SecretKeySpec(secretKey.toByteArray(Charsets.UTF_8), "AES"))
        }
    }
}
