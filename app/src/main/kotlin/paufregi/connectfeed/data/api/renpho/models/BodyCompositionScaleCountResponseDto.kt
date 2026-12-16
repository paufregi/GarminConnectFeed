package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BodyCompositionScaleCountResponseDto(
    @SerialName("scale")
    val scale: List<BodyCompositionScaleCountDto> = emptyList(),
)

@Serializable
data class BodyCompositionScaleCountDto(
    @SerialName("userIds")
    val userIds: List<Long> = emptyList(),
    @SerialName("count")
    val count: Int = 0,
    @SerialName("tableName")
    val tableName: String? = null,
)
