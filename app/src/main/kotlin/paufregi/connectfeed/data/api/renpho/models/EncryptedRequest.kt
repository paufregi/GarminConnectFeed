package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EncryptedRequest(
    @SerialName("encryptData")
    val encryptedData: String,
)
