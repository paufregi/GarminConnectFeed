package paufregi.connectfeed.data.api.renpho

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RenphoCryptoTest {

    @Test
    fun `encrypt then decrypt returns original content`() {
        val content = """{"foo":"bar","num":42}"""

        val encrypted = RenphoCrypto.encrypt(content, SECRET)
        val decrypted = RenphoCrypto.decrypt(encrypted, SECRET)

        assertThat(encrypted).isNotEqualTo(content)
        assertThat(decrypted).isEqualTo(content)
    }

    companion object {
        private const val SECRET = "ed*wijdi\$h6fe3ew"
    }
}
