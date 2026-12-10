package paufregi.connectfeed.data.api.renpho.models

import kotlinx.serialization.Serializable

@Serializable
data class MeasurementRequestDto(
    val userIds: List<String>,
    val tableName: String,
    val pageNum: Int = 1,
    val pageSize: Int = 50,
) {
    init {
        require(userIds.isNotEmpty()) { "Renpho measurement queries require user IDs" }
        require(userIds.all { it.isNotBlank() }) { "Renpho user IDs must not be blank" }
        require(tableName.isNotBlank()) { "Renpho table name must not be blank" }
        require(pageNum > 0) { "Renpho page number must be positive" }
        require(pageSize > 0) { "Renpho page size must be positive" }
    }
}
