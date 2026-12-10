package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable

@Serializable
data class DeviceInfoDto(
    val scale: List<ScaleTableDto>,
)

@Serializable
data class ScaleTableDto(
    val userIds: List<Long>,
    val count: Int,
    val tableName: String,
)
