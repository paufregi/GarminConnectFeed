package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EncryptedResponse(
    val code: Int,
    @SerialName("msg")
    val message: String? = null,
    @SerialName("data")
    val encryptedData: String? = null,
)