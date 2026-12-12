package paufregi.connectfeed.data.api.renpho.utils

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RenphoCryptoTest {

    @Test
    fun `encrypt then decrypt returns original content`() {
        val content = """{"foo":"bar","num":42}"""
        val secret = "1234567890abcdef"

        val crypto = RenphoCrypto(secret)

        val encrypted = crypto.encrypt(content.toByteArray(Charsets.UTF_8))
        val decrypted = crypto.decrypt(encrypted)

        assertThat(encrypted).isNotEqualTo(content)
        assertThat(decrypted).isEqualTo(content)
    }
}
