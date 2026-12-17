package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceInfoDto(
    @SerialName("scale")
    val scale: List<ScaleDto> = emptyList(),
) {
    @Serializable
    data class ScaleDto(
        @SerialName("userIds")
        val userIds: List<Long> = emptyList(),
        @SerialName("count")
        val count: Int = 0,
        @SerialName("tableName")
        val tableName: String,
    )
}