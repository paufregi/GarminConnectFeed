package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QueryMeasurementDataRequestDto(
    @SerialName("pageNum")
    val pageNum: Int,
    @SerialName("pageSize")
    val pageSize: Int,
    @SerialName("userIds")
    val userIds: List<String>,
    @SerialName("tableName")
    val tableName: String,
)
